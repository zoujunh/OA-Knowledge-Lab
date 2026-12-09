package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static com.oaknowledgelab.backend.persistence.ControlPlane.*;
import static org.junit.jupiter.api.Assertions.*;

class ControlPlaneTest {
    private static final Scope SCOPE = new Scope("principal-1", "sample", "key");
    private static final Request REQUEST = new Request(SCOPE, "a".repeat(64));
    private static final AuditContext AUDIT = new AuditContext("principal-1", "sample",
            "target", "target-1", "request-1", "trace-1", null, null);
    private final TestClock clock = new TestClock();
    private final MemoryStore database = new MemoryStore();
    private final AtomicInteger sequence = new AtomicInteger();
    private boolean replaySafe = true;
    private boolean visible = true;
    private boolean retryAllowed = true;
    private long maxAttempts = 2;
    private ControlPlane control;

    @BeforeEach
    void prepare() {
        control = service();
    }

    private ControlPlane service() {
        return service(database);
    }

    private ControlPlane service(Store store) {
        return new ControlPlane(store, new Approval() {
            @Override public Policy policyFor(Request request) {
                return new Policy(Duration.ofSeconds(5), maxAttempts, retryAllowed, replaySafe);
            }
            @Override public String abandonedOutcomeCode(Request request) {
                return "FIXTURE_ABANDONED";
            }
            @Override public void authorizeReplay(Transaction tx, Request request, State state, String ref)
                    throws SQLException {
                if (!visible) throw new SQLException("visibility denied");
            }
        }, clock, () -> "id-" + sequence.incrementAndGet());
    }

    @Test
    void repeatRequestsDoNotClaimAnotherProcessingAttempt() throws Exception {
        Claim claim = control.reserve(REQUEST).claim();
        assertEquals(Result.IN_PROGRESS, control.reserve(REQUEST).result());
        Reply conflict = control.reserve(new Request(SCOPE, "b".repeat(64)));
        assertEquals(Result.CONFLICT, conflict.result());
        assertEquals("IDEMPOTENCY_CONFLICT", conflict.value());
        assertEquals(claim.attemptId(), database.record.attemptId());
        assertEquals(1, database.attempts.size());
    }

    @Test
    void confirmedDuplicateInsertReadsAuthoritativeScopeInAFreshTransaction() throws Exception {
        Claim winner = control.reserve(REQUEST).claim();
        var requests = new AtomicInteger();
        Store conflicting = new Store() {
            @Override public <T> T transaction(Work<T> work) throws SQLException {
                if (requests.incrementAndGet() == 1) {
                    throw new DuplicateReservation(new SQLException("fixture unique conflict", "23000", 1062));
                }
                return database.transaction(work);
            }
        };
        Reply reply = service(conflicting).reserve(REQUEST);
        assertEquals(Result.IN_PROGRESS, reply.result());
        assertEquals("IDEMPOTENCY_IN_PROGRESS", reply.value());
        assertEquals(2, requests.get());
        assertEquals(winner.attemptId(), database.record.attemptId());
        assertEquals(1, database.attempts.size());
    }

