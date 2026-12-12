package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.persistence.*;
import com.oaknowledgelab.backend.persistence.ControlPlane.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.CapabilityProfile.A031_ISOLATED_FIXTURE_4;
import static org.junit.jupiter.api.Assertions.*;

/** Explicit live entry point. The delegated window invokes main and requires the completed count. */
public final class M1JointMysqlRuntimeTest {
    static final String PRINCIPAL = "m1-synthetic-principal";
    static final String DOC = "m1-synthetic-document";
    static final String DOMAIN = "m1-synthetic-policy";
    static final String HASH = "a".repeat(64);
    static final String OP = "fixture:op:read-metadata";
    static final String[] USERS = {"oa_m1_a022_runtime", "oa_m1_receiver", "oa_m1_a031_readonly",
        "oa_m1_fixture_writer", "oa_m1_diagnostic"};

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("A delegated M1 trust store is required");
        var input = new BufferedReader(new InputStreamReader(System.in));
        var credentials = new HashMap<String, String>();
        for (var user : USERS) {
            var value = input.readLine();
            if (value == null || value.isBlank()) throw new IllegalStateException("Missing delegated test credential");
            credentials.put(user, value);
        }
        var adapter = new M1JdbcAdapter(Path.of(args[0]), input.readLine());
        var runtime = adapter.physical(USERS[0], credentials.get(USERS[0]));
        var receive = adapter.physical(USERS[1], credentials.get(USERS[1]));
        var readonly = adapter.physical(USERS[2], credentials.get(USERS[2]));
        try (var control = adapter.pool(runtime); var receiver = adapter.pool(receive);
             var primary = adapter.pool(readonly); var verifier = adapter.pool(readonly)) {
            checkPermissions(control, receiver, primary, verifier);
            System.out.println("M1 permissions and pooled drift PASS");
            runJoint(control, receiver, receive, primary, verifier);
            L028InboxPhysicalTest.checkPhysicalShapes(receiver);
            L028InboxPhysicalTest.checkPhysicalKeys(receiver);
            System.out.println("M1 completed cases=4");
        }
    }

    private static void checkPermissions(LabPooledConnections control, LabPooledConnections receiver,
                                         LabPooledConnections primary, LabPooledConnections verifier) throws SQLException {
        try (var c = control.open()) {
            denied(c, "DELETE FROM audit_event WHERE FALSE");
            execute(c, "SET time_zone='+01:00'");
        }
        assertThrows(SQLException.class, control::open);
        try (var c = control.open()) {
            assertEquals("+00:00", scalar(c, "SELECT @@time_zone"));
        }
        try (var c = primary.open()) {
            denied(c, "UPDATE experiment_principal SET enabled=0 WHERE FALSE");
            denied(c, "SELECT * FROM transactional_outbox LIMIT 0");
        }
        try (var c = primary.open()) {
            JdbcReadOnlyAuthority.begin(c, false);
            try {
                assertEquals("REPEATABLE-READ", scalar(c, "SELECT @@transaction_isolation"));
                assertEquals("0", scalar(c, "SELECT @@transaction_read_only"));
                assertEquals("2", scalar(c, "SELECT policy_version FROM policy_guard WHERE policy_domain_key='m1-synthetic-policy' FOR SHARE"));
                denied(c, "UPDATE logical_document SET source_mapping_version=1 WHERE FALSE");
            } finally {
                c.rollback();
            }
        }
        try (var c = verifier.open()) {
            JdbcReadOnlyAuthority.begin(c, true);
            try {
                assertEquals("1", scalar(c, "SELECT @@transaction_read_only"));
            } finally {
                c.rollback();
            }
        }
        for (var pool : List.of(primary, verifier)) {
            try (var c = pool.open()) {
                assertEquals("0", scalar(c, "SELECT @@transaction_read_only"));
                assertEquals("1", scalar(c, "SELECT @@autocommit"));
            }
        }
        try (var c = receiver.open()) {
            denied(c, "DELETE FROM transactional_inbox WHERE FALSE");
        }
    }

    private static void denied(Connection c, String sql) {
        assertEquals(1142, assertThrows(SQLException.class, () -> execute(c, sql)).getErrorCode());
    }

    private static void runJoint(LabPooledConnections control, LabPooledConnections receiver,
                                 LabVerifiedConnections freshReceiver, LabPooledConnections primary,
                                 LabPooledConnections verifier) throws Exception {
        var store = new JdbcControlStore(control);
        var now = Instant.now();
        var plane = new ControlPlane(store, new Approval() {
            @Override public Policy policyFor(Request request) { return new Policy(Duration.ofMinutes(2), 2, true, true); }
            @Override public String abandonedOutcomeCode(Request request) { return "M1_ABANDONED"; }
            @Override public void authorizeReplay(Transaction tx, Request request, State state, String ref)
                    throws SQLException {
                if (!DOC.equals(ref)) throw new SQLException("Unexpected synthetic replay target");
            }
        }, Clock.fixed(now, ZoneOffset.UTC), () -> "m1-" + UUID.randomUUID());
        var admission = new OutboxEvent.Admission() {
            @Override public String stableKey(OutboxEvent.Identity identity) { return identity.immutableEventRef(); }
            @Override public byte[] validateAndEncode(OutboxEvent.Identity identity, Map<String, ?> values) {
                assertTrue(values.isEmpty());
                return new byte[]{123,125};
            }
        };
        var event = OutboxEvent.prepare("m1-outbox", new OutboxEvent.Identity("m1_fixture", DOMAIN, 1L, "m1-policy-event"),
                Map.of(), admission);
        var request = new Request(new Scope(PRINCIPAL, "m1_fixture", "m1-key"), HASH);
        var audit = new AuditContext(PRINCIPAL, "m1_fixture", "logical_document", DOC, DOC, DOC, null, null);
        var reading = new CountDownLatch(1);
        var written = new CountDownLatch(1);
        var authority = JdbcReadOnlyAuthority.physical(primary, verifier, A031_ISOLATED_FIXTURE_4, phase -> {
            if (phase.equals("t_eval ALLOW")) {
                reading.countDown();
                await(written);
            }
        });
        var work = Executors.newSingleThreadExecutor();
        try {
            var result = work.submit(() -> authority.evaluateWithReceipt(
                    new JdbcReadOnlyAuthority.Principal(PRINCIPAL), DOC, OP, false));
            try {
                await(reading);
                var reserved = plane.reserve(request);
                assertEquals(Result.EXECUTE, reserved.result());
                plane.succeed(reserved.claim(), DOC, "OK", audit, List.of(event), new BusinessWrite() {
                    @Override public void lockAndRevalidate(Transaction tx) {}
                    @Override public void write(Transaction tx, String outcomeId) {}
                });
                assertEquals(Result.REPLAY, plane.reserve(request).result());
            } finally {
                written.countDown();
            }
            assertEquals(ReadAuthorization.Decision.ALLOW, result.get(10, TimeUnit.SECONDS).decision());
        } finally {
            work.shutdownNow();
            assertTrue(work.awaitTermination(15, TimeUnit.SECONDS));
        }
        var lease = store.claim(event.id(), now.plusSeconds(1), now.plusSeconds(20), 3);
        assertNotNull(lease);
        var authorityCalls = new java.util.concurrent.atomic.AtomicInteger();
        var inbox = new JdbcTransactionalInbox(receiver, freshReceiver, JdbcTransactionalInbox.SYNTHETIC_SCOPE,
                "m1_fixture", admission, new JdbcTransactionalInbox.Domain() {
                    @Override public long lockAuthority(Connection c, OutboxEvent.PersistedPayload payload) throws SQLException {
                        authorityCalls.incrementAndGet();
                        if (!DOMAIN.equals(payload.identity().aggregateRef())) throw new SQLException("Unexpected M1 policy");
                        return Long.parseLong(scalar(c, "SELECT policy_version FROM policy_guard WHERE policy_domain_key='m1-synthetic-policy' FOR SHARE"));
                    }
                    @Override public String apply(Connection c, OutboxEvent.PersistedPayload payload) throws SQLException {
                        throw new SQLException("The M1 policy fixture exercises stale acknowledgement only");
                    }
                }, 2);
        assertEquals(OutboxDelivery.Acknowledgement.STALE, inbox.receiveOnce(lease));
        assertEquals(OutboxDelivery.Acknowledgement.STALE, inbox.receiveOnce(lease));
        assertEquals(1, authorityCalls.get());
        System.out.println("M1 concurrent control-plane commit + 14-table read, sender lease and durable stale receipt PASS");
    }

    private static void await(CountDownLatch latch) throws SQLException {
        try {
            if (!latch.await(15, TimeUnit.SECONDS)) throw new SQLException("M1 latch timed out");
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new SQLException("M1 latch interrupted", failure);
        }
    }

    private static void execute(Connection c, String sql) throws SQLException {
        try (var s = c.createStatement()) { s.execute(sql); }
    }

    private static String scalar(Connection c, String sql) throws SQLException {
        try (var s = c.createStatement(); var row = s.executeQuery(sql)) {
            if (!row.next()) throw new SQLException("Expected an authority row");
            return row.getString(1);
        }
    }
}
