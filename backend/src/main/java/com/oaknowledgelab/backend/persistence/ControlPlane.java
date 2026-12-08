package com.oaknowledgelab.backend.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Shared write protocol. This class has no Spring wiring or default operation policy. */
public final class ControlPlane {
    public enum State { PROCESSING, SUCCEEDED, RETRYABLE_FAILURE, TERMINAL_FAILURE, ABANDONED }
    public enum Result { EXECUTE, CONFLICT, IN_PROGRESS, REPLAY, TERMINAL, RETRY_BLOCKED, NO_OP }
    public enum PriorTransaction { ENDED_WITHOUT_COMMIT, UNCONFIRMED }

    public record Scope(String principal, String operation, String key) {}
    public record Request(Scope scope, String hash) {
        public Request {
            Objects.requireNonNull(scope);
            if (hash == null || !hash.matches("[0-9a-f]{64}")) {
                throw new IllegalArgumentException("Expected the approved request digest");
            }
        }
    }
    public record Claim(Request request, String recordId, String attemptId) {}
    public record RecordRow(Scope scope, String id, String hash, State state, String attemptId,
                            long count, Instant lease, String resultRef, String failureCode) {}
    public record AttemptRow(String id, String recordId, State state, boolean replaySafe) {}
    public record AuditContext(String actor, String action, String targetType, String targetId,
                               String requestId, String traceId, String beforeHash, String afterHash) {}
    public record Outcome(String id, Claim claim, State state, String code, Instant occurredAt,
                          AuditContext audit) {}
    public record Reply(Result result, Claim claim, String value) {}

    /** The caller supplies approved parameters; the module does not select production values. */
    public record Policy(Duration lease, long maximumAttempts, boolean retryAllowed, boolean replaySafe) {
        public Policy {
            Objects.requireNonNull(lease, "Control-plane lease duration");
            if (lease.isZero() || lease.isNegative() || maximumAttempts < 1
                    || maximumAttempts > 9_007_199_254_740_991L
                    || (!retryAllowed && replaySafe && maximumAttempts != 1)) {
                throw new IllegalArgumentException(
                        "Invalid approved policy: replay-safe operations that disallow retry must use one attempt");
            }
        }
    }

    public interface Approval {
        Policy policyFor(Request request);
        String abandonedOutcomeCode(Request request);
        /** Recheck current visibility against the same transaction, before disclosing a replay. */
        void authorizeReplay(Transaction tx, Request request, State state, String ref) throws SQLException;
    }

    @FunctionalInterface
    public interface Ids {
        String next();
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(Transaction tx) throws SQLException;
    }

    public interface Store {
        <T> T transaction(Work<T> work) throws SQLException;
    }

    public interface Transaction {
        RecordRow lockRecord(Scope scope) throws SQLException;
        AttemptRow lockAttempt(String recordId, String attemptId) throws SQLException;
        void insertRecord(RecordRow row, Instant now) throws SQLException;
        void insertAttempt(AttemptRow row, Instant now) throws SQLException;
        void replaceRecord(RecordRow row, Instant now) throws SQLException;
        void insertOutcome(Outcome outcome) throws SQLException;
        void finishAttempt(AttemptRow prior, Outcome outcome) throws SQLException;
        void enqueue(OutboxEvent event, Instant now) throws SQLException;
        /** Internal business repositories share this connection and must never alter its lifecycle. */
        Connection businessConnection();
    }

    @FunctionalInterface
    public interface RecoveryEvidence {
        /** Read authoritative transaction outcome after releasing the caller's Record lock. */
        PriorTransaction observe(Claim prior) throws SQLException;
    }

    public interface BusinessWrite {
        /** Acquire the complete planned Guard and entity closure, then current-read and revalidate it. */
        void lockAndRevalidate(Transaction tx) throws SQLException;
        void write(Transaction tx, String outcomeId) throws SQLException;
    }

    private final Store store;
    private final Approval approval;
    private final Clock clock;
    private final Ids ids;

