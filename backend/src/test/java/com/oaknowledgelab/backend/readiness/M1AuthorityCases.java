package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.content.ContentSha256;
import com.oaknowledgelab.backend.persistence.LabPooledConnections;
import com.oaknowledgelab.backend.persistence.LabVerifiedConnections;
import java.io.ByteArrayOutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import static com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.CapabilityProfile.A031_ISOLATED_FIXTURE_4;
import static com.oaknowledgelab.backend.readiness.M1JointMysqlRuntimeTest.*;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.Decision.*;
import static org.junit.jupiter.api.Assertions.*;

final class M1AuthorityCases {
    private static final JdbcReadOnlyAuthority.Principal ACTOR = new JdbcReadOnlyAuthority.Principal(PRINCIPAL);
    private static final List<String> ORDER = List.of("policy_guard", "principal_mapping_guard",
            "principal_mapping_domain", "experiment_principal", "principal_membership", "logical_document",
            "access_scope_binding", "access_scope", "access_scope_member", "policy_binding",
            "acl_version", "policy_version", "policy_definition", "principal_mapping_dependency");
    private static final List<String> KEYS = List.of("'m1-synthetic-policy'", "'m1-mapping'", "'m1-mapping'",
            "'m1-synthetic-principal'", "'m1-synthetic-principal', 'm1-mapping', 'ROLE', 'reader'",
            "'m1-synthetic-document'", "'m1-access-binding'", "'m1-scope'", "'m1-scope', 'ROLE', 'reader'",
            "'m1-policy-binding'", "'m1-acl'", "'m1-synthetic-policy', 2", "'m1-synthetic-policy', 2",
            "'m1-mapping', 'm1-synthetic-document'");
    private final LabPooledConnections primary;
    private final LabPooledConnections verifier;
    private final LabVerifiedConnections writer;
    private final LabVerifiedConnections diagnostic;

    private M1AuthorityCases(LabPooledConnections primary, LabPooledConnections verifier,
                             LabVerifiedConnections writer, LabVerifiedConnections diagnostic) {
        this.primary = primary;
        this.verifier = verifier;
        this.writer = writer;
        this.diagnostic = diagnostic;
    }

    static void run(LabPooledConnections primary, LabPooledConnections verifier,
                    LabVerifiedConnections writer, LabVerifiedConnections diagnostic) throws Exception {
        var cases = new M1AuthorityCases(primary, verifier, writer, diagnostic);
        cases.orderedLocksAndWait();
        cases.revocation(false);
        cases.revocation(true);
    }

    private JdbcReadOnlyAuthority authority(JdbcReadOnlyAuthority.Trace trace) {
        return JdbcReadOnlyAuthority.physical(primary, verifier, A031_ISOLATED_FIXTURE_4, trace);
    }

    private Set<String> recordLocks(Set<String> transactions) throws SQLException {
        var found = new HashSet<String>();
        try (var c = diagnostic.open(); var s = c.createStatement(); var rows = s.executeQuery("""
                SELECT OBJECT_NAME, ENGINE_TRANSACTION_ID, THREAD_ID, INDEX_NAME, LOCK_MODE, LOCK_DATA
                FROM performance_schema.data_locks
                WHERE OBJECT_SCHEMA='oa_knowledge_lab_m1' AND LOCK_TYPE='RECORD'
                """)) {
            while (rows.next()) {
                String table = rows.getString(1);
                int index = ORDER.indexOf(table);
                assertTrue(index >= 0, table);
                assertEquals("PRIMARY", rows.getString(4));
                assertEquals("S,REC_NOT_GAP", rows.getString(5));
                assertEquals(KEYS.get(index), rows.getString(6));
                assertTrue(found.add(table));
                transactions.add(rows.getString(2)+"/"+rows.getString(3));
            }
        }
        return found;
    }