    @Test
    void successReplayIncludesCurrentVisibilityAndNoDuplicateEffects() throws Exception {
        Claim claim = control.reserve(REQUEST).claim();
        control.succeed(claim, "result", "OK", AUDIT, List.of(),
                business(tx -> database.businessEffects++));
        assertEquals(1, database.businessEffects);
        assertEquals(1, database.outcomes.size());
        assertEquals("result", service().reserve(REQUEST).value());
        assertEquals(Result.REPLAY, service().recover(REQUEST, x -> PriorTransaction.UNCONFIRMED, AUDIT).result());
        visible = false;
        assertThrows(SQLException.class, () -> service().reserve(REQUEST));
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void businessRollbackPrecedesSeparateFailureOutcome() throws Exception {
        Claim claim = control.reserve(REQUEST).claim();
        assertThrows(SQLException.class, () -> control.succeed(claim, "result", "OK", AUDIT, List.of(),
                business(tx -> { database.businessEffects++; throw new SQLException("fixture failure"); })));
        assertEquals(0, database.businessEffects);
        assertTrue(database.outcomes.isEmpty());
        assertEquals(Result.NO_OP, control.recordFailure(claim, x -> PriorTransaction.UNCONFIRMED,
                State.RETRYABLE_FAILURE, "FIXTURE_FAILURE", AUDIT).result());
        control.recordFailure(claim, x -> PriorTransaction.ENDED_WITHOUT_COMMIT,
                State.RETRYABLE_FAILURE, "FIXTURE_FAILURE", AUDIT);
        assertEquals(1, database.outcomes.size());
        Claim second = control.reserve(REQUEST).claim();
        assertNotEquals(claim.attemptId(), second.attemptId());
        assertEquals(Result.NO_OP, control.recordFailure(claim, x -> PriorTransaction.ENDED_WITHOUT_COMMIT,
                State.TERMINAL_FAILURE, "FIXTURE_LATE", AUDIT).result());
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void expiryIsInsufficientUntilTheOldTransactionEnds() throws Exception {
        Claim old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        assertEquals(Result.IN_PROGRESS, service().recover(REQUEST, x -> PriorTransaction.UNCONFIRMED, AUDIT).result());
        assertEquals(1, database.attempts.size());
        Claim second = service().recover(REQUEST, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, AUDIT).claim();
        assertEquals(State.ABANDONED, database.attempts.get(old.attemptId()).state());
        assertEquals(State.PROCESSING, database.attempts.get(second.attemptId()).state());
        assertEquals(2, database.record.count());
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void overflowingLeaseIsRejectedBeforeAnyRecordOrAttemptIsPersisted() {
        ControlPlane invalidLease = new ControlPlane(database, new Approval() {
            @Override public Policy policyFor(Request request) {
                return new Policy(Duration.ofSeconds(Long.MAX_VALUE), 2, true, true);
            }
            @Override public String abandonedOutcomeCode(Request request) { return "FIXTURE_ABANDONED"; }
            @Override public void authorizeReplay(Transaction tx, Request request, State state, String ref) {}
        }, clock, () -> "overflow-id");

        assertThrows(IllegalArgumentException.class, () -> invalidLease.reserve(REQUEST));
        assertNull(database.record);
        assertTrue(database.attempts.isEmpty());
        assertTrue(database.outcomes.isEmpty());
    }

    @Test
    void recoveryEvidenceRunsOutsideTheRecordLockTransactionAndOwnershipIsRevalidated() throws Exception {
        AtomicBoolean insideTransaction = new AtomicBoolean();
        Store tracking = new Store() {
            @Override public <T> T transaction(Work<T> work) throws SQLException {
                return database.transaction(tx -> {
                    assertFalse(insideTransaction.get());
                    insideTransaction.set(true);
                    try {
                        return work.run(tx);
                    } finally {
                        insideTransaction.set(false);
                    }
                });
            }
        };
        ControlPlane tracked = service(tracking);
        Claim old = tracked.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);

        Reply recovered = tracked.recover(REQUEST, prior -> {
            assertFalse(insideTransaction.get(), "Recovery evidence must not run while Record is locked");
            assertEquals(old, prior);
            return PriorTransaction.ENDED_WITHOUT_COMMIT;
        }, AUDIT);

        assertEquals(Result.EXECUTE, recovered.result());
        assertNotNull(recovered.claim());
        assertNotEquals(old.attemptId(), recovered.claim().attemptId());
        assertEquals(2, database.record.count());
    }

    @Test
    void failureEvidenceRunsBeforeOpeningTheFailureControlTransaction() throws Exception {
        AtomicBoolean insideTransaction = new AtomicBoolean();
        Store tracking = new Store() {
            @Override public <T> T transaction(Work<T> work) throws SQLException {
                return database.transaction(tx -> {
                    assertFalse(insideTransaction.get());
                    insideTransaction.set(true);
                    try {
                        return work.run(tx);
                    } finally {
                        insideTransaction.set(false);
                    }
                });
            }
        };
        ControlPlane tracked = service(tracking);
        Claim claim = tracked.reserve(REQUEST).claim();

        Reply result = tracked.recordFailure(claim, prior -> {
            assertFalse(insideTransaction.get(), "Failure evidence must be read outside the control transaction");
            assertEquals(claim, prior);
            return PriorTransaction.ENDED_WITHOUT_COMMIT;
        }, State.RETRYABLE_FAILURE, "FIXTURE_FAILURE", AUDIT);

        assertEquals(Result.RETRY_BLOCKED, result.result());
        assertEquals(State.RETRYABLE_FAILURE, database.record.state());
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void replayOrBudgetDenialKeepsOldPointerInTerminalState() throws Exception {
        replaySafe = false;
        Claim old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        assertEquals("RECOVERY_NOT_REPLAY_SAFE",
                control.recover(REQUEST, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, AUDIT).value());
        assertEquals(State.TERMINAL_FAILURE, database.attempts.get(old.attemptId()).state());
        assertEquals(old.attemptId(), database.record.attemptId());
        assertEquals(1, database.attempts.size());
        assertEquals(Result.TERMINAL, control.reserve(REQUEST).result());

        database.record = null;
        database.attempts.clear();
        database.outcomes.clear();
        maxAttempts = 1;
        replaySafe = true;
        old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        assertEquals("RETRY_BUDGET_EXHAUSTED",
                control.recover(REQUEST, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, AUDIT).value());
        assertEquals(old.attemptId(), database.record.attemptId());
        assertEquals(1, database.attempts.size());
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void retryableOutcomeDoesNotGetRewrittenWhenRetryIsDisabled() throws Exception {
        Claim claim = control.reserve(REQUEST).claim();
        control.recordFailure(claim, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, State.RETRYABLE_FAILURE, "FAIL", AUDIT);
        retryAllowed = false;
        maxAttempts = 1;
        assertEquals(Result.RETRY_BLOCKED, control.reserve(REQUEST).result());
        assertEquals(State.RETRYABLE_FAILURE, database.record.state());
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void replaySafePolicyCannotDisableRetryWhileLeavingUnusedAttempts() throws Exception {
        retryAllowed = false;
        replaySafe = true;
        maxAttempts = 3;

        assertThrows(IllegalArgumentException.class, () -> control.reserve(REQUEST));
        assertNull(database.record);
        assertTrue(database.attempts.isEmpty());
        assertTrue(database.outcomes.isEmpty());
        assertEquals(0, database.businessEffects);
    }

    @Test
    void recoverTerminatesWithBudgetExhaustedWhenRetryAllowedFalseAndBudgetExhausted() throws Exception {
        retryAllowed = false;
        replaySafe = true;
        maxAttempts = 1;
        Claim old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        Reply ended = service().recover(REQUEST, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, AUDIT);
        assertEquals(Result.TERMINAL, ended.result());
        assertNull(ended.claim());
        assertEquals("RETRY_BUDGET_EXHAUSTED", ended.value());
        assertEquals(State.TERMINAL_FAILURE, database.attempts.get(old.attemptId()).state());
        assertEquals(State.TERMINAL_FAILURE, database.record.state());
        assertEquals(old.attemptId(), database.record.attemptId());
        assertEquals(1, database.attempts.size());
        assertEquals(1, database.outcomes.size());
        assertEquals(1, database.record.count());
        assertEquals(0, database.businessEffects);
    }

    @Test
    void recoverUsesNotReplaySafeEvenWhenRetryAllowedFalse() throws Exception {
        retryAllowed = false;
        replaySafe = false;
        maxAttempts = 3;
        Claim old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        Reply ended = service().recover(REQUEST, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, AUDIT);
        assertEquals(Result.TERMINAL, ended.result());
        assertNull(ended.claim());
        assertEquals("RECOVERY_NOT_REPLAY_SAFE", ended.value());
        assertEquals(State.TERMINAL_FAILURE, database.attempts.get(old.attemptId()).state());
        assertEquals(State.TERMINAL_FAILURE, database.record.state());
        assertEquals(old.attemptId(), database.record.attemptId());
        assertEquals(1, database.attempts.size());
        assertEquals(1, database.outcomes.size());
        assertEquals(1, database.record.count());
        assertEquals(0, database.businessEffects);
    }

    @Test
    void recoverSucceedsWhenRetryAllowedTrueAndConditionsMet() throws Exception {
        retryAllowed = true;
        replaySafe = true;
        maxAttempts = 2;
        Claim old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        Reply recovered = service().recover(REQUEST, x -> PriorTransaction.ENDED_WITHOUT_COMMIT, AUDIT);
        assertEquals(Result.EXECUTE, recovered.result());
        assertNotNull(recovered.claim());
        assertNotEquals(old.attemptId(), recovered.claim().attemptId());
        assertEquals(State.ABANDONED, database.attempts.get(old.attemptId()).state());
        assertEquals(State.PROCESSING, database.attempts.get(recovered.claim().attemptId()).state());
        assertEquals(2, database.attempts.size());
        assertEquals(2, database.record.count());
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void outboxJoinsSameCommitAndIsNotWrittenOnFailure() throws Exception {
        Claim claim = control.reserve(REQUEST).claim();
        OutboxEvent event = OutboxEvent.prepare("out", new OutboxEvent.Identity("sample", "aggregate", 1L, "stable"),
                Map.of(), new OutboxEvent.Admission() {
                    @Override public String stableKey(OutboxEvent.Identity id) { return id.immutableEventRef(); }
                    @Override public byte[] validateAndEncode(OutboxEvent.Identity i, Map<String, ?> m) {
                        return new byte[]{1};
                    }
                });
        database.enqueueFails = true;
        assertThrows(SQLException.class, () -> control.succeed(claim, "result", "OK", AUDIT, List.of(event),
                business(tx -> database.businessEffects++)));
        assertEquals(0, database.businessEffects);
        assertTrue(database.outcomes.isEmpty());
        assertTrue(database.events.isEmpty());
        database.enqueueFails = false;
        control.succeed(claim, "result", "OK", AUDIT, List.of(event), business(tx -> database.businessEffects++));
        assertEquals(List.of(event), database.events);
        assertEquals(1, database.outcomes.size());
    }

    @Test
    void evidenceCannotTransferOwnershipToAnotherRecordIdentity() throws Exception {
        Claim old = control.reserve(REQUEST).claim();
        clock.now = clock.now.plusSeconds(6);
        Reply reply = control.recover(REQUEST, prior -> {
            var row = database.record;
            database.record = new RecordRow(row.scope(), "different-record", row.hash(), row.state(),
                    row.attemptId(), row.count(), row.lease(), null, null);
            database.attempts.put(old.attemptId(),
                    new AttemptRow(old.attemptId(), "different-record", State.PROCESSING, true));
            return PriorTransaction.ENDED_WITHOUT_COMMIT;
        }, AUDIT);

        assertEquals(Result.NO_OP, reply.result());
        assertEquals("different-record", database.record.id());
        assertTrue(database.outcomes.isEmpty());
        assertEquals(1, database.attempts.size());
    }

    private static BusinessWrite business(Work<?> write) {
        return new BusinessWrite() {
            @Override public void lockAndRevalidate(Transaction tx) {}
            @Override public void write(Transaction tx, String outcomeId) throws SQLException { write.run(tx); }
        };
    }

    private static final class TestClock extends Clock {
        Instant now = Instant.parse("2026-12-08T00:00:00Z");
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { throw new UnsupportedOperationException(); }
        @Override public Instant instant() { return now; }
    }

    private static final class MemoryStore implements Store, Transaction {
        RecordRow record;
        boolean enqueueFails;
        int businessEffects;
        final Map<String, AttemptRow> attempts = new HashMap<>();
        final Map<String, Outcome> outcomes = new HashMap<>();
        final List<OutboxEvent> events = new ArrayList<>();

        @Override public <T> T transaction(Work<T> work) throws SQLException {
            RecordRow saved = record;
            var savedAttempts = new HashMap<>(attempts);
            var savedOutcomes = new HashMap<>(outcomes);
            var savedEvents = new ArrayList<>(events);
            int savedEffects = businessEffects;
            try {
                return work.run(this);
            } catch (SQLException | RuntimeException ex) {
                record = saved;
                attempts.clear(); attempts.putAll(savedAttempts);
                outcomes.clear(); outcomes.putAll(savedOutcomes);
                events.clear(); events.addAll(savedEvents);
                businessEffects = savedEffects;
                throw ex;
            }
        }

        @Override public RecordRow lockRecord(Scope scope) { return record; }
        @Override public AttemptRow lockAttempt(String r, String a) { return attempts.get(a); }
        @Override public void insertRecord(RecordRow row, Instant now) { assertNull(record); record = row; }
        @Override public void insertAttempt(AttemptRow row, Instant now) {
            assertTrue(attempts.values().stream().noneMatch(a -> a.state() == State.PROCESSING));
            assertNull(attempts.put(row.id(), row));
        }
        @Override public void replaceRecord(RecordRow row, Instant now) { record = row; }
        @Override public void insertOutcome(Outcome outcome) {
            assertNull(outcomes.put(outcome.claim().attemptId(), outcome));
        }
        @Override public void finishAttempt(AttemptRow old, Outcome outcome) {
            assertEquals(old.id(), outcome.claim().attemptId());
            attempts.put(old.id(), new AttemptRow(old.id(), old.recordId(), outcome.state(), old.replaySafe()));
        }
        @Override public void enqueue(OutboxEvent event, Instant now) throws SQLException {
            if (enqueueFails) throw new SQLException("fixture enqueue failed");
            events.add(event);
        }
        @Override public Connection businessConnection() { throw new AssertionError("No SQL"); }
    }
}