    public ControlPlane(Store store, Approval approval, Clock clock, Ids ids) {
        this.store = Objects.requireNonNull(store);
        this.approval = Objects.requireNonNull(approval);
        this.clock = Objects.requireNonNull(clock);
        this.ids = Objects.requireNonNull(ids);
    }

    public static final class DuplicateReservation extends SQLException {
        DuplicateReservation(SQLException cause) {
            super("Concurrent reservation must be read back by its scope", cause);
        }
    }

    public Reply reserve(Request request) throws SQLException {
        Policy policy = approval.policyFor(request);
        try {
            return store.transaction(tx -> reserve(tx, request, policy, true));
        } catch (DuplicateReservation concurrentInsert) {
            // The adapter reports this only after rollback. Do not retry an unconfirmed transaction.
            return store.transaction(tx -> reserve(tx, request, policy, false));
        }
    }

    private Reply reserve(Transaction tx, Request request, Policy policy, boolean allowInsert) throws SQLException {
        RecordRow row = tx.lockRecord(request.scope());
        Instant now = clock.instant();
        if (row == null) {
            if (!allowInsert) {
                throw new SQLException("Conflicting insert did not identify the requested scope");
            }
            row = new RecordRow(request.scope(), ids.next(), request.hash(), State.PROCESSING,
                    null, 0, plus(now, policy.lease()), null, null);
            tx.insertRecord(row, now);
            return next(tx, request, row, policy, now);
        }
        if (!row.hash().equals(request.hash())) {
            return reply(Result.CONFLICT, "IDEMPOTENCY_CONFLICT");
        }
        current(tx, row);
        return switch (row.state()) {
            case PROCESSING -> reply(Result.IN_PROGRESS, "IDEMPOTENCY_IN_PROGRESS");
            case SUCCEEDED, TERMINAL_FAILURE -> replay(tx, request, row);
            case RETRYABLE_FAILURE -> eligibleToRetry(row, policy)
                    ? next(tx, request, row, policy, now) : blockedRetry(tx, request, row);
            case ABANDONED -> throw new IllegalStateException("Abandoned Record");
        };
    }

