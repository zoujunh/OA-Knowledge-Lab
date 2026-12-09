package com.oaknowledgelab.backend.persistence;

import com.oaknowledgelab.backend.LabApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.oaknowledgelab.backend.persistence.ControlPlane.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "OA_A022_RUN_MYSQL", matches = "true")
class A022MysqlRuntimeTest {
    private static final Instant START = Instant.now().truncatedTo(ChronoUnit.MICROS);
    private static final String HASH = "a".repeat(64);
    private static final Duration LEASE = Duration.ofSeconds(30);

    @Test
    void applicationPoolAndAuthoritativeTransactionPaths() throws Exception {
        try (var app = startApplication()) {
            var pool = app.getBean(LabPooledConnections.class);
            var store = app.getBean(JdbcControlStore.class);
            verifyBorrowPaths(pool);
            verifyWrongFingerprints();
            verifyRuntimeGrants(pool);
            verifyReservedScopeAndOutbox(pool, store);
            verifyIndependentFailureControl(pool, store);
            verifyConcurrentControl(pool, store);
            verifyLockTimeout(pool, store);
            verifyRecoveryWaitsForRealRollback(pool, store);
            verifyLostAcknowledgements(pool, store);
            verifyDeadlock(pool);
            verifyCrashedWorker(pool);
            printSyntheticInventory(pool);
        }
    }

