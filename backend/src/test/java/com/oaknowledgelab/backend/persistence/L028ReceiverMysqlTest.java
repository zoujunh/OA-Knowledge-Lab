package com.oaknowledgelab.backend.persistence;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static com.oaknowledgelab.backend.persistence.ControlPlane.*;
import static com.oaknowledgelab.backend.persistence.JdbcControlStore.query;
import static com.oaknowledgelab.backend.persistence.JdbcControlStore.update;
import static com.oaknowledgelab.backend.persistence.OutboxDelivery.Acknowledgement.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "OA_L028_RUN_FIXTURE", matches = "true")
public class L028ReceiverMysqlTest {
    static final String TYPE = "l028.synthetic-index-cleanup";
    private static final String HASH = "a".repeat(64);
    static final OutboxEvent.Admission ADMISSION = new OutboxEvent.Admission() {
        @Override
        public String stableKey(OutboxEvent.Identity identity) {
            return "cleanup-" + identity.immutableEventRef() + "-" + identity.generation();
        }

        @Override
        public byte[] validateAndEncode(OutboxEvent.Identity identity, Map<String, ?> metadata) {
            if (metadata.size() != 1 || !(metadata.get("target") instanceof String target)
                    || !target.matches("l028-[a-f0-9]{32}-(old|new)-index")) {
                throw new IllegalArgumentException("Unexpected test event metadata");
            }
            return target.getBytes(StandardCharsets.US_ASCII);
        }
    };