    public Reply recover(Request request, RecoveryEvidence evidence, AuditContext audit) throws SQLException {
        Policy policy = approval.policyFor(request);
        Objects.requireNonNull(evidence);

        // First acquire and release Record -> Attempt. This waits for any prior business transaction
        // holding Record to finish, but deliberately releases the lock before asking the evidence source.
        // A JDBC-backed evidence source must never open a second connection while this transaction holds Record.
        Reply observedOwner = store.transaction(tx -> {
            RecordRow row = tx.lockRecord(request.scope());
            if (row == null) {
                return reply(Result.NO_OP, null);
            }
            if (!row.hash().equals(request.hash())) {
                return reply(Result.CONFLICT, "IDEMPOTENCY_CONFLICT");
            }
            AttemptRow attempt = current(tx, row);
            if (row.state() == State.SUCCEEDED || row.state() == State.TERMINAL_FAILURE) {
                return replay(tx, request, row);
            }
            if (row.state() == State.RETRYABLE_FAILURE) {
                return blockedRetry(tx, request, row);
            }
            if (row.state() != State.PROCESSING) {
                return reply(Result.NO_OP, null);
            }
            if (clock.instant().isBefore(row.lease())) {
                return reply(Result.IN_PROGRESS, "IDEMPOTENCY_IN_PROGRESS");
            }
            return new Reply(Result.EXECUTE, new Claim(request, row.id(), attempt.id()), null);
        });
        if (observedOwner.result() != Result.EXECUTE) {
            return observedOwner;
        }

        Claim prior = observedOwner.claim();
        PriorTransaction priorState = evidence.observe(prior);

        // Reacquire and revalidate ownership after the evidence read. The old Attempt may have been
        // completed or superseded while the lock was released; stale evidence must never transfer ownership.
        return store.transaction(tx -> {
            RecordRow row = tx.lockRecord(request.scope());
            if (row == null) {
                return reply(Result.NO_OP, null);
            }
            if (!row.hash().equals(request.hash())) {
                return reply(Result.CONFLICT, "IDEMPOTENCY_CONFLICT");
            }
            AttemptRow attempt = current(tx, row);
            if (row.state() == State.SUCCEEDED || row.state() == State.TERMINAL_FAILURE) {
                return replay(tx, request, row);
            }
            if (row.state() == State.RETRYABLE_FAILURE) {
                return blockedRetry(tx, request, row);
            }
            if (row.state() != State.PROCESSING || !prior.recordId().equals(row.id())
                    || !prior.attemptId().equals(attempt.id())) {
                return reply(Result.NO_OP, null);
            }
            Instant now = clock.instant();
            if (now.isBefore(row.lease()) || priorState != PriorTransaction.ENDED_WITHOUT_COMMIT) {
                return reply(Result.IN_PROGRESS, "IDEMPOTENCY_IN_PROGRESS");
            }
            if (!attempt.replaySafe()) {
                finish(tx, row, attempt, outcome(prior, State.TERMINAL_FAILURE,
                        "RECOVERY_NOT_REPLAY_SAFE", audit, now), null);
                return reply(Result.TERMINAL, "RECOVERY_NOT_REPLAY_SAFE");
            }
            if (row.count() >= policy.maximumAttempts()) {
                finish(tx, row, attempt, outcome(prior, State.TERMINAL_FAILURE,
                        "RETRY_BUDGET_EXHAUSTED", audit, now), null);
                return reply(Result.TERMINAL, "RETRY_BUDGET_EXHAUSTED");
            }
            if (!policy.retryAllowed()) {
                return reply(Result.RETRY_BLOCKED, null);
            }
            finishAttempt(tx, attempt, outcome(prior, State.ABANDONED,
                    approval.abandonedOutcomeCode(request), audit, now));
            return next(tx, request, row, policy, now);
        });
    }

    public void succeed(Claim claim, String resultRef, String outcomeCode, AuditContext audit,
                        List<OutboxEvent> events, BusinessWrite business) throws SQLException {
        requireText(resultRef);
        store.transaction(tx -> {
            RecordRow row = tx.lockRecord(claim.request().scope());
            AttemptRow attempt = ownedAttempt(tx, row, claim);
            Instant now = clock.instant();
            if (attempt == null || !now.isBefore(row.lease())) {
                throw new IllegalStateException("Attempt ownership or lease lost");
            }
            business.lockAndRevalidate(tx);
            Outcome outcome = outcome(claim, State.SUCCEEDED, outcomeCode, audit, now);
            // RawLifecycleEvent can reference the outcome parent inside the same transaction.
            tx.insertOutcome(outcome);
            business.write(tx, outcome.id());
            for (OutboxEvent event : events) {
                tx.enqueue(event, now);
            }
            tx.finishAttempt(attempt, outcome);
            tx.replaceRecord(terminalRecord(row, outcome, resultRef), now);
            return null;
        });
    }

    public Reply recordFailure(Claim claim, RecoveryEvidence evidence, State failedState,
                               String code, AuditContext audit) throws SQLException {
        if (failedState != State.TERMINAL_FAILURE && failedState != State.RETRYABLE_FAILURE) {
            throw new IllegalArgumentException("Expected a failure state");
        }
        Objects.requireNonNull(evidence);
        if (evidence.observe(claim) != PriorTransaction.ENDED_WITHOUT_COMMIT) {
            return reply(Result.NO_OP, null);
        }
        return store.transaction(tx -> {
            RecordRow row = tx.lockRecord(claim.request().scope());
            AttemptRow attempt = ownedAttempt(tx, row, claim);
            if (attempt == null) {
                return reply(Result.NO_OP, null);
            }
            finish(tx, row, attempt, outcome(claim, failedState, code, audit, clock.instant()), null);
            return reply(failedState == State.TERMINAL_FAILURE ? Result.TERMINAL : Result.RETRY_BLOCKED, code);
        });
    }