    private void orderedLocksAndWait() throws Exception {
        var held = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var seen = new ArrayList<String>();
        var transactions = new HashSet<String>();
        var reader = authority(phase -> {
            if (phase.contains("FOR SHARE")) {
                String table = ORDER.get(seen.size());
                assertTrue(phase.contains("FROM " + table + " "), phase);
                seen.add(table);
                assertEquals(Set.copyOf(seen), recordLocks(transactions));
                assertEquals(1, transactions.size());
                System.out.println("M1-C3 " + transactions + " " + phase.replace('\n', ' '));
            } else if (phase.equals("t_eval ALLOW")) {
                assertEquals(ORDER, seen);
                held.countDown();
                M1JointMysqlRuntimeTest.await(release);
            }
        });
        ExecutorService workers = Executors.newFixedThreadPool(2);
        try {
            var read = workers.submit(() -> reader.evaluate(ACTOR, DOC, OP, true));
            try {
                M1JointMysqlRuntimeTest.await(held);
                var write = workers.submit(() -> { setMembership(false, false); return true; });
                verifyWait(transactions.iterator().next());
                release.countDown();
                assertEquals(ALLOW, read.get(10, TimeUnit.SECONDS));
                assertTrue(write.get(10, TimeUnit.SECONDS));
            } finally {
                release.countDown();
            }
            assertTrue(recordLocks(new HashSet<>()).isEmpty());
            System.out.println("M1-C3 physical PK lock order, writer wait and rollback release PASS");
        } finally {
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(15, TimeUnit.SECONDS));
        }
    }

    private void verifyWait(String blocking) throws SQLException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
        try (var c = diagnostic.open(); var s = c.createStatement()) {
            while (System.nanoTime() < deadline) {
                try (var rows = s.executeQuery("""
                        SELECT w.REQUESTING_ENGINE_TRANSACTION_ID,w.REQUESTING_THREAD_ID,
                               w.BLOCKING_ENGINE_TRANSACTION_ID,w.BLOCKING_THREAD_ID,l.LOCK_DATA
                        FROM performance_schema.data_lock_waits w JOIN performance_schema.data_locks l
                        ON w.ENGINE=l.ENGINE AND w.REQUESTING_ENGINE_LOCK_ID=l.ENGINE_LOCK_ID
                        WHERE l.OBJECT_SCHEMA='oa_knowledge_lab_m1'
                          AND l.OBJECT_NAME='principal_mapping_guard' AND l.INDEX_NAME='PRIMARY'
                        """)) {
                    if (rows.next()) {
                        assertEquals(blocking, rows.getString(3)+"/"+rows.getString(4));
                        assertNotEquals(rows.getString(4), rows.getString(2));
                        assertEquals("'m1-mapping'", rows.getString(5));
                        System.out.println("M1-C3 wait requester=" + rows.getString(1)+"/"+rows.getString(2)
                                + " blocker=" + blocking + " key=" + rows.getString(5));
                        return;
                    }
                }
            }
        }
        fail("Expected an engine lock wait on principal_mapping_guard");
    }

    private void setMembership(boolean enabled, boolean commit) throws SQLException {
        try (var c = writer.open()) {
            c.setAutoCommit(false);
            try {
                execute(c, "SELECT * FROM principal_mapping_guard WHERE principal_mapping_domain_key='m1-mapping' FOR UPDATE");
                execute(c, "SELECT * FROM experiment_principal WHERE principal_id='m1-synthetic-principal' FOR UPDATE");
                execute(c, enabled
                        ? "INSERT INTO principal_membership VALUES ('m1-synthetic-principal','m1-mapping','ROLE','reader')"
                        : "DELETE FROM principal_membership WHERE principal_id='m1-synthetic-principal' AND domain_key='m1-mapping' AND dimension='ROLE' AND member_key='reader'");
                if (commit) c.commit();
            } finally {
                c.rollback();
            }
        }
    }

    private void revocation(boolean late) throws Exception {
        var initial = authority(phase -> {}).evaluateWithReceipt(ACTOR, DOC, OP, true);
        assertEquals(ALLOW, initial.decision());
        var timeline = new ArrayList<String>();
        var revoke = new CountDownLatch(1);
        var committed = new CountDownLatch(1);
        var workers = Executors.newSingleThreadExecutor();
        try {
            var writerTask = workers.submit(() -> {
                M1JointMysqlRuntimeTest.await(revoke);
                setMembership(false, true);
                committed.countDown();
                return true;
            });
            try {
                var service = authority(phase -> {
                    if (phase.startsWith("t_") || phase.equals("receipt")) timeline.add(phase);
                    if (phase.equals(late ? "t_rb" : "afterDiscovery") && revoke.getCount() != 0) {
                        revoke.countDown();
                        M1JointMysqlRuntimeTest.await(committed);
                        timeline.add("revoke committed");
                    }
                });
                var sink = new ByteArrayOutputStream() {
                    @Override public void write(byte[] bytes, int offset, int length) {
                        timeline.add("t_out");
                        super.write(bytes, offset, length);
                    }
                };
                byte[] body = {42};
                assertEquals(late ? ALLOW : NOT_VISIBLE,
                        service.deliverBody(ACTOR, DOC, OP, initial, ContentSha256.digest(body), body, sink));
                assertEquals(late ? 1 : 0, sink.size());
                assertTrue(writerTask.get(10, TimeUnit.SECONDS));
                if (late) {
                    assertEquals(List.of("t_eval ALLOW", "receipt", "t_rb", "revoke committed",
                            "t_cmp true", "t_ret ALLOW", "t_out"), timeline);
                } else {
                    assertTrue(timeline.indexOf("revoke committed") < timeline.indexOf("t_eval NOT_VISIBLE"));
                    assertTrue(timeline.contains("t_eval NOT_VISIBLE"));
                }
                assertEquals(NOT_VISIBLE, authority(phase -> {}).evaluate(ACTOR, DOC, OP, true));
                System.out.println("M1-C2 late=" + late + " " + timeline + " bytes=" + sink.size());
            } finally {
                revoke.countDown();
            }
        } finally {
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(15, TimeUnit.SECONDS));
            setMembership(true, true);
        }
    }
}