    static org.springframework.context.ConfigurableApplicationContext startApplication() {
        return new SpringApplicationBuilder(LabApplication.class).web(WebApplicationType.NONE)
                .run("--spring.profiles.active=lab", "--lab.runtime.identity=isolated-lab",
                        "--server.port=18028", "--lab.a022.jdbc.enabled=true",
                        "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }

    private static void verifyBorrowPaths(LabPooledConnections pool) throws Exception {
        long last = 0;
        for (var drift : Map.of(
                "time_zone", "SET SESSION time_zone='+01:00'",
                "sql_mode", "SET SESSION sql_mode='STRICT_TRANS_TABLES'",
                "connection_collation", "SET SESSION collation_connection='utf8mb4_0900_bin'",
                "results_charset", "SET SESSION character_set_results='latin1'").entrySet()) {
            long prior;
            try (var c = pool.open(); var s = c.createStatement()) {
                prior = number(c, "SELECT CONNECTION_ID()");
                if (last != 0) assertNotEquals(last, prior);
                s.execute(drift.getValue());
            }
            var rejection = assertThrows(SQLException.class, pool::open);
            assertEquals("Lab fingerprint mismatch: " + drift.getKey(), rejection.getMessage());
            last = prior;
            System.out.printf("gate=drift field=%s rejected_session=%d business_sql=0%n", drift.getKey(), prior);
        }
        try (var c = pool.open(); var s = c.createStatement()) {
            last = number(c, "SELECT CONNECTION_ID()");
            s.execute("SET SESSION sql_mode='" + A022JdbcConfiguration.MODES + ",ANSI_QUOTES'");
        }
        assertEquals("Lab fingerprint mismatch: sql_mode", assertThrows(SQLException.class, pool::open).getMessage());
        System.out.printf("gate=drift field=sql_mode reason=extra rejected_session=%d business_sql=0%n", last);
        try (var connection = pool.open()) {
            long id = number(connection, "SELECT CONNECTION_ID()");
            assertNotEquals(last, id);
            connection.abort(Runnable::run);
            assertThrows(SQLException.class, () -> number(connection, "SELECT 1"));
            last = id;
        }
        try (var replacement = pool.open()) {
            long id = number(replacement, "SELECT CONNECTION_ID()");
            assertNotEquals(last, id);
            System.out.printf("gate=disconnect evicted_session=%d replacement=%d result=PASS%n", last, id);
        }
    }

    private static void verifyWrongFingerprints() throws Exception {
        var path = Path.of(System.getenv("OA_A022_TRUSTSTORE"));
        var source = A022JdbcConfiguration.verifiedSource(path);
        for (String field : List.of("server_uuid", "schema_name", "effective_account")) {
            var mismatch = new HashMap<>(A022JdbcConfiguration.fingerprint());
            mismatch.put(field, "incorrect-for-test");
            var verifier = new LabVerifiedConnections(source, mismatch, A022JdbcConfiguration::verifyOriginAndTls);
            assertEquals("Lab fingerprint mismatch: " + field,
                    assertThrows(SQLException.class, verifier::open).getMessage());
            System.out.printf("gate=physical-identity field=%s rejected=true business_sql=0%n", field);
        }
        var untrusted = FilesSupport.emptyTrustStore();
        try {
            var rejected = A022JdbcConfiguration.verifiedSource(untrusted);
            assertThrows(SQLException.class, rejected::open);
            var driverProbe = new LabMysqlSource(new com.mysql.cj.jdbc.Driver(), 3307,
                    A022JdbcConfiguration.SCHEMA, A022JdbcConfiguration.USER,
                    () -> System.getenv("OA_A022_RUNTIME_SECRET"), untrusted.toUri(),
                    () -> System.getenv("OA_A022_TRUST_SECRET"), 5000, 60000);
            var rejectedHandshake = assertThrows(SQLException.class, driverProbe::open);
            assertTrue(rejectedHandshake.getSQLState().startsWith("08"));
            System.out.printf("gate=untrusted-store rejected_before_connection=true driver_handshake_sqlstate=%s business_sql=0%n",
                    rejectedHandshake.getSQLState());
        } finally {
            java.nio.file.Files.deleteIfExists(untrusted);
        }
    }

    private static void verifyRuntimeGrants(LabPooledConnections pool) throws SQLException {
        try (var c = pool.open(); var s = c.createStatement()) {
            try (var rows = s.executeQuery("SHOW GRANTS")) {
                var grants = new java.util.ArrayList<String>();
                while (rows.next()) grants.add(rows.getString(1));
                assertEquals(7, grants.size());
                assertTrue(grants.stream().allMatch(value -> value.startsWith("GRANT USAGE ON *.*")
                        || value.contains("ON `oa_knowledge_lab_a022`.")));
                assertFalse(grants.stream().anyMatch(value -> value.contains("WITH GRANT OPTION")));
                for (String grant : grants) System.out.println("runtime_grant=" + grant);
            }
            assertEquals(1142, assertThrows(SQLException.class,
                    () -> s.executeUpdate("CREATE TABLE a022_permission_probe (id INT PRIMARY KEY)")).getErrorCode());
            assertEquals(1142, assertThrows(SQLException.class,
                    () -> s.executeUpdate("DELETE FROM audit_event WHERE 1=0")).getErrorCode());
        }
    }

    private static void verifyReservedScopeAndOutbox(LabPooledConnections pool, JdbcControlStore store) throws Exception {
        var fixture = fixture(pool, "scope");
        var plane = plane(store, START);
        var claim = plane.reserve(fixture.request()).claim();
        assertNotNull(claim);
        assertEquals(Result.IN_PROGRESS, plane.reserve(fixture.request()).result());
        assertEquals(Result.CONFLICT, plane.reserve(new Request(fixture.request().scope(), "b".repeat(64))).result());
        var event = event(fixture.id(), "scope");
        plane.succeed(claim, fixture.id(), "OK", fixture.audit(), List.of(event), writeDocument(fixture.id()));
        var replay = plane.reserve(fixture.request());
        assertEquals(Result.REPLAY, replay.result());
        assertEquals(fixture.id(), replay.value());
        verifyCounts(pool, fixture, claim, 1, 1, 1, 1);

        var queued = store.claim(event.id(), START.plusSeconds(1), START.plusSeconds(2), 3);
        assertEquals(event.key(), queued.key());
        assertNull(store.claim(event.id(), START.plusSeconds(1), START.plusSeconds(2), 3));
        var retry = store.claim(event.id(), START.plusSeconds(2), START.plusSeconds(3), 3);
        assertEquals(queued.key(), retry.key());
        assertEquals(queued.immutableEventRef(), retry.immutableEventRef());
        assertEquals(queued.payloadHash(), retry.payloadHash());
        assertEquals(queued.fence() + 1, retry.fence());
        assertFalse(store.finish(queued, START.plusSeconds(2), OutboxDelivery.DeliveryState.DELIVERED, null, null));
        assertTrue(store.finish(retry, START.plusSeconds(2), OutboxDelivery.DeliveryState.PENDING,
                START.plusSeconds(3), "RETRY"));
        System.out.printf("scope=%s record=%s attempts=1 outcome=1 business=1 outbox=1 replay=PASS sender_fence=PASS%n",
                fixture.id(), claim.recordId());
    }

    private static void verifyIndependentFailureControl(LabPooledConnections pool, JdbcControlStore store) throws Exception {
        var f = fixture(pool, "failure");
        var normal = plane(store, START);
        var claim = normal.reserve(f.request()).claim();
        var first = event(f.id(), "duplicate");
        var conflict = event(f.id(), "duplicate");
        assertNotEquals(first.id(), conflict.id());
        assertEquals(first.key(), conflict.key());
        var error = assertThrows(SQLException.class, () -> normal.succeed(claim, f.id(), "OK", f.audit(),
                List.of(first, conflict), writeDocument(f.id())));
        assertEquals(1062, error.getErrorCode());
        verifyCounts(pool, f, claim, 1, 0, 0, 0);
        assertEquals(Result.RETRY_BLOCKED, normal.recordFailure(claim, store, State.RETRYABLE_FAILURE,
                "FIXTURE_RETRYABLE", f.audit()).result());
        assertEquals(Result.NO_OP, normal.recordFailure(claim, store, State.RETRYABLE_FAILURE,
                "FIXTURE_RETRYABLE", f.audit()).result());
        var retry = normal.reserve(f.request());
        assertEquals(Result.EXECUTE, retry.result());
        assertNotEquals(claim.attemptId(), retry.claim().attemptId());
        normal.succeed(retry.claim(), f.id(), "OK", f.audit(), List.of(first), writeDocument(f.id()));
        verifyCounts(pool, f, claim, 2, 2, 1, 1);
        System.out.printf("key_conflict=1062 record=%s initial_rollback=PASS failure_control=PASS retry=PASS%n",
                claim.recordId());
    }

    private static void verifyConcurrentControl(LabPooledConnections pool, JdbcControlStore store) throws Exception {
        var f = fixture(pool, "concurrent");
        var other = fixture(pool, "parallel-record");
        var original = plane(store, START);
        var claim = original.reserve(f.request()).claim();
        var concurrent = pair(() -> original.reserve(f.request()), () -> original.reserve(other.request()));
        assertEquals(Result.IN_PROGRESS, concurrent.get(0).result());
        assertEquals(Result.EXECUTE, concurrent.get(1).result());
        assertNotEquals(claim.recordId(), concurrent.get(1).claim().recordId());
        verifyCounts(pool, f, claim, 1, 0, 0, 0);
        var recovery = plane(store, START.plus(LEASE));
        var candidates = pair(() -> recovery.recover(f.request(), store, f.audit()),
                () -> recovery.recover(f.request(), store, f.audit()));
        var winner = candidates.stream().filter(reply -> reply.result() == Result.EXECUTE).findFirst().orElseThrow();
        assertEquals(1, candidates.stream().filter(reply -> reply.result() == Result.EXECUTE).count());
        verifyCounts(pool, f, claim, 2, 1, 0, 0);
        var event = event(f.id(), "concurrent");
        recovery.succeed(winner.claim(), f.id(), "OK", f.audit(), List.of(event), writeDocument(f.id()));
        var readbacks = pair(() -> recovery.reserve(f.request()), () -> recovery.reserve(f.request()));
        for (var reply : readbacks) {
            assertEquals(Result.REPLAY, reply.result());
            assertEquals(f.id(), reply.value());
        }
        Instant delivery = START.plus(LEASE).plusSeconds(1);
        var senders = pair(() -> store.claim(event.id(), delivery, delivery.plusSeconds(5), 3),
                () -> store.claim(event.id(), delivery, delivery.plusSeconds(5), 3));
        assertEquals(1, senders.stream().filter(java.util.Objects::nonNull).count());
        verifyCounts(pool, f, claim, 2, 2, 1, 1);
        original.recordFailure(concurrent.get(1).claim(), store, State.TERMINAL_FAILURE, "FIXTURE_CLOSED", other.audit());
        System.out.println("concurrent=PASS independent_record=1 recovery_winners=1 replay_clients=2 outbox_winners=1");
    }

    private static <T> List<T> pair(java.util.concurrent.Callable<T> left,
                                    java.util.concurrent.Callable<T> right) throws Exception {
        var barrier = new java.util.concurrent.CyclicBarrier(2);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var a = executor.submit(() -> { barrier.await(10, TimeUnit.SECONDS); return left.call(); });
            var b = executor.submit(() -> { barrier.await(10, TimeUnit.SECONDS); return right.call(); });
            return java.util.Arrays.asList(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private static void verifyLockTimeout(LabPooledConnections pool, JdbcControlStore store) throws SQLException {
        var f = fixture(pool, "timeout");
        var plane = plane(store, START);
        var claim = plane.reserve(f.request()).claim();
        try (var holder = pool.open(); var waiter = pool.open(); var settings = waiter.createStatement()) {
            long ownerId = number(holder, "SELECT CONNECTION_ID()");
            long waiterId = number(waiter, "SELECT CONNECTION_ID()");
            long timeout = number(waiter, "SELECT @@SESSION.innodb_lock_wait_timeout");
            assertNotEquals(ownerId, waiterId);
            holder.setAutoCommit(false);
            waiter.setAutoCommit(false);
            try {
                String lock = "SELECT COUNT(*) FROM idempotency_record WHERE idempotency_record_id=? FOR UPDATE";
                assertEquals(1, count(holder, lock, claim.recordId()));
                settings.execute("SET SESSION innodb_lock_wait_timeout=1");
                var error = assertThrows(SQLException.class, () -> count(waiter, lock, claim.recordId()));
                assertEquals(1205, error.getErrorCode());
                assertEquals("40001", error.getSQLState());
                System.out.printf("lock_wait_timeout errno=%d sqlstate=%s holder=%d waiter=%d%n",
                        error.getErrorCode(), error.getSQLState(), ownerId, waiterId);
            } finally {
                holder.rollback();
                waiter.rollback();
                settings.execute("SET SESSION innodb_lock_wait_timeout=" + timeout);
            }
        }
        assertEquals(PriorTransaction.ENDED_WITHOUT_COMMIT, store.observe(claim));
        assertEquals(Result.TERMINAL, plane.recordFailure(claim, store, State.TERMINAL_FAILURE,
                "FIXTURE_CLOSED", f.audit()).result());
    }

    private static void verifyRecoveryWaitsForRealRollback(LabPooledConnections pool, JdbcControlStore store) throws Exception {
        var fixture = fixture(pool, "rollback");
        var owner = plane(store, START);
        var recovery = plane(store, START.plus(LEASE));
        var claim = owner.reserve(fixture.request()).claim();
        var written = new CountDownLatch(1);
        var inject = new CountDownLatch(1);
        var event = event(fixture.id(), "rollback");
        var executor = Executors.newFixedThreadPool(2);
        try {
            var failure = executor.submit(() -> assertThrows(SQLException.class, () -> store.transaction(tx -> {
                var row = tx.lockRecord(fixture.request().scope());
                var attempt = tx.lockAttempt(row.id(), claim.attemptId());
                assertEquals(State.PROCESSING, attempt.state());
                var outcome = new Outcome(id(), claim, State.SUCCEEDED, "OK", START, fixture.audit());
                tx.insertOutcome(outcome);
                writeDocument(fixture.id()).write(tx, outcome.id());
                tx.enqueue(event, START);
                System.out.printf("race=rollback phase=old_writes_uncommitted session=%d%n",
                        number(tx.businessConnection(), "SELECT CONNECTION_ID()"));
                written.countDown();
                await(inject);
                throw new SQLException("fixture after verified outbox write", "45000");
            })));
            await(written);
            var takeOver = executor.submit(() -> recovery.recover(fixture.request(), store, fixture.audit()));
            try (var probe = pool.open()) {
                var deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
                while (number(probe, """
                        SELECT COUNT(*) FROM information_schema.PROCESSLIST
                        WHERE ID <> CONNECTION_ID() AND INFO LIKE '%FROM idempotency_record%FOR UPDATE%'
                        """) == 0 && System.nanoTime() < deadline) {
                    assertFalse(takeOver.isDone(), "recovery unexpectedly completed before rollback");
                    Thread.sleep(20);
                }
                assertEquals(1, number(probe, """
                        SELECT COUNT(*) FROM information_schema.PROCESSLIST
                        WHERE ID <> CONNECTION_ID() AND INFO LIKE '%FROM idempotency_record%FOR UPDATE%'
                        """));
                verifyCounts(pool, fixture, claim, 1, 0, 0, 0);
                System.out.println("race=rollback phase=observed_recovery_select_waiting business=0 outbox=0 outcome=0");
            }
            inject.countDown();
            assertEquals("45000", failure.get(15, TimeUnit.SECONDS).getSQLState());
            var next = takeOver.get(15, TimeUnit.SECONDS);
            assertEquals(Result.EXECUTE, next.result());
            assertNotEquals(claim.attemptId(), next.claim().attemptId());
            verifyCounts(pool, fixture, claim, 2, 1, 0, 0);
            try (var probe = pool.open()) {
                assertEquals(1, count(probe, """
                        SELECT COUNT(*) FROM idempotency_attempt
                        WHERE idempotency_record_id=? AND current_processing_record_id IS NOT NULL
                        """, claim.recordId()));
                assertEquals(1, count(probe, """
                        SELECT COUNT(*) FROM idempotency_attempt WHERE attempt_id=? AND attempt_status='abandoned'
                        """, claim.attemptId()));
            }
            assertThrows(IllegalStateException.class,
                    () -> owner.succeed(claim, fixture.id(), "OK", fixture.audit(), List.of(event), writeDocument(fixture.id())));
            assertEquals(Result.IN_PROGRESS, recovery.recover(fixture.request(), store, fixture.audit()).result());
            recovery.succeed(next.claim(), fixture.id(), "OK", fixture.audit(), List.of(event), writeDocument(fixture.id()));
            verifyCounts(pool, fixture, claim, 2, 2, 1, 1);
            assertEquals(Result.REPLAY, recovery.recover(fixture.request(), store, fixture.audit()).result());
            System.out.printf("race=rollback record=%s old=%s successor=%s old_rollback=true stale_owner_rejected=true "
                    + "outcomes=2 business=1 outbox=1 replay=true%n", claim.recordId(), claim.attemptId(), next.claim().attemptId());
        } finally {
            inject.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(15, TimeUnit.SECONDS));
        }
    }

    private static void verifyLostAcknowledgements(LabPooledConnections pool, JdbcControlStore store) throws Exception {
        for (boolean failCommitAck : List.of(true, false)) {
            var f = fixture(pool, failCommitAck ? "commit" : "close");
            var normal = plane(store, START);
            var claim = normal.reserve(f.request()).claim();
            var event = event(f.id(), "ack");
            var executions = new AtomicInteger();
            long[] session = {0};
            var injected = new JdbcControlStore(() -> {
                var actual = pool.open();
                session[0] = number(actual, "SELECT CONNECTION_ID()");
                return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                        new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                            try {
                                Object value = method.invoke(actual, args);
                                if (failCommitAck && "commit".equals(method.getName())) {
                                    actual.abort(Runnable::run);
                                    throw new SQLException("fixture lost acknowledgement after real commit", "08S01");
                                }
                                if (!failCommitAck && "close".equals(method.getName())) {
                                    throw new SQLException("fixture close failure after real commit", "08S01");
                                }
                                return value;
                            } catch (InvocationTargetException ex) {
                                throw ex.getCause();
                            }
                        });
            });
            var application = plane(injected, START);
            var business = new BusinessWrite() {
                @Override public void lockAndRevalidate(Transaction tx) {}
                @Override public void write(Transaction tx, String outcomeId) throws SQLException {
                    executions.incrementAndGet();
                    writeDocument(f.id()).write(tx, outcomeId);
                }
            };
            var failure = assertThrows(SQLException.class,
                    () -> application.succeed(claim, f.id(), "OK", f.audit(), List.of(event), business));
            if (failCommitAck) {
                assertInstanceOf(JdbcControlStore.TransactionOutcomeUnknown.class, failure);
            } else {
                assertTrue(assertInstanceOf(JdbcControlStore.TransactionCommittedCloseFailure.class, failure).committed());
            }
            try (var readbackPool = new A022JdbcConfiguration().a022Connections();
                 var readback = readbackPool.open()) {
                long readbackId = number(readback, "SELECT CONNECTION_ID()");
                assertNotEquals(session[0], readbackId);
                var rebuilt = plane(new JdbcControlStore(readbackPool), START.plus(LEASE));
                assertEquals(f.id(), rebuilt.reserve(f.request()).value());
                verifyCounts(readbackPool, f, claim, 1, 1, 1, 1);
                assertEquals(1, executions.get());
                System.out.printf("fault=jdbc_proxy kind=%s real_commit=true original_session=%d readback_session=%d "
                        + "outcomes=1 business=1 outbox=1 executions=1%n", failCommitAck ? "commit_ack" : "close",
                        session[0], readbackId);
            }
        }
    }

    private static void verifyDeadlock(LabPooledConnections pool) throws Exception {
        String a = id();
        String b = id();
        try (var connection = pool.open()) {
            insertDocument(connection, a);
            insertDocument(connection, b);
        }
        var locked = new CountDownLatch(2);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var left = executor.submit(() -> deadlockSide(pool, a, b, locked, "left"));
            var right = executor.submit(() -> deadlockSide(pool, b, a, locked, "right"));
            int first = left.get(20, TimeUnit.SECONDS);
            int second = right.get(20, TimeUnit.SECONDS);
            assertTrue((first == 1213 && second == 0) || (first == 0 && second == 1213));
            try (var c = pool.open()) {
                assertEquals(1, count(c, "SELECT COUNT(*) FROM logical_document WHERE logical_document_id=? AND source_mapping_version=2", a));
                assertEquals(1, count(c, "SELECT COUNT(*) FROM logical_document WHERE logical_document_id=? AND source_mapping_version=2", b));
                c.setAutoCommit(false);
                for (String key : List.of(a, b).stream().sorted().toList()) updateDocument(c, key);
                c.commit();
                c.setAutoCommit(true);
                assertEquals(1, count(c, "SELECT COUNT(*) FROM logical_document WHERE logical_document_id=? AND source_mapping_version=3", a));
                assertEquals(1, count(c, "SELECT COUNT(*) FROM logical_document WHERE logical_document_id=? AND source_mapping_version=3", b));
            }
            System.out.println("deadlock=observed errno=1213 sqlstate=40001 surviving_updates=2 victim_updates=0 ordered_retry=PASS");
        } finally {
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(15, TimeUnit.SECONDS));
        }
    }

    private static int deadlockSide(LabPooledConnections pool, String first, String second,
                                    CountDownLatch locked, String side) throws SQLException {
        try (var c = pool.open()) {
            long session = number(c, "SELECT CONNECTION_ID()");
            c.setAutoCommit(false);
            try {
                updateDocument(c, first);
                locked.countDown();
                await(locked);
                updateDocument(c, second);
                c.commit();
                return 0;
            } catch (SQLException failure) {
                c.rollback();
                assertEquals(1213, failure.getErrorCode());
                assertEquals("40001", failure.getSQLState());
                System.out.printf("deadlock_victim=%s session=%d sqlstate=%s errno=%d%n",
                        side, session, failure.getSQLState(), failure.getErrorCode());
                return failure.getErrorCode();
            }
        }
    }

    private static void verifyCrashedWorker(LabPooledConnections pool) throws Exception {
        var fixture = fixture(pool, "process");
        Process old = startWorker("old", fixture.id(), START.toString());
        var reader = Executors.newSingleThreadExecutor();
        try (var output = new BufferedReader(new InputStreamReader(old.getInputStream(), StandardCharsets.UTF_8))) {
            String ready = reader.submit(() -> readMarker(output, "A022_CRASH_READY ")).get(20, TimeUnit.SECONDS);
            String[] coordinates = ready.split(" ");
            assertEquals(4, coordinates.length);
            assertTrue(old.isAlive());
            long pid = old.pid();
            old.destroyForcibly();
            assertTrue(old.waitFor(10, TimeUnit.SECONDS));
            assertNotEquals(0, old.exitValue());
            System.out.printf("process=forced_exit pid=%d session=%s exit=%d record=%s attempt=%s%n",
                    pid, coordinates[3], old.exitValue(), coordinates[1], coordinates[2]);
            Process recovery = startWorker("recover", fixture.id(), START.toString(), coordinates[1], coordinates[2]);
            try (var recoveryOutput = new BufferedReader(new InputStreamReader(
                    recovery.getInputStream(), StandardCharsets.UTF_8))) {
                assertNotEquals(pid, recovery.pid());
                var result = reader.submit(() -> readMarker(recoveryOutput, "A022_RECOVERY_DONE "));
                assertTrue(recovery.waitFor(25, TimeUnit.SECONDS));
                assertEquals(0, recovery.exitValue());
                System.out.printf("process=recovery pid=%d %s%n", recovery.pid(), result.get(5, TimeUnit.SECONDS));
            } finally {
                if (recovery.isAlive()) recovery.destroyForcibly();
            }
        } finally {
            if (old.isAlive()) old.destroyForcibly();
            reader.shutdownNow();
        }
    }

    private static Process startWorker(String... workerArgs) throws Exception {
        var command = new java.util.ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java.exe").toString(),
                "-cp", System.getProperty("surefire.test.class.path", System.getProperty("java.class.path")),
                A022MysqlRuntimeTest.class.getName()));
        command.addAll(List.of(workerArgs));
        return new ProcessBuilder(command).redirectErrorStream(true).start();
    }

    private static String readMarker(BufferedReader reader, String marker) throws Exception {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.startsWith(marker)) return line;
            System.out.println("worker> " + line);
        }
        throw new IllegalStateException("Independent worker did not reach " + marker);
    }

    public static void main(String[] args) throws Exception {
        if (!"true".equals(System.getenv("OA_A022_RUN_MYSQL")) || args.length < 3
                || !args[1].matches("a022-[0-9a-f-]{36}")) throw new IllegalArgumentException("Synthetic worker only");
        try (var app = startApplication()) {
            var store = app.getBean(JdbcControlStore.class);
            var pool = app.getBean(LabPooledConnections.class);
            var f = fixtureFor(args[1], "process");
            Instant start = Instant.parse(args[2]);
            var event = event(f.id(), "process");
            switch (args[0]) {
                case "old" -> {
                    var claim = plane(store, start).reserve(f.request()).claim();
                    store.transaction(tx -> {
                        var record = tx.lockRecord(f.request().scope());
                        assertNotNull(tx.lockAttempt(record.id(), claim.attemptId()));
                        var outcome = new Outcome(id(), claim, State.SUCCEEDED, "OK", start, f.audit());
                        tx.insertOutcome(outcome);
                        writeDocument(f.id()).write(tx, outcome.id());
                        tx.enqueue(event, start);
                        System.out.printf("A022_CRASH_READY %s %s %d%n", claim.recordId(), claim.attemptId(),
                                number(tx.businessConnection(), "SELECT CONNECTION_ID()"));
                        System.out.flush();
                        try {
                            System.in.read();
                        } catch (java.io.IOException failure) {
                            throw new SQLException("Child handoff failed", failure);
                        }
                        throw new SQLException("Parent did not terminate the fixture worker");
                    });
                }
                case "recover" -> {
                    var previous = new Claim(f.request(), args[3], args[4]);
                    var plane = plane(store, start.plus(LEASE));
                    assertEquals(PriorTransaction.ENDED_WITHOUT_COMMIT, store.observe(previous));
                    verifyCounts(pool, f, previous, 1, 0, 0, 0);
                    var replacement = plane.recover(f.request(), store, f.audit());
                    assertEquals(Result.EXECUTE, replacement.result());
                    assertNotEquals(previous.attemptId(), replacement.claim().attemptId());
                    plane.succeed(replacement.claim(), f.id(), "OK", f.audit(), List.of(event), writeDocument(f.id()));
                    assertEquals(Result.REPLAY, plane.reserve(f.request()).result());
                    verifyCounts(pool, f, previous, 2, 2, 1, 1);
                    System.out.printf("A022_RECOVERY_DONE rollback_readback=true old=%s new=%s "
                            + "attempts=2 outcomes=2 business=1 outbox=1 replay=true%n",
                            previous.attemptId(), replacement.claim().attemptId());
                }
                default -> throw new IllegalArgumentException("Unknown synthetic worker mode");
            }
        }
    }

    private static ControlPlane plane(JdbcControlStore store, Instant clock) {
        return new ControlPlane(store, new Approval() {
            @Override public Policy policyFor(Request request) { return new Policy(LEASE, 2, true, true); }
            @Override public String abandonedOutcomeCode(Request request) { return "FIXTURE_ABANDONED"; }
            @Override public void authorizeReplay(Transaction tx, Request request, State state, String ref) throws SQLException {
                if (count(tx.businessConnection(), "SELECT COUNT(*) FROM experiment_principal WHERE principal_id=? AND enabled=1",
                        request.scope().principal()) != 1) throw new SQLException("Synthetic caller not visible");
            }
        }, Clock.fixed(clock, ZoneOffset.UTC), A022MysqlRuntimeTest::id);
    }

    private static String id() { return "a022-" + UUID.randomUUID(); }

    private record Fixture(String id, Request request, AuditContext audit) {}

    private static Fixture fixture(LabPooledConnections pool, String key) throws SQLException {
        String id = id();
        try (var c = pool.open(); var ps = c.prepareStatement("""
                INSERT INTO experiment_principal (principal_id,principal_key,enabled,created_at,updated_at)
                VALUES (?,?,1,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                """)) {
            ps.setString(1, id);
            ps.setString(2, id);
            assertEquals(1, ps.executeUpdate());
        }
        return fixtureFor(id, key);
    }

    private static Fixture fixtureFor(String id, String key) {
        return new Fixture(id, new Request(new Scope(id, "a022_fixture", key), HASH),
                new AuditContext(id, "a022_fixture", "logical_document", id, id, id, null, null));
    }

    private static OutboxEvent event(String ref, String suffix) {
        return OutboxEvent.prepare(id(), new OutboxEvent.Identity("a022_fixture", ref, 1L, ref + "-" + suffix),
                Map.of(), new OutboxEvent.Admission() {
                    @Override public String stableKey(OutboxEvent.Identity identity) { return identity.immutableEventRef(); }
                    @Override public byte[] validateAndEncode(OutboxEvent.Identity identity, Map<String, ?> metadata) {
                        assertTrue(metadata.isEmpty());
                        return "{}".getBytes(StandardCharsets.UTF_8);
                    }
                });
    }

    private static BusinessWrite writeDocument(String id) {
        return new BusinessWrite() {
            @Override public void lockAndRevalidate(Transaction tx) throws SQLException {
                assertEquals(0, count(tx.businessConnection(),
                        "SELECT COUNT(*) FROM logical_document WHERE logical_document_id=? FOR UPDATE", id));
            }
            @Override public void write(Transaction tx, String outcomeId) throws SQLException {
                insertDocument(tx.businessConnection(), id);
            }
        };
    }

    private static void insertDocument(Connection c, String id) throws SQLException {
        try (var ps = c.prepareStatement("""
                INSERT INTO logical_document (logical_document_id,namespace,stable_doc_key,category,owner_domain,
                    source_mapping_hash,guard_identity,created_at)
                VALUES (?,'a022_fixture',?,'fixture','a022_fixture',?,?,UTC_TIMESTAMP(6))
                """)) {
            ps.setString(1, id);
            ps.setString(2, id);
            ps.setString(3, HASH);
            ps.setString(4, id);
            assertEquals(1, ps.executeUpdate());
        }
    }

    private static void updateDocument(Connection c, String id) throws SQLException {
        try (var ps = c.prepareStatement("""
                UPDATE logical_document SET source_mapping_version=source_mapping_version+1 WHERE logical_document_id=?
                """)) {
            ps.setString(1, id);
            assertEquals(1, ps.executeUpdate());
        }
    }

    private static void verifyCounts(LabPooledConnections pool, Fixture fixture, Claim claim,
                                     int attempts, int outcomes, int business, int outbox) throws SQLException {
        try (var c = pool.open()) {
            assertEquals(attempts, count(c, "SELECT COUNT(*) FROM idempotency_attempt WHERE idempotency_record_id=?", claim.recordId()));
            assertEquals(outcomes, count(c, "SELECT COUNT(*) FROM audit_event WHERE idempotency_record_id=?", claim.recordId()));
            assertEquals(business, count(c, "SELECT COUNT(*) FROM logical_document WHERE logical_document_id=?", fixture.id()));
            assertEquals(outbox, count(c, "SELECT COUNT(*) FROM transactional_outbox WHERE aggregate_ref=?", fixture.id()));
        }
    }

    private static long number(Connection c, String query) throws SQLException {
        try (var ps = c.prepareStatement(query); var r = ps.executeQuery()) {
            assertTrue(r.next());
            return r.getLong(1);
        }
    }

    private static void printSyntheticInventory(LabPooledConnections pool) throws SQLException {
        try (var c = pool.open()) {
            for (String table : List.of("logical_document", "experiment_principal", "idempotency_record",
                    "idempotency_attempt", "audit_event", "transactional_outbox")) {
                System.out.printf("final_synthetic_inventory table=%s rows=%d%n", table,
                        number(c, "SELECT COUNT(*) FROM " + table));
            }
        }
    }

    private static long count(Connection c, String query, String argument) throws SQLException {
        try (var ps = c.prepareStatement(query)) {
            ps.setString(1, argument);
            try (var r = ps.executeQuery()) {
                assertTrue(r.next());
                return r.getLong(1);
            }
        }
    }

    private static void await(CountDownLatch latch) throws SQLException {
        try {
            if (!latch.await(15, TimeUnit.SECONDS)) throw new SQLException("Synthetic barrier timed out");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SQLException("Synthetic barrier interrupted", ex);
        }
    }

    static final class FilesSupport {
        private FilesSupport() {}
        static Path emptyTrustStore() throws Exception {
            var path = java.nio.file.Files.createTempFile("a022-test-untrusted", ".p12");
            var store = java.security.KeyStore.getInstance("PKCS12");
            store.load(null, null);
            try (var output = java.nio.file.Files.newOutputStream(path)) {
                store.store(output, System.getenv("OA_A022_TRUST_SECRET").toCharArray());
            }
            return path;
        }
    }
}