    @Test
    void committedReceiptGuardsTheActiveIndexAndDeduplicatesAcrossPhysicalConnections() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        fixture.assertState(event, null, "stale", "ready");
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "orphan", "ready");
        assertEquals(DUPLICATE, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "orphan", "ready");
        System.out.println("INBOX-01/02 durable applied and duplicate; active stays ready: " + fixture.id);
    }

    @Test
    void generationBelowAuthorityPersistsStaleWithNoEffect() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(1L, false);
        assertEquals(STALE, fixture.inbox(false).receiveOnce(event));
        assertEquals(STALE, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "stale", "stale", "ready");
        System.out.println("INBOX-08 durable stale and duplicate stale: " + fixture.id);
    }

    @Test
    void effectFaultRollsBackAndTheSameEventCanBeRetried() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        assertThrows(SQLException.class, () -> fixture.inbox(true).receiveOnce(event));
        fixture.assertState(event, null, "stale", "ready");
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "orphan", "ready");
        System.out.println("INBOX-10/12 effect fault rollback and retry: " + fixture.id);
    }

    @Test
    void actualActiveIndexIsRejectedEvenWithAValidCommittedOutbox() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, true);
        assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, null, "stale", "ready");
        System.out.println("INBOX-ACTIVE protected current index: " + fixture.id);
    }

    @Test
    void twoPhysicalConnectionsRaceForTheSameFirstReceipt() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var bothGaps = new java.util.concurrent.CountDownLatch(2);
        var participants = new java.util.concurrent.ConcurrentLinkedQueue<Long>();
        var victims = new java.util.concurrent.ConcurrentLinkedQueue<Long>();
        var rollbacks = new java.util.concurrent.ConcurrentLinkedQueue<Long>();
        JdbcControlStore.VerifiedConnections racing = () -> {
            var physical = receiver.open();
            long session = query(physical, "SELECT CONNECTION_ID()", row -> row.getLong(1));
            participants.add(session);
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        Object result = invokeJdbc(physical, method, args);
                        if ("rollback".equals(method.getName())) rollbacks.add(session);
                        if ("prepareStatement".equals(method.getName()) && args[0] instanceof String sql) {
                            return java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                                    new Class<?>[]{java.sql.PreparedStatement.class}, (stmt, operation, values) -> {
                                        try {
                                            Object reply = invokeJdbc(result, operation, values);
                                            if ("executeQuery".equals(operation.getName())
                                                    && sql.contains("FROM transactional_inbox")
                                                    && sql.stripTrailing().endsWith("FOR SHARE")
                                                    && bothGaps.getCount() > 0) {
                                                bothGaps.countDown();
                                                await(bothGaps);
                                            }
                                            return reply;
                                        } catch (SQLException failure) {
                                            if (failure.getErrorCode() == 1213) {
                                                assertEquals("40001", failure.getSQLState());
                                                victims.add(session);
                                            }
                                            throw failure;
                                        }
                                    });
                        }
                        return result;
                    });
        };
        var workers = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            java.util.concurrent.Callable<OutboxDelivery.Acknowledgement> receive =
                    () -> fixture.inbox(false, racing, receiver).receiveOnce(event);
            var first = workers.submit(receive);
            var second = workers.submit(receive);
            assertEquals(java.util.Set.of(APPLIED, DUPLICATE), java.util.Set.of(
                    first.get(25, java.util.concurrent.TimeUnit.SECONDS), second.get(25, java.util.concurrent.TimeUnit.SECONDS)));
            assertEquals(1, victims.size());
            assertEquals(java.util.List.copyOf(victims), java.util.List.copyOf(rollbacks));
            assertEquals(3, new java.util.HashSet<>(participants).size(), "Two first attempts and one fresh retry");
            fixture.assertState(event, "applied", "orphan", "ready");
            System.out.printf("INBOX-1213 errno=1213 sqlstate=40001 fixture=%s sessions=%s victims=%s rollbacks=%s%n",
                    fixture.id, participants, victims, rollbacks);
        } finally {
            workers.shutdownNow();
        }
    }

    @Test
    void committedWriteWithLostCommitAcknowledgementUsesFreshReadback() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var faults = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections droppingAck = () -> {
            Connection physical = receiver.open();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        try {
                            Object result = method.invoke(physical, args);
                            if ("commit".equals(method.getName())) {
                                faults.incrementAndGet();
                                throw new SQLException("Synthetic missing JDBC commit acknowledgement", "08006");
                            }
                            return result;
                        } catch (java.lang.reflect.InvocationTargetException failure) {
                            throw failure.getCause();
                        }
                    });
        };
        assertEquals(DUPLICATE, fixture.inbox(false, droppingAck, receiver).receiveOnce(event));
        assertEquals(1, faults.get());
        fixture.assertState(event, "applied", "orphan", "ready");
        System.out.println("INBOX-13/16 real commit then proxy exception, authoritative readback: " + fixture.id);
    }

    @Test
    void validEnvelopeWithDifferentOutboxProjectionCannotClaimReceipt() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var wrongSource = new OutboxDelivery.Lease(event.id() + "-missing", event.key(), event.type(), event.aggregateRef(),
                event.generation(), event.payload(), event.payloadHash(), 1, 1, event.expiresAt());
        assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(wrongSource));
        fixture.assertState(event, null, "stale", "ready");
        System.out.println("INBOX-ORIGIN bound to committed Outbox row: " + fixture.id);
    }

    @Test
    void lostReceiverReplyLeasesAgainAndCommitsDeliveredOnlyOnce() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var sender = new JdbcControlStore(L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET"));
        Instant now = Instant.now();
        var lease = sender.claim(event.id(), now, now.plusSeconds(5), 3);
        assertNotNull(lease);
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(lease));
        fixture.assertState(event, "applied", "orphan", "ready");

        Instant retry = now.plusSeconds(6);
        var receiver = fixture.inbox(false);
        var pump = new OutboxDelivery(sender, next -> {
            assertEquals(lease.key(), next.key());
            assertEquals(lease.payloadHash(), next.payloadHash());
            assertTrue(next.fence() > lease.fence());
            assertFalse(sender.finish(lease, retry, OutboxDelivery.DeliveryState.DEAD_LETTER, null, "INBOX_CONFLICT"));
            var acknowledgement = receiver.receiveOnce(next);
            assertEquals(DUPLICATE, acknowledgement);
            return acknowledgement;
        }, new OutboxDelivery.Policy(java.time.Duration.ofSeconds(5), java.time.Duration.ZERO, 3),
                java.time.Clock.fixed(retry, java.time.ZoneOffset.UTC));
        assertTrue(pump.deliver(event.id()));
        fixture.assertState(event, "applied", "orphan", "ready");
        var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        try (var read = observer.open()) {
            assertEquals("delivered", query(read, "SELECT delivery_status FROM transactional_outbox WHERE outbox_event_id=?",
                    row -> row.getString(1), event.id()));
        }
        System.out.println("INBOX-14 real lease redelivery and stale CONFLICT fence rejected: " + fixture.id);
    }

    @Test
    void syntheticPublicationRollsBackBeforeRecoveryAndDelivery() throws Exception {
        var fixture = new Fixture();
        fixture.load(2L, false, true);
        var fixtureSource = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        var store = new JdbcControlStore(fixtureSource);
        Instant now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        Instant recoverAt = now.plusSeconds(30);
        var request = new Request(new Scope(fixture.user, "l028_synthetic_publish", fixture.id), HASH);
        var audit = new AuditContext(fixture.user, "l028_synthetic_publish", "topic_generation", fixture.topic,
                fixture.id, fixture.id, null, null);
        var owner = control(store, now);
        var claim = owner.reserve(request).claim();
        assertNotNull(claim);
        var staged = new java.util.concurrent.CountDownLatch(1);
        var fault = new java.util.concurrent.CountDownLatch(1);
        var lockedConnection = new java.util.concurrent.atomic.AtomicLong();
        var recoveryConnection = new java.util.concurrent.atomic.AtomicLong();
        JdbcControlStore.VerifiedConnections recoverySource = () -> {
            var c = fixtureSource.open();
            try {
                recoveryConnection.compareAndSet(0, query(c, "SELECT CONNECTION_ID()", row -> row.getLong(1)));
                return c;
            } catch (SQLException failure) {
                c.close();
                throw failure;
            }
        };
        var recoveryStore = new JdbcControlStore(recoverySource);
        var diagnostics = L028DictionaryTest.verified("oa_l028_diagnostic", "OA_L028_DIAGNOSTIC_SECRET");
        var recovery = control(recoveryStore, recoverAt);
        OutboxEvent oldEvent = raceEvent(fixture, "-rolled-back");
        OutboxEvent nextEvent = raceEvent(fixture, "-recovered");
        var tasks = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            var old = tasks.submit(() -> assertThrows(SQLException.class, () -> store.transaction(tx -> {
                Connection connection = tx.businessConnection();
                lockedConnection.set(query(connection, "SELECT CONNECTION_ID()", row -> row.getLong(1)));
                var record = tx.lockRecord(request.scope());
                var attempt = tx.lockAttempt(record.id(), claim.attemptId());
                assertEquals(State.PROCESSING, attempt.state());
                var publish = publish(fixture, oldEvent);
                publish.lockAndRevalidate(tx);
                var trialOutcome = new Outcome(fixture.id + "-rolled-back-audit", claim, State.SUCCEEDED, "OK", now, audit);
                publish.write(tx, trialOutcome.id());
                tx.insertOutcome(trialOutcome);
                tx.enqueue(oldEvent, now);
                staged.countDown();
                await(fault);
                throw new SQLException("L-028 fault after publication, terminal audit and Outbox", "45000");
            })));
            await(staged);
            var unpublished = new OutboxDelivery.Lease(oldEvent.id(), oldEvent.key(), TYPE, fixture.topic, 2L,
                    oldEvent.payload(), oldEvent.payloadHash(), 1, 1, now.plusSeconds(5));
            assertEquals("Inbox rejected unverified committed Outbox origin",
                    assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(unpublished)).getMessage());
            try (var read = observer.open()) {
                assertEquals(0L, scalar(read, "SELECT COUNT(*) FROM transactional_inbox WHERE event_key=?", oldEvent.key()));
                assertEquals(0L, JdbcControlStore.<Long>query(read, "SELECT COUNT(*) FROM dataset_release", row -> row.getLong(1)));
            }
            System.out.println("INBOX-UNCOMMITTED invisible staged Outbox/Publication: " + oldEvent.id());
            var resumed = tasks.submit(() -> recovery.recover(request, recoveryStore, audit));
            String oldTransaction;
            try (var diagnostic = diagnostics.open()) {
                long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(12);
                LockWait wait = null;
                while (wait == null && System.nanoTime() < deadline) {
                    if (resumed.isDone()) fail("Recovery completed before the old holder rolled back");
                    wait = findRecordWait(diagnostic, lockedConnection.get(), recoveryConnection.get());
                    if (wait == null) Thread.sleep(20);
                }
                assertNotNull(wait, "No actual InnoDB Record wait observed");
                assertNotEquals(wait.holderTransaction(), wait.waiterTransaction());
                assertEquals("RECORD", wait.type());
                assertNotNull(wait.index());
                assertNotNull(wait.key());
                assertTrue(wait.key().contains(claim.recordId()));
                assertEquals("LOCK WAIT", wait.waiterState());
                oldTransaction = wait.holderTransaction();
                long diagnosticId = query(diagnostic, "SELECT CONNECTION_ID()", row -> row.getLong(1));
                System.out.printf("RACE-15-D fixture=%s record=%s attempt=%s holder=%d waiter=%d observer=%d lock=%s%n",
                        fixture.id, claim.recordId(), claim.attemptId(), lockedConnection.get(), recoveryConnection.get(),
                        diagnosticId, wait);
                assertHeldLocks(diagnostic, oldTransaction);
                verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 1, 0, false);
            }
            fault.countDown();
            assertEquals("45000", old.get(15, java.util.concurrent.TimeUnit.SECONDS).getSQLState());
            var next = resumed.get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(Result.EXECUTE, next.result());
            assertNotEquals(claim.attemptId(), next.claim().attemptId());
            try (var diagnostic = diagnostics.open()) {
                assertEquals(0L, scalar(diagnostic,
                        "SELECT COUNT(*) FROM information_schema.innodb_trx WHERE trx_id=?", oldTransaction));
                assertEquals(0L, scalar(diagnostic,
                        "SELECT COUNT(*) FROM performance_schema.data_locks WHERE ENGINE_TRANSACTION_ID=?", oldTransaction));
            }
            verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 2, 1, false);
            assertEquals(Result.IN_PROGRESS, recovery.recover(request, recoveryStore, audit).result());
            verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 2, 1, false);
            assertThrows(IllegalStateException.class,
                    () -> owner.succeed(claim, oldEvent.id(), "OK", audit, java.util.List.of(oldEvent), publish(fixture, oldEvent)));
            recovery.succeed(next.claim(), nextEvent.id(), "OK", audit, java.util.List.of(nextEvent), publish(fixture, nextEvent));
            verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 2, 2, true);
            try (var read = observer.open()) {
                assertEquals(next.claim().attemptId(), query(read, "SELECT current_attempt_id FROM idempotency_record WHERE idempotency_record_id=?", row -> row.getString(1), claim.recordId()));
                assertEquals("abandoned", query(read, "SELECT attempt_status FROM idempotency_attempt WHERE attempt_id=?", row -> row.getString(1), claim.attemptId()));
                assertEquals("succeeded", query(read, "SELECT attempt_status FROM idempotency_attempt WHERE attempt_id=?", row -> row.getString(1), next.claim().attemptId()));
            }
            var receiver = fixture.inbox(false);
            var deliveryPolicy = new OutboxDelivery.Policy(
                    java.time.Duration.ofSeconds(5), java.time.Duration.ZERO, 2);
            var lostLease = new java.util.concurrent.atomic.AtomicReference<OutboxDelivery.Lease>();
            Instant firstAt = recoverAt.plusSeconds(1);
            var firstSend = new OutboxDelivery(store, lease -> {
                lostLease.set(lease);
                assertEquals(APPLIED, receiver.receiveOnce(lease));
                throw new SQLException("Injected lost receiver reply after commit", "08006");
            }, deliveryPolicy, java.time.Clock.fixed(firstAt, java.time.ZoneOffset.UTC));
            assertEquals("08006", assertThrows(SQLException.class, () -> firstSend.deliver(nextEvent.id())).getSQLState());
            try (var read = observer.open()) {
                assertEquals("leased", query(read,
                        "SELECT delivery_status FROM transactional_outbox WHERE outbox_event_id=?", row -> row.getString(1), nextEvent.id()));
                assertEquals("applied", query(read, "SELECT disposition FROM transactional_inbox WHERE event_key=?",
                        row -> row.getString(1), nextEvent.key()));
            }
            Instant retryAt = firstAt.plusSeconds(6);
            var retry = new OutboxDelivery(store, lease -> {
                var previous = lostLease.get();
                assertEquals(previous.key(), lease.key());
                assertEquals(previous.payloadHash(), lease.payloadHash());
                assertEquals(previous.fence() + 1, lease.fence());
                assertFalse(store.finish(previous, retryAt, OutboxDelivery.DeliveryState.DEAD_LETTER, null, "INBOX_CONFLICT"));
                assertEquals(DUPLICATE, receiver.receiveOnce(lease));
                return DUPLICATE;
            }, deliveryPolicy, java.time.Clock.fixed(retryAt, java.time.ZoneOffset.UTC));
            assertTrue(retry.deliver(nextEvent.id()));
            try (var read = observer.open()) {
                assertEquals("applied", query(read, "SELECT disposition FROM transactional_inbox WHERE event_key=?",
                        row -> row.getString(1), nextEvent.key()));
                assertEquals("ready", query(read, "SELECT status FROM search_index_generation WHERE index_generation_id=?",
                        row -> row.getString(1), fixture.newIndex));
                assertEquals("orphan", query(read, "SELECT status FROM search_index_generation WHERE index_generation_id=?",
                        row -> row.getString(1), fixture.oldIndex));
                assertEquals("delivered", query(read, "SELECT delivery_status FROM transactional_outbox WHERE outbox_event_id=?",
                        row -> row.getString(1), nextEvent.id()));
            }
            System.out.println("RACE-15-D synthetic publication/control/Inbox subscenario: " + fixture.id);
        } finally {
            fault.countDown();
            tasks.shutdownNow();
        }
    }

    private static LockWait findRecordWait(Connection diagnostic, long holder, long waiter) throws SQLException {
        return query(diagnostic, """
                SELECT r.ENGINE_TRANSACTION_ID,b.ENGINE_TRANSACTION_ID,r.INDEX_NAME,
                       r.LOCK_TYPE,r.LOCK_MODE,b.LOCK_MODE,r.LOCK_DATA,t.trx_state
                FROM performance_schema.data_lock_waits w
                JOIN performance_schema.data_locks r ON r.ENGINE=w.ENGINE
                  AND r.ENGINE_LOCK_ID=w.REQUESTING_ENGINE_LOCK_ID
                JOIN performance_schema.data_locks b ON b.ENGINE=w.ENGINE
                  AND b.ENGINE_LOCK_ID=w.BLOCKING_ENGINE_LOCK_ID
                JOIN performance_schema.threads rt ON rt.THREAD_ID=r.THREAD_ID
                JOIN performance_schema.threads bt ON bt.THREAD_ID=b.THREAD_ID
                JOIN information_schema.innodb_trx t ON t.trx_mysql_thread_id=rt.PROCESSLIST_ID
                WHERE rt.PROCESSLIST_ID=? AND bt.PROCESSLIST_ID=? AND r.OBJECT_SCHEMA=DATABASE()
                    AND b.OBJECT_SCHEMA=r.OBJECT_SCHEMA AND r.OBJECT_NAME='idempotency_record'
                    AND b.OBJECT_NAME=r.OBJECT_NAME AND b.INDEX_NAME=r.INDEX_NAME
                """, row -> new LockWait(row.getString(1), row.getString(2), row.getString(3),
                row.getString(4), row.getString(5), row.getString(6), row.getString(7), row.getString(8)), waiter, holder);
    }

    private static void assertHeldLocks(Connection diagnostic, String transaction) throws SQLException {
        var tables = new java.util.TreeSet<String>();
        try (var statement = diagnostic.prepareStatement("""
                SELECT OBJECT_NAME,INDEX_NAME,LOCK_TYPE,LOCK_MODE,LOCK_DATA FROM performance_schema.data_locks
                WHERE ENGINE_TRANSACTION_ID=? AND OBJECT_SCHEMA=DATABASE() AND LOCK_STATUS='GRANTED'
                ORDER BY OBJECT_NAME,INDEX_NAME,LOCK_TYPE,LOCK_MODE,LOCK_DATA
                """)) {
            statement.setString(1, transaction);
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    if ("RECORD".equals(rows.getString(3))) tables.add(rows.getString(1));
                    System.out.printf("INNODB_LOCK trx=%s table=%s index=%s type=%s mode=%s record=%s%n",
                            transaction, rows.getString(1), rows.getString(2), rows.getString(3),
                            rows.getString(4), rows.getString(5));
                }
            }
        }
        assertTrue(tables.containsAll(java.util.Set.of("idempotency_record", "idempotency_attempt", "policy_guard",
                "principal_mapping_guard", "wiki_build", "topic_generation", "search_index_generation",
                "logical_document", "document_version", "access_scope_binding", "acl_version", "document_review",
                "topic_mapping_manifest", "build_source_snapshot", "build_source_snapshot_entry", "build_source_ref")), tables.toString());
    }

    private record LockWait(String waiterTransaction, String holderTransaction, String index, String type,
                            String requestMode, String holderMode, String key, String waiterState) {}

    private static void await(java.util.concurrent.CountDownLatch latch) throws SQLException {
        try {
            if (!latch.await(15, java.util.concurrent.TimeUnit.SECONDS)) throw new SQLException("Fixture latch expired");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new SQLException("Fixture interrupted", interrupted);
        }
    }

    @Test
    void realRecoveryRejectsNonReplaySafeAndOneAttemptPolicies() throws Exception {
        var fixture = new Fixture();
        fixture.load(2L, false);
        var source = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        var store = new JdbcControlStore(source);
        Instant now = Instant.now();
        for (boolean replay : java.util.List.of(false, true)) {
            var policy = new Policy(java.time.Duration.ofSeconds(30), 1, false, replay);
            var request = new Request(new Scope(fixture.user, "l028_limits", fixture.id + "-" + replay), HASH);
            var audit = new AuditContext(fixture.user, "l028_limits", "topic_generation", fixture.topic, fixture.id,
                    fixture.id, null, null);
            var claim = control(store, now, policy).reserve(request).claim();
            var recovery = control(store, now.plusSeconds(31), policy);
            var result = recovery.recover(request, store, audit);
            String code = replay ? "RETRY_BUDGET_EXHAUSTED" : "RECOVERY_NOT_REPLAY_SAFE";
            assertEquals(Result.TERMINAL, result.result());
            assertEquals(code, result.value());
            try (var read = observer.open()) {
                assertEquals(1L, scalar(read, "SELECT COUNT(*) FROM idempotency_attempt WHERE idempotency_record_id=?",
                        claim.recordId()));
                assertEquals(1L, scalar(read, "SELECT COUNT(*) FROM audit_event WHERE idempotency_record_id=?",
                        claim.recordId()));
                assertEquals(code, query(read, "SELECT outcome_code FROM idempotency_attempt WHERE attempt_id=?",
                        row -> row.getString(1), claim.attemptId()));
            }
        }
        System.out.println("RECOVERY-POLICY actual one Attempt and unique terminal Outcome: " + fixture.id);
    }

    private static ControlPlane control(JdbcControlStore store, Instant clock) {
        return control(store, clock, new Policy(java.time.Duration.ofSeconds(30), 2, true, true));
    }

    private static ControlPlane control(JdbcControlStore store, Instant clock, Policy policy) {
        return new ControlPlane(store, new Approval() {
            @Override public Policy policyFor(Request request) {
                return policy;
            }
            @Override public String abandonedOutcomeCode(Request request) { return "L028_FIXTURE_ABANDONED"; }
            @Override public void authorizeReplay(Transaction tx, Request request, State state, String ref) {}
        }, java.time.Clock.fixed(clock, java.time.ZoneOffset.UTC), () -> "l028-control-" + UUID.randomUUID());
    }

    private static OutboxEvent raceEvent(Fixture fixture, String suffix) {
        String id = fixture.id + suffix;
        return OutboxEvent.prepare(id, new OutboxEvent.Identity(TYPE, fixture.topic, 2L, id + "-pub"),
                Map.of("target", fixture.oldIndex), ADMISSION);
    }

    private static BusinessWrite publish(Fixture fixture, OutboxEvent event) {
        return new BusinessWrite() {
            @Override public void lockAndRevalidate(Transaction tx) throws SQLException {
                var connection = tx.businessConnection();
                var base = java.util.List.of(
                        LockPlan.Key.single(LockPlan.Entity.POLICY_GUARD, fixture.policy),
                        LockPlan.Key.single(LockPlan.Entity.PRINCIPAL_MAPPING_GUARD, fixture.mappingDomain),
                        LockPlan.Key.single(LockPlan.Entity.WIKI_BUILD, fixture.oldBuild),
                        LockPlan.Key.single(LockPlan.Entity.WIKI_BUILD, fixture.newBuild),
                        LockPlan.Key.single(LockPlan.Entity.TOPIC_GENERATION, fixture.topic),
                        LockPlan.Key.single(LockPlan.Entity.SEARCH_INDEX_GENERATION, fixture.oldIndex),
                        LockPlan.Key.single(LockPlan.Entity.SEARCH_INDEX_GENERATION, fixture.newIndex));
                var sourceRows = fixture.source.locks(java.util.List.of(fixture.oldBuild, fixture.newBuild));
                var keys = new java.util.ArrayList<>(base);
                sourceRows.forEach(row -> keys.add(row.key()));
                LockPlan.acquireBusinessClosure(keys, key -> {
                    var closureRow = sourceRows.stream().filter(row -> LockPlan.ORDER.compare(row.key(), key) == 0).findFirst();
                    if (closureRow.isPresent()) {
                        closureRow.orElseThrow().require(connection, true);
                        return;
                    }
                    String table = switch (key.entity()) {
                        case POLICY_GUARD -> "policy_guard";
                        case PRINCIPAL_MAPPING_GUARD -> "principal_mapping_guard";
                        case WIKI_BUILD -> "wiki_build";
                        case TOPIC_GENERATION -> "topic_generation";
                        case SEARCH_INDEX_GENERATION -> "search_index_generation";
                        default -> throw new AssertionError(key.entity());
                    };
                    String idColumn = switch (key.entity()) {
                        case POLICY_GUARD -> "policy_domain_key";
                        case PRINCIPAL_MAPPING_GUARD -> "principal_mapping_domain_key";
                        case WIKI_BUILD -> "build_id";
                        case TOPIC_GENERATION -> "topic_key";
                        case SEARCH_INDEX_GENERATION -> "index_generation_id";
                        default -> throw new AssertionError(key.entity());
                    };
                    String stableId = new String(key.canonicalStableId(), StandardCharsets.UTF_8);
                    assertEquals(stableId, query(connection, "SELECT " + idColumn + " FROM " + table
                            + " WHERE " + idColumn + "=? FOR SHARE", row -> row.getString(1), stableId));
                }, () -> {
                    String selectedBuild = query(connection, """
                            SELECT active_build_id FROM topic_generation WHERE topic_key=? AND
                            active_index_generation_id=? AND publication_generation=1 AND source_epoch=1 FOR SHARE
                            """, row -> row.getString(1), fixture.topic, fixture.oldIndex);
                    String policyHash = query(connection, """
                            SELECT policy_hash FROM policy_guard WHERE policy_domain_key=? AND policy_version=1 FOR SHARE
                            """, row -> row.getString(1), fixture.policy);
                    fixture.source.verify(connection, java.util.List.of(fixture.oldBuild, fixture.newBuild));
                    return fixture.oldBuild.equals(selectedBuild)
                            && L028SourceClosure.digest(fixture.source.policyBytes).equals(policyHash) ? keys : java.util.List.of();
                });
            }

            @Override public void write(Transaction tx, String outcomeId) throws SQLException {
                fixture.publish(tx.businessConnection(), fixture.newBuild, fixture.newIndex, 1,
                        event.identity().immutableEventRef());
            }
        };
    }

    private static void verifyRaceState(LabVerifiedConnections observer, Fixture fixture, OutboxEvent oldEvent,
                                        OutboxEvent next, Claim oldClaim, long attempts, long outcomes,
                                        boolean completed) throws SQLException {
        try (var c = observer.open()) {
            System.out.printf("RACE-15-D synthetic readback=%d attempts=%d outcomes=%d completed=%s%n",
                    query(c, "SELECT CONNECTION_ID()", row -> row.getLong(1)), attempts, outcomes, completed);
            assertEquals(completed ? 2L : 1L, scalar(c,
                    "SELECT publication_generation FROM topic_generation WHERE topic_key=?", fixture.topic));
            assertEquals(0L, scalar(c, """
                    SELECT COUNT(*) FROM publication_event e INNER JOIN topic_generation t ON t.topic_key=e.topic_key
                    WHERE e.topic_key=? AND e.publication_generation>t.publication_generation
                    """, fixture.topic));
            assertEquals(attempts, scalar(c, "SELECT COUNT(*) FROM idempotency_attempt WHERE idempotency_record_id=?", oldClaim.recordId()));
            assertEquals(outcomes, scalar(c, "SELECT COUNT(*) FROM audit_event WHERE idempotency_record_id=?", oldClaim.recordId()));
            assertEquals(0, scalar(c, "SELECT COUNT(*) FROM audit_event WHERE event_id=?", fixture.id + "-rolled-back-audit"));
            assertEquals(0, scalar(c, "SELECT COUNT(*) FROM publication_event WHERE publication_event_id=?", oldEvent.identity().immutableEventRef()));
            assertEquals(0, scalar(c, "SELECT COUNT(*) FROM transactional_outbox WHERE outbox_event_id=?", oldEvent.id()));
            assertEquals(completed ? 1L : 0L, scalar(c, "SELECT COUNT(*) FROM transactional_outbox WHERE outbox_event_id=?", next.id()));
            assertEquals(completed ? 1L : 0L, scalar(c, "SELECT COUNT(*) FROM publication_event WHERE publication_event_id=?",
                    next.identity().immutableEventRef()));
            assertEquals(completed ? fixture.newIndex : fixture.oldIndex, query(c,
                    "SELECT active_index_generation_id FROM topic_generation WHERE topic_key=?",
                    row -> row.getString(1), fixture.topic));
        }
    }

    private static long scalar(Connection c, String sql, String value) throws SQLException {
        return query(c, sql, row -> row.getLong(1), value);
    }

    @Test
    void insertReceiptFailureRollsBackTheActualReceiptAndEffect() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var inserts = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections failAfterInsert = () -> {
            var physical = receiver.open();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        Object result = invokeJdbc(physical, method, args);
                        if ("prepareStatement".equals(method.getName()) && args[0] instanceof String sql
                                && sql.startsWith("INSERT INTO transactional_inbox")) {
                            return java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                                    new Class<?>[]{java.sql.PreparedStatement.class}, (statement, operation, parameters) -> {
                                        Object value = invokeJdbc(result, operation, parameters);
                                        if ("executeUpdate".equals(operation.getName())) {
                                            assertEquals(1, value);
                                            inserts.incrementAndGet();
                                            throw new SQLException("Synthetic SQL failure after actual receipt INSERT", "45000");
                                        }
                                        return value;
                                    });
                        }
                        return result;
                    });
        };
        assertEquals("45000", assertThrows(SQLException.class,
                () -> fixture.inbox(false, failAfterInsert, receiver).receiveOnce(event)).getSQLState());
        assertEquals(1, inserts.get());
        fixture.assertState(event, null, "stale", "ready");
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "orphan", "ready");
        System.out.println("INBOX-11 DB receipt and effect rolled back after insert: " + fixture.id);
    }

    @Test
    void realReceiverLockTimeoutExhaustsTheBoundedTransactionBudget() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var timeouts = new java.util.concurrent.atomic.AtomicInteger();
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections shortWait = () -> {
            var physical = receiver.open();
            try (var session = physical.createStatement()) {
                session.execute("SET SESSION innodb_lock_wait_timeout=1");
            }
            attempts.incrementAndGet();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        Object result = invokeJdbc(physical, method, args);
                        if ("prepareStatement".equals(method.getName())) {
                            return java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                                    new Class<?>[]{java.sql.PreparedStatement.class}, (statement, operation, parameters) -> {
                                        try {
                                            return invokeJdbc(result, operation, parameters);
                                        } catch (SQLException failure) {
                                            if (failure.getErrorCode() == 1205) timeouts.incrementAndGet();
                                            throw failure;
                                        }
                                    });
                        }
                        return result;
                    });
        };
        try (var holder = receiver.open()) {
            holder.setAutoCommit(false);
            try {
                assertEquals(fixture.oldIndex, query(holder,
                        "SELECT index_generation_id FROM search_index_generation WHERE index_generation_id=? FOR UPDATE",
                        row -> row.getString(1), fixture.oldIndex));
                assertEquals(RETRY, fixture.inbox(false, shortWait, receiver).receiveOnce(event));
                assertEquals(3, timeouts.get());
                assertEquals(3, attempts.get());
                fixture.assertState(event, null, "stale", "ready");
            } finally {
                holder.rollback();
            }
        }
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "orphan", "ready");
        System.out.println("INBOX-1205 real errno=1205, 3 transactions, no partial effect: " + fixture.id);
    }

    @Test
    void validIncomingEventWithConflictingPersistedReceiptDeadLettersUnderCurrentFence() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var fixtureWriter = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        var identity = event.verifiedPayload().identity();
        try (var connection = fixtureWriter.open()) {
            write(connection, """
                    INSERT INTO transactional_inbox (inbox_entry_id,consumer_scope,event_key,event_type,aggregate_ref,
                      immutable_event_ref,aggregate_generation,payload_hash,envelope_schema,disposition,effect_ref,
                      received_at,completed_at)
                    VALUES (?,?,?,?,?,?,?,?,'oa-outbox-event/v1','stale',NULL,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                    """, fixture.id + "-conflict-receipt", JdbcTransactionalInbox.SYNTHETIC_SCOPE, event.key(),
                    identity.type(), identity.aggregateRef(), identity.immutableEventRef() + "-different", identity.generation(), HASH);
        }
        var sender = new JdbcControlStore(fixtureWriter);
        var pump = new OutboxDelivery(sender, fixture.inbox(false), new OutboxDelivery.Policy(
                java.time.Duration.ofSeconds(5), java.time.Duration.ZERO, 2),
                java.time.Clock.fixed(Instant.now().plusSeconds(1), java.time.ZoneOffset.UTC));
        assertTrue(pump.deliver(event.id()));
        fixture.assertState(event, "stale", "stale", "ready");
        var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        try (var c = observer.open()) {
            assertEquals("dead_letter/INBOX_CONFLICT", query(c,
                    "SELECT CONCAT(delivery_status,'/',last_error_code) FROM transactional_outbox WHERE outbox_event_id=?",
                    row -> row.getString(1), event.id()));
        }
        System.out.println("INBOX-03 valid Outbox event versus seeded same-key persisted identity/hash conflict: " + fixture.id);
    }

    @Test
    void unknownBeforeCommitAbortsOldSessionAndDoesNotReplayAbsentReceipt() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var oldId = new java.util.concurrent.atomic.AtomicLong();
        var readbackId = new java.util.concurrent.atomic.AtomicLong();
        var opens = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections lostCommit = () -> {
            var physical = receiver.open();
            oldId.set(query(physical, "SELECT CONNECTION_ID()", row -> row.getLong(1)));
            opens.incrementAndGet();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        if ("commit".equals(method.getName())) {
                            throw new SQLException("Synthetic failure before commit reaches MySQL", "08006");
                        }
                        return invokeJdbc(physical, method, args);
                    });
        };
        JdbcControlStore.VerifiedConnections independentReadback = () -> {
            var read = receiver.open();
            try {
                readbackId.set(query(read, "SELECT CONNECTION_ID()", row -> row.getLong(1)));
                assertEquals(0L, scalar(read, """
                        SELECT COUNT(*) FROM information_schema.processlist WHERE ID=?
                        """, Long.toString(oldId.get())));
                return read;
            } catch (Exception | AssertionError failure) {
                read.close();
                throw failure;
            }
        };
        var unknown = assertThrows(JdbcControlStore.TransactionOutcomeUnknown.class,
                () -> fixture.inbox(false, lostCommit, independentReadback).receiveOnce(event));
        assertTrue(unknown.isolated());
        assertEquals(1, opens.get(), "Unknown commit must not replay its work");
        assertNotEquals(0, readbackId.get());
        assertNotEquals(oldId.get(), readbackId.get());
        fixture.assertState(event, null, "stale", "ready");
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "orphan", "ready");
        System.out.printf("INBOX-UNKNOWN-ABSENT fixture=%s closed=%d readback=%d%n", fixture.id, oldId.get(), readbackId.get());
    }

    @Test
    void physicalPrimaryCollisionDoesNotRetryOrKeepTheEffect() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var fixtureWriter = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        String usedId = fixture.id + "-another-receipt";
        try (var c = fixtureWriter.open()) {
            write(c, """
                    INSERT INTO transactional_inbox (inbox_entry_id,consumer_scope,event_key,event_type,aggregate_ref,
                        immutable_event_ref,aggregate_generation,payload_hash,envelope_schema,disposition,
                        received_at,completed_at)
                    VALUES (?,?,?,?,?, ?,1,?,'oa-outbox-event/v1','stale',UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                    """, usedId, JdbcTransactionalInbox.SYNTHETIC_SCOPE, fixture.id + "-unrelated-key",
                    TYPE, fixture.topic, fixture.id + "-old-pub", HASH);
        }
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var opens = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections collision = () -> {
            opens.incrementAndGet();
            return proxyInboxInsert(receiver.open(), (sql, method, args) -> {
                if ("setObject".equals(method.getName()) && Integer.valueOf(1).equals(args[0])) {
                    args[1] = usedId;
                }
                return invokeJdbc(sql, method, args);
            });
        };
        var failure = assertThrows(SQLException.class,
                () -> fixture.inbox(false, collision, receiver).receiveOnce(event));
        assertEquals(1062, failure.getErrorCode());
        assertEquals("23000", failure.getSQLState());
        assertTrue(failure.getMessage().endsWith("transactional_inbox.PRIMARY'"));
        assertEquals(1, opens.get());
        fixture.assertState(event, null, "stale", "ready");
        System.out.println("INBOX-PRIMARY real 1062 rolled back with no automatic retry: " + fixture.id);
    }

    @Test
    void targetUniqueKeyUsesNewPhysicalTransactionAndExistingStaleReceipt() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(1L, false);
        assertEquals(STALE, fixture.inbox(false).receiveOnce(event));
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var opened = new java.util.ArrayList<Long>();
        var rollbacks = new java.util.ArrayList<Long>();
        var duplicateKeys = new java.util.ArrayList<String>();
        JdbcControlStore.VerifiedConnections racedReceipt = () -> {
            var physical = receiver.open();
            long session = query(physical, "SELECT CONNECTION_ID()", row -> row.getLong(1));
            opened.add(session);
            if (opened.size() != 1) return physical;
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (connection, method, args) -> {
                        Object result = invokeJdbc(physical, method, args);
                        if ("rollback".equals(method.getName())) rollbacks.add(session);
                        if ("prepareStatement".equals(method.getName()) && args[0] instanceof String sql
                                && sql.contains("transactional_inbox")) {
                            return java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                                    new Class<?>[]{java.sql.PreparedStatement.class}, (statement, op, values) -> {
                                        try {
                                            Object response = invokeJdbc(result, op, values);
                                            if ("executeQuery".equals(op.getName()) && sql.stripTrailing().endsWith("FOR SHARE")) {
                                                // Deliver one empty observation after the real locking read. The next
                                                // INSERT and its duplicate-key error are both from MySQL.
                                                return java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                                                        new Class<?>[]{java.sql.ResultSet.class}, (rows, read, inputs) ->
                                                                "next".equals(read.getName()) ? false : invokeJdbc(response, read, inputs));
                                            }
                                            return response;
                                        } catch (SQLException failure) {
                                            if (failure.getErrorCode() == 1062) {
                                                assertEquals("23000", failure.getSQLState());
                                                assertTrue(failure.getMessage().endsWith("transactional_inbox.uk_1'"));
                                                duplicateKeys.add(failure.getSQLState());
                                            }
                                            throw failure;
                                        }
                                    });
                        }
                        return result;
                    });
        };
        assertEquals(STALE, fixture.inbox(false, racedReceipt, receiver).receiveOnce(event));
        assertEquals(java.util.List.of("23000"), duplicateKeys);
        assertEquals(2, opened.size());
        assertNotEquals(opened.get(0), opened.get(1));
        assertEquals(java.util.List.of(opened.get(0)), rollbacks);
        fixture.assertState(event, "stale", "stale", "ready");
        System.out.printf("INBOX-TARGET-UK errno=1062 key=transactional_inbox.uk_1 fixture=%s write=%d readback=%d injected=first-observation%n",
                fixture.id, opened.get(0), opened.get(1));
    }

    @Test
    void wrongStableKeyOrTypeFailsBeforeOpeningReceiverConnection() throws Exception {
        var fixture = new Fixture();
        var accepted = fixture.load(2L, false);
        JdbcControlStore.VerifiedConnections forbidden = () -> { throw new AssertionError("Admission must precede DB access"); };
        var inbox = fixture.inbox(false, forbidden, forbidden);
        var identity = accepted.verifiedPayload().identity();
        var wrongKey = OutboxEvent.prepare(accepted.id(), identity, Map.of(), new OutboxEvent.Admission() {
            @Override public String stableKey(OutboxEvent.Identity ignored) { return "wrong-stable-key"; }
            @Override public byte[] validateAndEncode(OutboxEvent.Identity ignored, Map<String, ?> m) { return new byte[]{1}; }
        });
        var wrongType = OutboxEvent.prepare(accepted.id(),
                new OutboxEvent.Identity("wrong-type", identity.aggregateRef(), identity.generation(), identity.immutableEventRef()),
                Map.of("target", fixture.oldIndex), ADMISSION);
        var absentGeneration = OutboxEvent.prepare(accepted.id(),
                new OutboxEvent.Identity(TYPE, identity.aggregateRef(), null, identity.immutableEventRef()),
                Map.of("target", fixture.oldIndex), ADMISSION);
        for (OutboxEvent event : java.util.List.of(wrongKey, wrongType, absentGeneration)) {
            var lease = new OutboxDelivery.Lease(event.id(), event.key(), event.identity().type(),
                    event.identity().aggregateRef(), event.identity().generation(), event.payload(), event.payloadHash(),
                    1, 1, accepted.expiresAt());
            assertThrows(OutboxDelivery.PayloadIntegrityFailure.class, () -> inbox.receiveOnce(lease));
        }
        fixture.assertState(accepted, null, "stale", "ready");
    }

    @Test
    void obsoleteReadyIndexIsIneligibleWithoutCommittedInvalidation() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var writer = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        try (var connection = writer.open()) {
            write(connection, "UPDATE search_index_generation SET status='ready' WHERE index_generation_id=?",
                    fixture.oldIndex);
        }
        assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, null, "ready", "ready");
        System.out.println("INBOX-AUTHORITY negative non-active without stale marker: " + fixture.id);
    }

    @Test
    void differentTopicAuthorityCannotBeReusedThroughACommittedOutbox() throws Exception {
        var fixture = new Fixture();
        var other = new Fixture();
        fixture.load(2L, false);
        other.load(1L, false);
        var crossTopic = OutboxEvent.prepare(fixture.id + "-wrong-pub-origin",
                new OutboxEvent.Identity(TYPE, fixture.topic, 2L, other.id + "-new-pub"),
                Map.of("target", fixture.oldIndex), ADMISSION);
        var sender = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        try (var c = sender.open()) {
            write(c, """
                    INSERT INTO transactional_outbox (outbox_event_id,event_key,event_type,aggregate_ref,
                       aggregate_generation,payload_bytes,payload_hash,created_at,next_attempt_at)
                    VALUES (?,?,?,?,?,?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                    """, crossTopic.id(), crossTopic.key(), TYPE, fixture.topic, 2L, crossTopic.payload(),
                    crossTopic.payloadHash());
        }
        var lease = new OutboxDelivery.Lease(crossTopic.id(), crossTopic.key(), TYPE, fixture.topic, 2L,
                crossTopic.payload(), crossTopic.payloadHash(), 1, 1, Instant.now().plusSeconds(30));
        assertEquals("Committed publication or index identity mismatch",
                assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(lease)).getMessage());
        fixture.assertState(lease, null, "stale", "ready");
        System.out.println("INBOX-AUTHORITY negative wrong-topic publication against committed Outbox: " + fixture.id);
    }

    @Test
    void distinctKeysAndPersistentReceiptsSurviveLaterTopicAdvancement() throws Exception {
        var appliedFixture = new Fixture();
        var staleFixture = new Fixture();
        var applied = appliedFixture.load(2L, false);
        var stale = staleFixture.load(1L, false);
        var receiver = appliedFixture.inbox(false);
        assertEquals(APPLIED, receiver.receiveOnce(applied));
        assertEquals(STALE, staleFixture.inbox(false).receiveOnce(stale));
        var sender = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        try (var connection = sender.open()) {
            connection.setAutoCommit(false);
            appliedFixture.versions(connection, appliedFixture.id + "-third-build", appliedFixture.id + "-third-index",
                    appliedFixture.newBuild, 2, appliedFixture.id + "-third-pub");
            staleFixture.versions(connection, staleFixture.id + "-third-build", staleFixture.id + "-third-index",
                    staleFixture.newBuild, 2, staleFixture.id + "-third-pub");
            connection.commit();
        }
        assertNotEquals(applied.key(), stale.key());
        assertEquals(DUPLICATE, receiver.receiveOnce(applied));
        assertEquals(STALE, staleFixture.inbox(false).receiveOnce(stale));
        var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        try (var read = observer.open()) {
            for (String topic : java.util.List.of(appliedFixture.topic, staleFixture.topic)) {
                assertEquals(3L, scalar(read, "SELECT publication_generation FROM topic_generation WHERE topic_key=?", topic));
            }
            for (String key : java.util.List.of(applied.key(), stale.key())) {
                assertEquals(1L, scalar(read, "SELECT COUNT(*) FROM transactional_inbox WHERE event_key=?", key));
            }
        }
        System.out.printf("INBOX-06 and stable applied/stale after generation advancement: %s,%s%n",
                appliedFixture.id, staleFixture.id);
    }

    @Test
    void futureClaimWithCommittedOutboxButWrongAuthorityIsRejected() throws Exception {
        var fixture = new Fixture();
        fixture.load(2L, false);
        var event = OutboxEvent.prepare(fixture.id + "-future-wrong-authority",
                new OutboxEvent.Identity(TYPE, fixture.topic, 3L, fixture.id + "-new-pub"),
                Map.of("target", fixture.oldIndex), ADMISSION);
        var writer = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        try (var c = writer.open()) {
            write(c, """
                    INSERT INTO transactional_outbox (outbox_event_id,event_key,event_type,aggregate_ref,
                        aggregate_generation,payload_bytes,payload_hash,created_at,next_attempt_at)
                    VALUES (?,?,?,?,?,?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                    """, event.id(), event.key(), TYPE, fixture.topic, 3L, event.payload(), event.payloadHash());
        }
        var lease = new OutboxDelivery.Lease(event.id(), event.key(), TYPE, fixture.topic, 3L,
                event.payload(), event.payloadHash(), 1, 1, Instant.now().plusSeconds(5));
        assertEquals("Committed publication or index identity mismatch",
                assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(lease)).getMessage());
        fixture.assertState(lease, null, "stale", "ready");
        System.out.println("INBOX-09B persisted Outbox with false future generation rejected: " + fixture.id);
    }

    @Test
    void injectedLowerAuthorityTriggersOneRollbackAndRetry() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var rollbacks = new java.util.concurrent.atomic.AtomicInteger();
        var checks = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections tracing = () -> {
            var c = receiver.open();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        Object result = invokeJdbc(c, method, args);
                        if ("rollback".equals(method.getName())) rollbacks.incrementAndGet();
                        return result;
                    });
        };
        var inbox = new JdbcTransactionalInbox(tracing, receiver, JdbcTransactionalInbox.SYNTHETIC_SCOPE, TYPE,
                ADMISSION, new JdbcTransactionalInbox.Domain() {
                    @Override public long lockAuthority(Connection c, OutboxEvent.PersistedPayload payload) {
                        checks.incrementAndGet();
                        return 1L;
                    }
                    @Override public String apply(Connection c, OutboxEvent.PersistedPayload payload) {
                        throw new AssertionError("Future branch must not apply");
                    }
                }, 3);
        assertEquals(RETRY, inbox.receiveOnce(event));
        assertEquals(1, rollbacks.get());
        assertEquals(1, checks.get());
        fixture.assertState(event, null, "stale", "ready");
        System.out.println("INBOX-09C injected Domain generation=1 event=2 real rollback: " + fixture.id);
    }

    @Test
    void realOutboxBackoffAndBudgetRejectExpiredFence() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var writer = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
        var reader = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        var store = new JdbcControlStore(writer);
        var policy = new OutboxDelivery.Policy(java.time.Duration.ofSeconds(5), java.time.Duration.ofSeconds(8), 2);
        Instant firstAt = Instant.now().plusSeconds(1).truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        var first = new java.util.concurrent.atomic.AtomicReference<OutboxDelivery.Lease>();
        var attempts = new java.util.concurrent.atomic.AtomicInteger();
        var sender = new OutboxDelivery(store, lease -> {
            assertEquals(1, attempts.incrementAndGet());
            first.set(lease);
            return RETRY;
        }, policy, java.time.Clock.fixed(firstAt, java.time.ZoneOffset.UTC));
        assertTrue(sender.deliver(event.id()));
        try (var c = reader.open()) {
            assertEquals("pending", query(c, "SELECT delivery_status FROM transactional_outbox WHERE outbox_event_id=?",
                    row -> row.getString(1), event.id()));
            assertEquals(java.time.LocalDateTime.ofInstant(firstAt.plusSeconds(8), java.time.ZoneOffset.UTC),
                    query(c, "SELECT next_attempt_at FROM transactional_outbox WHERE outbox_event_id=?",
                            row -> row.getObject(1, java.time.LocalDateTime.class), event.id()));
        }
        var early = new OutboxDelivery(store, lease -> { throw new AssertionError("Before backoff"); },
                policy, java.time.Clock.fixed(firstAt.plusSeconds(7), java.time.ZoneOffset.UTC));
        assertFalse(early.deliver(event.id()));
        Instant retryAt = firstAt.plusSeconds(8);
        var retry = new OutboxDelivery(store, lease -> {
            assertEquals(2, attempts.incrementAndGet());
            assertEquals(first.get().key(), lease.key());
            assertEquals(first.get().payloadHash(), lease.payloadHash());
            assertEquals(first.get().fence() + 1, lease.fence());
            assertFalse(store.finish(first.get(), retryAt, OutboxDelivery.DeliveryState.DELIVERED, null, null));
            return RETRY;
        }, policy, java.time.Clock.fixed(retryAt, java.time.ZoneOffset.UTC));
        assertTrue(retry.deliver(event.id()));
        assertFalse(retry.deliver(event.id()));
        assertEquals(2, attempts.get());
        try (var c = reader.open()) {
            assertEquals("dead_letter/DELIVERY_BUDGET/2", query(c, """
                    SELECT CONCAT(delivery_status,'/',last_error_code,'/',attempt_count)
                    FROM transactional_outbox WHERE outbox_event_id=?
                    """, row -> row.getString(1), event.id()));
        }
        fixture.assertState(event, null, "stale", "ready");
        System.out.println("INBOX-09D actual backoff, fence and DELIVERY_BUDGET: " + fixture.id);
    }

    @Test
    void failedAbortDoesNotReturnSuccessOrStartReadback() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        var opens = new java.util.concurrent.atomic.AtomicInteger();
        JdbcControlStore.VerifiedConnections unconfirmed = () -> {
            var c = receiver.open();
            opens.incrementAndGet();
            return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                        if (java.util.Set.of("commit", "abort").contains(method.getName())) {
                            throw new SQLException("Injected " + method.getName() + " failure", "08006");
                        }
                        return invokeJdbc(c, method, args);
                    });
        };
        JdbcControlStore.VerifiedConnections forbidden = () -> {
            throw new AssertionError("Readback must not run without confirmed isolation");
        };
        var unknown = assertThrows(JdbcControlStore.TransactionOutcomeUnknown.class,
                () -> fixture.inbox(false, unconfirmed, forbidden).receiveOnce(event));
        assertFalse(unknown.isolated());
        assertEquals(1, opens.get());
        assertTrue(java.util.Arrays.stream(unknown.getSuppressed()).anyMatch(x -> x.getMessage().contains("abort")));
        fixture.assertState(event, null, "stale", "ready");
        System.out.println("INBOX-UNKNOWN-ABORT-FAILED fail closed fixture=" + fixture.id);
    }

    @Test
    void receiverCannotUpdateOrDeleteInboxDuringFixtureWindow() throws SQLException {
        var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
        try (var c = receiver.open(); var sql = c.createStatement()) {
            for (String statement : java.util.List.of(
                    "UPDATE transactional_inbox SET disposition='stale' WHERE 1=0",
                    "DELETE FROM transactional_inbox WHERE 1=0")) {
                assertEquals(1142, assertThrows(SQLException.class, () -> sql.executeUpdate(statement)).getErrorCode());
            }
            System.out.println("INBOX-PERMISSION actual UPDATE and DELETE denied");
        }
    }

    @FunctionalInterface
    private interface StatementCall {
        Object run(Object statement, java.lang.reflect.Method method, Object[] args) throws Throwable;
    }

    private static Connection proxyInboxInsert(Connection physical, StatementCall call) {
        return (Connection) java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    Object result = invokeJdbc(physical, method, args);
                    if ("prepareStatement".equals(method.getName()) && args[0] instanceof String sql
                            && sql.startsWith("INSERT INTO transactional_inbox")) {
                        return java.lang.reflect.Proxy.newProxyInstance(Connection.class.getClassLoader(),
                                new Class<?>[]{java.sql.PreparedStatement.class}, (stmt, operation, values) ->
                                        call.run(result, operation, values));
                    }
                    return result;
                });
    }

    private static Object invokeJdbc(Object jdbc, java.lang.reflect.Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(jdbc, args);
        } catch (java.lang.reflect.InvocationTargetException failure) {
            throw failure.getCause();
        }
    }

    /** M1 uses this exact FK fixture and authority logic with independently verified connection sources. */
    public static void runM1PublicationCases(JdbcControlStore.VerifiedConnections writer,
                                             JdbcControlStore.VerifiedConnections receiver,
                                             JdbcControlStore.VerifiedConnections readback) throws Exception {
        var applied = new Fixture();
        var current = applied.load(2, false, false, writer);
        assertEquals(APPLIED, applied.inbox(false, receiver, readback).receiveOnce(current));
        applied.assertState(current, "applied", "orphan", "ready", readback);
        assertEquals(DUPLICATE, applied.inbox(false, readback, readback).receiveOnce(current));
        applied.assertState(current, "applied", "orphan", "ready", readback);
        System.out.println("M1-L028 applied and physical reconnect dedupe PASS");

        var stale = new Fixture();
        var historical = stale.load(1, false, false, writer);
        assertEquals(STALE, stale.inbox(false, receiver, readback).receiveOnce(historical));
        assertEquals(STALE, stale.inbox(false, readback, readback).receiveOnce(historical));
        stale.assertState(historical, "stale", "stale", "ready", readback);
        System.out.println("M1-L028 historical publication stale without effect PASS");

        var rollback = new Fixture();
        var retry = rollback.load(2, false, false, writer);
        assertThrows(SQLException.class, () -> rollback.inbox(true, receiver, readback).receiveOnce(retry));
        rollback.assertState(retry, null, "stale", "ready", readback);
        assertEquals(APPLIED, rollback.inbox(false, receiver, readback).receiveOnce(retry));
        rollback.assertState(retry, "applied", "orphan", "ready", readback);
        System.out.println("M1-L028 failed effect rollback and retry PASS");
    }

    private static final class Fixture {
        final String id = "l028-" + UUID.randomUUID().toString().replace("-", "");
        final String topic = id + "-topic";
        final String user = id + "-principal";
        final String page = id + "-page";
        final String policy = id + "-policy";
        final String mappingDomain = id + "-principal-map";
        final String scope = id + "-scope";
        final String oldBuild = id + "-old-build";
        final String newBuild = id + "-new-build";
        final String oldIndex = id + "-old-index";
        final String newIndex = id + "-new-index";
        L028SourceClosure source;

        OutboxDelivery.Lease load(long generation, boolean requestActiveIndex) throws Exception {
            return load(generation, requestActiveIndex, false);
        }

        OutboxDelivery.Lease load(long generation, boolean requestActiveIndex, boolean race) throws Exception {
            return load(generation, requestActiveIndex, race,
                    L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET"));
        }

        OutboxDelivery.Lease load(long generation, boolean requestActiveIndex, boolean race,
                                  JdbcControlStore.VerifiedConnections loading) throws Exception {
            if (race) source = new L028SourceClosure(id, topic, user, policy, scope, mappingDomain);
            byte[] policyBytes = source == null ? "{}".getBytes(StandardCharsets.UTF_8) : source.policyBytes;
            String policyHash = source == null ? HASH : L028SourceClosure.digest(policyBytes);
            String mappingHash = source == null ? HASH : L028SourceClosure.digest(source.mappingBytes);
            String publication = id + (generation == 1 ? "-old-pub" : "-new-pub");
            var projected = new OutboxEvent.Identity(TYPE, topic, generation, publication);
            var event = OutboxEvent.prepare(id + "-outbox", projected, Map.of("target", requestActiveIndex ? newIndex : oldIndex), ADMISSION);
            try (var fixture = loading.open()) {
                fixture.setAutoCommit(false);
                try {
                    write(fixture, """
                            INSERT INTO experiment_principal (principal_id,principal_key,enabled,created_at,updated_at)
                            VALUES (?,?,1,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                            """, user, user);
                    write(fixture, """
                            INSERT INTO policy_version (policy_domain_key,policy_version,policy_hash,created_at,created_by)
                            VALUES (?,1,?,UTC_TIMESTAMP(6),?)
                            """, policy, policyHash, user);
                    write(fixture, """
                            INSERT INTO policy_definition
                              (policy_domain_key,policy_version,schema_version,definition_jcs_bytes,policy_hash)
                            VALUES (?,1,'l028-fixture',?,?)
                            """, policy, policyBytes, policyHash);
                    write(fixture, """
                            INSERT INTO policy_guard (policy_domain_key,policy_version,policy_hash,updated_at)
                            VALUES (?,1,?,UTC_TIMESTAMP(6))
                            """, policy, policyHash);
                    write(fixture, """
                            INSERT INTO principal_mapping_domain
                                (principal_mapping_domain_key,mapping_version,mapping_hash,updated_at)
                            VALUES (?,1,?,UTC_TIMESTAMP(6))
                            """, mappingDomain, mappingHash);
                    write(fixture, """
                            INSERT INTO principal_mapping_guard
                                (principal_mapping_domain_key,mapping_version,mapping_hash,updated_at)
                            VALUES (?,1,?,UTC_TIMESTAMP(6))
                            """, mappingDomain, mappingHash);
                    write(fixture, """
                            INSERT INTO access_scope (access_scope_id,policy_domain_key,role_mode,department_mode,
                                                      metadata_visibility,body_visibility,policy_version)
                            VALUES (?,?,'UNRESTRICTED','UNRESTRICTED','DENY','DENY',1)
                            """, scope, policy);
                    write(fixture, """
                            INSERT INTO topic_generation (topic_key,source_epoch,updated_at)
                            VALUES (?,1,UTC_TIMESTAMP(6))
                            """, topic);
                    write(fixture, """
                            INSERT INTO wiki_page (wiki_page_id,topic_key,title,access_scope_id,lifecycle_status)
                            VALUES (?,?,'L-028 isolated synthetic receiver',?,'active')
                            """, page, topic, scope);
                    if (source != null) source.load(fixture);
                    versions(fixture, oldBuild, oldIndex, null, 0, id + "-old-pub");
                    versions(fixture, newBuild, newIndex, oldBuild, 1, race ? null : id + "-new-pub");
                    if (!race) {
                    write(fixture, """
                            INSERT INTO transactional_outbox
                              (outbox_event_id,event_key,event_type,aggregate_ref,aggregate_generation,payload_bytes,
                               payload_hash,created_at,next_attempt_at)
                            VALUES (?,?,?,?,?,?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                            """, event.id(), event.key(), TYPE, topic, generation, event.payload(), event.payloadHash());
                    }
                    fixture.commit();
                } finally {
                    fixture.rollback();
                }
            }
            return new OutboxDelivery.Lease(event.id(), event.key(), TYPE, topic, generation, event.payload(),
                    event.payloadHash(), 1, 1, Instant.now().plusSeconds(30));
        }

        private void versions(Connection c, String build, String index, String earlier, int prior, String event) throws SQLException {
            byte[] emptyList = "[]".getBytes(StandardCharsets.UTF_8);
            String snapshotHash = source == null ? HASH : L028SourceClosure.digest(source.buildBytes(build));
            String policyHash = source == null ? HASH : L028SourceClosure.digest(source.policyBytes);
            byte[] aclHashes = source == null ? emptyList : L028SourceClosure.bytes(java.util.List.of(L028SourceClosure.digest(source.aclBytes)));
            byte[] scopeBytes = source == null ? emptyList : source.aclBytes;
            String artifactHash = source == null ? null : L028SourceClosure.digest(build.getBytes(StandardCharsets.UTF_8));
            String indexHash = source == null ? HASH : L028SourceClosure.digest(index.getBytes(StandardCharsets.UTF_8));
            write(c, """
                    INSERT INTO wiki_build
                      (build_id,wiki_page_id,topic_key,captured_source_epoch,expected_publication_generation,
                       expected_active_build_id,schema_version,as_of,build_source_snapshot_hash,policy_version,
                       policy_hash,source_acl_snapshot_hashes_jcs,final_access_scope_snapshot_jcs,
                       principal_mapping_version,workflow_status,artifact_ref,output_hash,created_by,created_at)
                    VALUES (?,?,?,1,?,?,'l028-fixture',UTC_TIMESTAMP(6),?,1,?,?,?,1,'ready',?,?,?,UTC_TIMESTAMP(6))
                    """, build, page, topic, prior, earlier, snapshotHash, policyHash, aclHashes, scopeBytes,
                    artifactHash == null ? null : "fixture-artifact/" + artifactHash, artifactHash, user);
            write(c, """
                    INSERT INTO search_index_generation
                      (index_generation_id,topic_key,build_id,expected_publication_generation,
                       target_publication_generation,source_epoch,expected_active_build_id,index_content_hash,
                       index_type,status,artifact_ref,created_at)
                    VALUES (?,?,?,?,?,1,?,?,'l028-fixture','ready','synthetic-ref',UTC_TIMESTAMP(6))
                    """, index, topic, build, prior, prior + 1, earlier, indexHash);
            if (source != null) source.installBuildSnapshot(c, build, index, artifactHash, indexHash);
            if (event != null) publish(c, build, index, prior, event);
        }

        private void publish(Connection c, String build, String index, int prior, String event) throws SQLException {
            var priorTopic = topicAuthority(c, topic, true);
            if (priorTopic == null || priorTopic.generation() != prior
                    || (prior > 0 && (!priorTopic.available() || priorTopic.index() == null || priorTopic.build() == null))) {
                throw new SQLException("Synthetic publication authority changed");
            }
            if (prior > 0) {
                write(c, """
                        UPDATE search_index_generation SET status='stale'
                        WHERE index_generation_id=? AND topic_key=? AND status='ready'
                        """, priorTopic.index(), topic);
                write(c, "UPDATE wiki_build SET workflow_status='stale' WHERE build_id=? AND workflow_status='active'", priorTopic.build());
            }
            write(c, "UPDATE wiki_build SET workflow_status='active' WHERE build_id=? AND workflow_status='ready'", build);
            write(c, """
                    UPDATE topic_generation SET publication_generation=?,active_build_id=?,
                       active_index_generation_id=?,availability_state='available' WHERE topic_key=?
                    """, prior + 1, build, index, topic);
            write(c, """
                    INSERT INTO publication_event
                      (publication_event_id,topic_key,prior_publication_generation,publication_generation,
                       build_id,index_generation_id,source_epoch,actor_principal_id,request_id,occurred_at,result_hash)
                    VALUES (?,?,?,?,?,?,1,?,?,UTC_TIMESTAMP(6),?)
                    """, event, topic, prior, prior + 1, build, index, user, event, HASH);
        }

        JdbcTransactionalInbox inbox(boolean failAfterEffect) throws SQLException {
            var receiver = L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
            return inbox(failAfterEffect, receiver, receiver);
        }

        JdbcTransactionalInbox inbox(boolean failAfterEffect, JdbcControlStore.VerifiedConnections transactions,
                                     JdbcControlStore.VerifiedConnections independentReadback) {
            return new JdbcTransactionalInbox(transactions, independentReadback, JdbcTransactionalInbox.SYNTHETIC_SCOPE,
                    TYPE, ADMISSION, new JdbcTransactionalInbox.Domain() {
                @Override
                public long lockAuthority(Connection connection, OutboxEvent.PersistedPayload event) throws SQLException {
                    String topicKey = event.identity().aggregateRef();
                    String target = new String(event.metadataBytes(), StandardCharsets.US_ASCII);
                    String eventRef = event.identity().immutableEventRef();
                    long generation = event.identity().generation();
                    var policyState = query(connection, """
                            SELECT policy_version,policy_hash FROM policy_guard WHERE policy_domain_key=? FOR SHARE
                            """, row -> new Version(row.getLong(1), row.getString(2)), policy);
                    var mapping = query(connection, """
                            SELECT mapping_version,mapping_hash FROM principal_mapping_guard
                            WHERE principal_mapping_domain_key=? FOR SHARE
                            """, row -> new Version(row.getLong(1), row.getString(2)), mappingDomain);
                    if (policyState == null || mapping == null || !(source == null ? HASH : L028SourceClosure.digest(source.mappingBytes)).equals(mapping.hash())) {
                        throw new SQLException("Missing or mismatched authority Guard");
                    }

                    var expectedTopic = topicAuthority(connection, topicKey, false);
                    if (expectedTopic == null || !expectedTopic.available() || target.equals(expectedTopic.index())) {
                        throw new SQLException("Expected an available topic and non-active target");
                    }
                    if (source != null) {
                        for (var lock : source.locks(java.util.List.of(expectedTopic.build()))) {
                            if (lock.key().entity().layer() >= LockPlan.Entity.WIKI_BUILD.layer()) continue;
                            lock.require(connection, true);
                        }
                    }
                    var build = query(connection, """
                            SELECT captured_source_epoch,expected_publication_generation,policy_version,policy_hash,
                                   principal_mapping_version,workflow_status
                            FROM wiki_build WHERE build_id=? AND topic_key=? FOR SHARE
                            """, row -> new Build(row.getLong(1), row.getLong(2), row.getLong(3), row.getString(4),
                            row.getLong(5), row.getString(6)), expectedTopic.build(), topicKey);
                    if (source != null) {
                        for (var lock : source.locks(java.util.List.of(expectedTopic.build()))) {
                            if (lock.key().entity().layer() < LockPlan.Entity.WIKI_BUILD.layer()) continue;
                            lock.require(connection, true);
                        }
                        source.verify(connection, java.util.List.of(expectedTopic.build()));
                    }
                    var active = topicAuthority(connection, topicKey, true);
                    if (!expectedTopic.equals(active)) throw new LockPlan.ClosureChanged();
                    if (build == null || build.epoch() != active.epoch() || build.prior() + 1 != active.generation()
                            || build.policyVersion() != policyState.number() || !build.policyHash().equals(policyState.hash())
                            || build.mappingVersion() != mapping.number() || !"active".equals(build.state())) {
                        throw new SQLException("Active Build does not match authority");
                    }
                    Index current = null;
                    Index previous = null;
                    for (String indexId : java.util.List.of(active.index(), target).stream().sorted().toList()) {
                        Index index = query(connection, """
                                SELECT build_id,source_epoch,target_publication_generation,status
                                FROM search_index_generation WHERE index_generation_id=? AND topic_key=? FOR UPDATE
                                """, row -> new Index(row.getString(1), row.getLong(2), row.getLong(3), row.getString(4)),
                                indexId, topicKey);
                        if (indexId.equals(active.index())) current = index;
                        else previous = index;
                    }
                    var authorityEvent = query(connection, """
                            SELECT source_epoch,publication_generation,prior_publication_generation,build_id,index_generation_id
                            FROM publication_event WHERE publication_event_id=? AND topic_key=? FOR SHARE
                            """, row -> new Publication(row.getLong(1), row.getLong(2), row.getLong(3),
                            row.getString(4), row.getString(5)), eventRef, topicKey);
                    if (current == null || !current.build().equals(active.build()) || current.epoch() != active.epoch()
                            || current.generation() != active.generation() || !"ready".equals(current.status())
                            || previous == null || previous.epoch() != active.epoch()
                            || previous.generation() >= active.generation()
                            || !java.util.Set.of("stale", "orphan").contains(previous.status())
                            || authorityEvent == null || authorityEvent.epoch() != active.epoch()
                            || authorityEvent.generation() != generation || authorityEvent.prior() + 1 != generation) {
                        throw new SQLException("Committed publication or index identity mismatch");
                    }
                    if (generation == active.generation()
                            && (!authorityEvent.build().equals(active.build()) || !authorityEvent.index().equals(active.index())
                            || authorityEvent.prior() != previous.generation() || !"stale".equals(previous.status()))) {
                        throw new SQLException("Publication does not supersede the locked cleanup target");
                    }
                    if (generation < active.generation()
                            && (!authorityEvent.build().equals(previous.build()) || !authorityEvent.index().equals(target)
                            || generation != previous.generation())) {
                        throw new SQLException("Historical publication does not match the locked index");
                    }
                    return active.generation();
                }

                @Override
                public String apply(Connection connection, OutboxEvent.PersistedPayload event) throws SQLException {
                    String target = new String(event.metadataBytes(), StandardCharsets.US_ASCII);
                    write(connection, """
                            UPDATE search_index_generation SET status='orphan'
                            WHERE index_generation_id=? AND topic_key=? AND status='stale'
                            """, target, event.identity().aggregateRef());
                    if (failAfterEffect) throw new SQLException("Synthetic fault after index write");
                    return target;
                }
            }, 3);
        }

        void assertState(OutboxDelivery.Lease event, String receipt, String previous, String active) throws Exception {
            assertState(event, receipt, previous, active,
                    L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET"));
        }

        void assertState(OutboxDelivery.Lease event, String receipt, String previous, String active,
                         JdbcControlStore.VerifiedConnections observer) throws Exception {
            try (var read = observer.open()) {
                assertEquals(receipt, query(read,
                        "SELECT disposition FROM transactional_inbox WHERE consumer_scope=? AND event_key=?",
                        row -> row.getString(1), JdbcTransactionalInbox.SYNTHETIC_SCOPE, event.key()));
                assertEquals(previous, query(read, "SELECT status FROM search_index_generation WHERE index_generation_id=?",
                        row -> row.getString(1), oldIndex));
                assertEquals(active, query(read, "SELECT status FROM search_index_generation WHERE index_generation_id=?",
                        row -> row.getString(1), newIndex));
                assertEquals(newIndex, query(read, "SELECT active_index_generation_id FROM topic_generation WHERE topic_key=?",
                        row -> row.getString(1), topic));
            }
        }

        private static Authority topicAuthority(Connection connection, String topicKey, boolean lock)
                throws SQLException {
            return query(connection, """
                    SELECT publication_generation,active_build_id,active_index_generation_id,source_epoch,availability_state
                    FROM topic_generation WHERE topic_key=?
                    """ + (lock ? " FOR SHARE" : ""), row -> new Authority(row.getLong(1), row.getString(2),
                    row.getString(3), row.getLong(4), "available".equals(row.getString(5))), topicKey);
        }

        private record Authority(long generation, String build, String index, long epoch, boolean available) {}
        private record Version(long number, String hash) {}
        private record Build(long epoch, long prior, long policyVersion, String policyHash, long mappingVersion, String state) {}
        private record Index(String build, long epoch, long generation, String status) {}
        private record Publication(long epoch, long generation, long prior, String build, String index) {}
    }

    private static void write(Connection c, String statement, Object... args) throws SQLException {
        assertEquals(1, update(c, statement, args));
    }
}