    private static Instant plus(Instant base, Duration duration) {
        try {
            return base.plus(duration);
        } catch (java.time.DateTimeException | ArithmeticException failure) {
            throw new IllegalArgumentException("Control-plane lease exceeds the supported instant range", failure);
        }
    }

    private static boolean eligibleToRetry(RecordRow row, Policy policy) {
        return policy.retryAllowed() && row.count() < policy.maximumAttempts();
    }

    private Reply blockedRetry(Transaction tx, Request request, RecordRow row) throws SQLException {
        approval.authorizeReplay(tx, request, row.state(), row.failureCode());
        return reply(Result.RETRY_BLOCKED, row.failureCode());
    }

    private Reply replay(Transaction tx, Request request, RecordRow row) throws SQLException {
        boolean succeeded = row.state() == State.SUCCEEDED;
        String stored = succeeded ? row.resultRef() : row.failureCode();
        requireText(stored);
        approval.authorizeReplay(tx, request, row.state(), stored);
        return reply(succeeded ? Result.REPLAY : Result.TERMINAL, stored);
    }

    private Reply next(Transaction tx, Request request, RecordRow row, Policy policy, Instant now) throws SQLException {
        var attempt = new AttemptRow(ids.next(), row.id(), State.PROCESSING, policy.replaySafe());
        tx.insertAttempt(attempt, now);
        tx.replaceRecord(new RecordRow(row.scope(), row.id(), row.hash(), State.PROCESSING, attempt.id(),
                Math.addExact(row.count(), 1), plus(now, policy.lease()), null, null), now);
        return new Reply(Result.EXECUTE, new Claim(request, row.id(), attempt.id()), null);
    }

    private static AttemptRow current(Transaction tx, RecordRow row) throws SQLException {
        requireText(row.attemptId());
        AttemptRow attempt = tx.lockAttempt(row.id(), row.attemptId());
        if (attempt == null || !row.id().equals(attempt.recordId()) || !row.attemptId().equals(attempt.id())
                || attempt.state() != row.state() || row.state() == State.ABANDONED
                || row.count() < 1 || (row.state() == State.PROCESSING) != (row.lease() != null)) {
            throw new IllegalStateException("Inconsistent Record and Attempt");
        }
        return attempt;
    }

    private static AttemptRow ownedAttempt(Transaction tx, RecordRow row, Claim claim) throws SQLException {
        if (row == null || row.state() != State.PROCESSING || !row.hash().equals(claim.request().hash())
                || !row.id().equals(claim.recordId()) || !claim.attemptId().equals(row.attemptId())) {
            return null;
        }
        return current(tx, row);
    }

    private Outcome outcome(Claim claim, State state, String code, AuditContext audit, Instant now) {
        requireText(code);
        Objects.requireNonNull(audit);
        if (!claim.request().scope().principal().equals(audit.actor())) {
            throw new IllegalArgumentException("Outcome actor does not match the request scope");
        }
        return new Outcome(ids.next(), claim, state, code, now, audit);
    }

    private static void finish(Transaction tx, RecordRow row, AttemptRow attempt, Outcome outcome, String ref)
            throws SQLException {
        finishAttempt(tx, attempt, outcome);
        tx.replaceRecord(terminalRecord(row, outcome, ref), outcome.occurredAt());
    }

    private static void finishAttempt(Transaction tx, AttemptRow attempt, Outcome outcome) throws SQLException {
        tx.insertOutcome(outcome);
        tx.finishAttempt(attempt, outcome);
    }

    private static RecordRow terminalRecord(RecordRow row, Outcome outcome, String ref) {
        return new RecordRow(row.scope(), row.id(), row.hash(), outcome.state(), row.attemptId(),
                row.count(), null, ref, outcome.state() == State.SUCCEEDED ? null : outcome.code());
    }

    private static Reply reply(Result result, String value) {
        return new Reply(result, null, value);
    }

    private static void requireText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required control-plane identity is missing");
        }
    }
}
