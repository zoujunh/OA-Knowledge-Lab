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
class L028ReceiverMysqlTest {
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
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "stale", "ready");
        assertEquals(DUPLICATE, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "stale", "ready");
        System.out.println("INBOX-01/02 durable applied and duplicate; active stays ready: " + fixture.id);
    }

    @Test
    void generationBelowAuthorityPersistsStaleWithNoEffect() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(1L, false);
        assertEquals(STALE, fixture.inbox(false).receiveOnce(event));
        assertEquals(STALE, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "stale", "ready", "ready");
        System.out.println("INBOX-08 durable stale and duplicate stale: " + fixture.id);
    }

    @Test
    void effectFaultRollsBackAndTheSameEventCanBeRetried() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        assertThrows(SQLException.class, () -> fixture.inbox(true).receiveOnce(event));
        fixture.assertState(event, null, "ready", "ready");
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "stale", "ready");
        System.out.println("INBOX-10/12 effect fault rollback and retry: " + fixture.id);
    }

    @Test
    void actualActiveIndexIsRejectedEvenWithAValidCommittedOutbox() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, true);
        assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, null, "ready", "ready");
        System.out.println("INBOX-ACTIVE protected current index: " + fixture.id);
    }

    @Test
    void twoPhysicalConnectionsRaceForTheSameFirstReceipt() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var ready = new java.util.concurrent.CountDownLatch(2);
        var go = new java.util.concurrent.CountDownLatch(1);
        var workers = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            java.util.concurrent.Callable<OutboxDelivery.Acknowledgement> receive = () -> {
                ready.countDown();
                assertTrue(go.await(5, java.util.concurrent.TimeUnit.SECONDS));
                return fixture.inbox(false).receiveOnce(event);
            };
            var first = workers.submit(receive);
            var second = workers.submit(receive);
            assertTrue(ready.await(5, java.util.concurrent.TimeUnit.SECONDS));
            go.countDown();
            assertEquals(java.util.Set.of(APPLIED, DUPLICATE), java.util.Set.of(
                    first.get(20, java.util.concurrent.TimeUnit.SECONDS), second.get(20, java.util.concurrent.TimeUnit.SECONDS)));
            fixture.assertState(event, "applied", "stale", "ready");
            System.out.println("INBOX-07 first delivery physical race: " + fixture.id);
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
        fixture.assertState(event, "applied", "stale", "ready");
        System.out.println("INBOX-13/16 real commit then proxy exception, authoritative readback: " + fixture.id);
    }

    @Test
    void validEnvelopeWithDifferentOutboxProjectionCannotClaimReceipt() throws Exception {
        var fixture = new Fixture();
        var event = fixture.load(2L, false);
        var wrongSource = new OutboxDelivery.Lease(event.id() + "-missing", event.key(), event.type(), event.aggregateRef(),
                event.generation(), event.payload(), event.payloadHash(), 1, 1, event.expiresAt());
        assertThrows(SQLException.class, () -> fixture.inbox(false).receiveOnce(wrongSource));
        fixture.assertState(event, null, "ready", "ready");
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
        fixture.assertState(event, "applied", "stale", "ready");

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
        fixture.assertState(event, "applied", "stale", "ready");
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
            var resumed = tasks.submit(() -> recovery.recover(request, recoveryStore, audit));
            try (var diagnostic = fixtureSource.open()) {
                long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(12);
                boolean waiting = false;
                while (!waiting && System.nanoTime() < deadline) {
                    if (resumed.isDone()) fail("Recovery completed before the old holder rolled back");
                    waiting = query(diagnostic, """
                            SELECT COUNT(*) FROM information_schema.PROCESSLIST
                            WHERE ID=? AND INFO LIKE '%FROM idempotency_record%FOR UPDATE%'
                            """, row -> row.getInt(1), recoveryConnection.get()) == 1;
                    if (!waiting) Thread.sleep(20);
                }
                assertTrue(waiting, "No recovery Record locking read observed");
                assertNotEquals(lockedConnection.get(), recoveryConnection.get());
                long diagnosticId = query(diagnostic, "SELECT CONNECTION_ID()", row -> row.getLong(1));
                System.out.printf("RACE-15-D synthetic holder=%d waiter=%d observer=%d%n",
                        lockedConnection.get(), recoveryConnection.get(), diagnosticId);
                verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 1, 0, false);
            }
            fault.countDown();
            assertEquals("45000", old.get(15, java.util.concurrent.TimeUnit.SECONDS).getSQLState());
            var next = resumed.get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(Result.EXECUTE, next.result());
            assertNotEquals(claim.attemptId(), next.claim().attemptId());
            verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 2, 1, false);
            assertThrows(IllegalStateException.class,
                    () -> owner.succeed(claim, oldEvent.id(), "OK", audit, java.util.List.of(oldEvent), publish(fixture, oldEvent)));
            recovery.succeed(next.claim(), nextEvent.id(), "OK", audit, java.util.List.of(nextEvent), publish(fixture, nextEvent));
            verifyRaceState(observer, fixture, oldEvent, nextEvent, claim, 2, 2, true);
            var sender = new OutboxDelivery(store, fixture.inbox(false), new OutboxDelivery.Policy(
                    java.time.Duration.ofSeconds(5), java.time.Duration.ZERO, 2),
                    java.time.Clock.fixed(recoverAt.plusSeconds(1), java.time.ZoneOffset.UTC));
            assertTrue(sender.deliver(nextEvent.id()));
            try (var read = observer.open()) {
                assertEquals("applied", query(read, "SELECT disposition FROM transactional_inbox WHERE event_key=?",
                        row -> row.getString(1), nextEvent.key()));
                assertEquals("ready", query(read, "SELECT status FROM search_index_generation WHERE index_generation_id=?",
                        row -> row.getString(1), fixture.newIndex));
                assertEquals("stale", query(read, "SELECT status FROM search_index_generation WHERE index_generation_id=?",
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

    private static void await(java.util.concurrent.CountDownLatch latch) throws SQLException {
        try {
            if (!latch.await(15, java.util.concurrent.TimeUnit.SECONDS)) throw new SQLException("Fixture latch expired");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new SQLException("Fixture interrupted", interrupted);
        }
    }

    private static ControlPlane control(JdbcControlStore store, Instant clock) {
        return new ControlPlane(store, new Approval() {
            @Override public Policy policyFor(Request request) {
                return new Policy(java.time.Duration.ofSeconds(30), 2, true, true);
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
                var keys = java.util.List.of(
                        LockPlan.Key.single(LockPlan.Entity.POLICY_GUARD, fixture.policy),
                        LockPlan.Key.single(LockPlan.Entity.WIKI_BUILD, fixture.oldBuild),
                        LockPlan.Key.single(LockPlan.Entity.WIKI_BUILD, fixture.newBuild),
                        LockPlan.Key.single(LockPlan.Entity.TOPIC_GENERATION, fixture.topic),
                        LockPlan.Key.single(LockPlan.Entity.SEARCH_INDEX_GENERATION, fixture.oldIndex),
                        LockPlan.Key.single(LockPlan.Entity.SEARCH_INDEX_GENERATION, fixture.newIndex));
                LockPlan.acquireBusinessClosure(keys, key -> {
                    String table = switch (key.entity()) {
                        case POLICY_GUARD -> "policy_guard";
                        case WIKI_BUILD -> "wiki_build";
                        case TOPIC_GENERATION -> "topic_generation";
                        case SEARCH_INDEX_GENERATION -> "search_index_generation";
                        default -> throw new AssertionError(key.entity());
                    };
                    String idColumn = switch (key.entity()) {
                        case POLICY_GUARD -> "policy_domain_key";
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
                    return fixture.oldBuild.equals(selectedBuild) && HASH.equals(policyHash) ? keys : java.util.List.of();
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
        fixture.assertState(event, null, "ready", "ready");
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "stale", "ready");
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
                fixture.assertState(event, null, "ready", "ready");
            } finally {
                holder.rollback();
            }
        }
        assertEquals(APPLIED, fixture.inbox(false).receiveOnce(event));
        fixture.assertState(event, "applied", "stale", "ready");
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
                    identity.type(), identity.aggregateRef(), identity.immutableEventRef(), identity.generation(), HASH);
        }
        var sender = new JdbcControlStore(fixtureWriter);
        var pump = new OutboxDelivery(sender, fixture.inbox(false), new OutboxDelivery.Policy(
                java.time.Duration.ofSeconds(5), java.time.Duration.ZERO, 2),
                java.time.Clock.fixed(Instant.now().plusSeconds(1), java.time.ZoneOffset.UTC));
        assertTrue(pump.deliver(event.id()));
        fixture.assertState(event, "stale", "ready", "ready");
        var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        try (var c = observer.open()) {
            assertEquals("dead_letter/INBOX_CONFLICT", query(c,
                    "SELECT CONCAT(delivery_status,'/',last_error_code) FROM transactional_outbox WHERE outbox_event_id=?",
                    row -> row.getString(1), event.id()));
        }
        System.out.println("INBOX-03 valid Outbox event versus seeded same-key persisted hash conflict: " + fixture.id);
    }

    private static Object invokeJdbc(Object jdbc, java.lang.reflect.Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(jdbc, args);
        } catch (java.lang.reflect.InvocationTargetException failure) {
            throw failure.getCause();
        }
    }

    private static final class Fixture {
        final String id = "l028-" + UUID.randomUUID().toString().replace("-", "");
        final String topic = id + "-topic";
        final String user = id + "-principal";
        final String page = id + "-page";
        final String policy = id + "-policy";
        final String scope = id + "-scope";
        final String oldBuild = id + "-old-build";
        final String newBuild = id + "-new-build";
        final String oldIndex = id + "-old-index";
        final String newIndex = id + "-new-index";

        OutboxDelivery.Lease load(long generation, boolean requestActiveIndex) throws Exception {
            return load(generation, requestActiveIndex, false);
        }

        OutboxDelivery.Lease load(long generation, boolean requestActiveIndex, boolean race) throws Exception {
            var loading = L028DictionaryTest.verified("oa_l028_fixture", "OA_L028_FIXTURE_SECRET");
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
                            """, policy, HASH, user);
                    write(fixture, """
                            INSERT INTO policy_definition
                              (policy_domain_key,policy_version,schema_version,definition_jcs_bytes,policy_hash)
                            VALUES (?,1,'l028-fixture',?,?)
                            """, policy, "{}".getBytes(StandardCharsets.UTF_8), HASH);
                    write(fixture, """
                            INSERT INTO policy_guard (policy_domain_key,policy_version,policy_hash,updated_at)
                            VALUES (?,1,?,UTC_TIMESTAMP(6))
                            """, policy, HASH);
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
            write(c, """
                    INSERT INTO wiki_build
                      (build_id,wiki_page_id,topic_key,captured_source_epoch,expected_publication_generation,
                       expected_active_build_id,schema_version,as_of,build_source_snapshot_hash,policy_version,
                       policy_hash,source_acl_snapshot_hashes_jcs,final_access_scope_snapshot_jcs,
                       principal_mapping_version,workflow_status,created_by,created_at)
                    VALUES (?,?,?,1,?,?,'l028-fixture',UTC_TIMESTAMP(6),?,1,?,?,?,1,'ready',?,UTC_TIMESTAMP(6))
                    """, build, page, topic, prior, earlier, HASH, HASH, emptyList, emptyList, user);
            write(c, """
                    INSERT INTO search_index_generation
                      (index_generation_id,topic_key,build_id,expected_publication_generation,
                       target_publication_generation,source_epoch,expected_active_build_id,index_content_hash,
                       index_type,status,artifact_ref,created_at)
                    VALUES (?,?,?,?,?,1,?,?,'l028-fixture','ready','synthetic-ref',UTC_TIMESTAMP(6))
                    """, index, topic, build, prior, prior + 1, earlier, HASH);
            if (event != null) publish(c, build, index, prior, event);
        }

        private void publish(Connection c, String build, String index, int prior, String event) throws SQLException {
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
                    String hash = query(connection,
                            "SELECT policy_hash FROM policy_guard WHERE policy_domain_key=? FOR SHARE",
                            row -> row.getString(1), policy);
                    if (!HASH.equals(hash)) throw new SQLException("Fixture policy mismatch");
                    var active = query(connection, """
                            SELECT publication_generation,active_build_id,active_index_generation_id,source_epoch
                            FROM topic_generation WHERE topic_key=? FOR SHARE
                            """, r -> new Authority(r.getLong(1), r.getString(2), r.getString(3), r.getLong(4)), topic);
                    if (active == null || active.epoch() != 1 || !newBuild.equals(active.build())
                            || !newIndex.equals(active.index())) throw new SQLException("Fixture active pair mismatch");
                    String target = new String(event.metadataBytes(), StandardCharsets.US_ASCII);
                    Long previous = query(connection, """
                            SELECT target_publication_generation FROM search_index_generation
                            WHERE index_generation_id=? AND topic_key=? FOR UPDATE
                            """, row -> row.getLong(1), target, topic);
                    Long authorityEvent = query(connection, """
                            SELECT publication_generation FROM publication_event
                            WHERE publication_event_id=? AND topic_key=? AND source_epoch=? FOR SHARE
                            """, row -> row.getLong(1), event.identity().immutableEventRef(), topic, active.epoch());
                    if (!event.identity().generation().equals(authorityEvent) || previous == null
                            || !target.equals(oldIndex) || target.equals(active.index()) || previous >= active.generation()) {
                        throw new SQLException("Fixture origin or inactive index rejected");
                    }
                    return active.generation();
                }

                @Override
                public String apply(Connection connection, OutboxEvent.PersistedPayload event) throws SQLException {
                    write(connection, """
                            UPDATE search_index_generation SET status='stale'
                            WHERE index_generation_id=? AND topic_key=? AND status='ready'
                            """, oldIndex, topic);
                    if (failAfterEffect) throw new SQLException("Synthetic fault after index write");
                    return oldIndex;
                }
            }, 3);
        }

        void assertState(OutboxDelivery.Lease event, String receipt, String previous, String active) throws Exception {
            var observer = L028DictionaryTest.verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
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

        private record Authority(long generation, String build, String index, long epoch) {}
    }

    private static void write(Connection c, String statement, Object... args) throws SQLException {
        assertEquals(1, update(c, statement, args));
    }
}
