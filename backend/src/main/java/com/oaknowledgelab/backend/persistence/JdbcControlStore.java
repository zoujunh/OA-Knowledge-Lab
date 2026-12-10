package com.oaknowledgelab.backend.persistence;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLClientInfoException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import static com.oaknowledgelab.backend.persistence.ControlPlane.*;
import static com.oaknowledgelab.backend.persistence.OutboxDelivery.DeliveryState;

/** Unwired adapter. No DataSource, connection URL, startup migration, or connection fallback. */
public final class JdbcControlStore implements ControlPlane.Store, ControlPlane.RecoveryEvidence, OutboxDelivery.Store {
    private static final Instant MIN_DATETIME = Instant.parse("1000-01-01T00:00:00Z");
    private static final Instant MAX_DATETIME = Instant.parse("9999-12-31T23:59:59.999999Z");
    private static final Pattern BUSINESS_DML = Pattern.compile("(?i)^(SELECT|INSERT|UPDATE|DELETE)\\b");
    /** Provide an idle connection whose physical Lab identity and session have already been verified. */
    @FunctionalInterface
    public interface VerifiedConnections {
        Connection open() throws SQLException;
    }

    public static final class TransactionOutcomeUnknown extends SQLException {
        private boolean isolated;

        boolean isolated() { return isolated; }

        TransactionOutcomeUnknown(Throwable cause) {
            super("Transaction outcome is unknown; authoritative readback is required", cause);
        }
    }

    public static final class TransactionCommittedCloseFailure extends SQLException {
        TransactionCommittedCloseFailure(Throwable cause) {
            super("Transaction committed, but connection close failed; do not retry the business operation", cause);
        }

        public boolean committed() {
            return true;
        }
    }

    @FunctionalInterface
    private interface SqlWork<T> {
        T run(Connection connection) throws SQLException;
    }

    @FunctionalInterface
    interface ReadRow<T> {
        T read(ResultSet rows) throws SQLException;
    }

    private record Queued(String key, String type, String ref, Long generation, byte[] payload, String hash,
                          DeliveryState state, long attempts, long fence, Instant ready, Instant expires) {}

    private final VerifiedConnections connections;

    public JdbcControlStore(VerifiedConnections connections) {
        this.connections = Objects.requireNonNull(connections);
    }

    @Override
    public <T> T transaction(Work<T> work) throws SQLException {
        return transaction(work, false);
    }

    <T> T transactionWithIsolation(Work<T> work) throws SQLException {
        return transaction(work, true);
    }

    private <T> T transaction(Work<T> work, boolean isolateUnknown) throws SQLException {
        return executeTransaction(connection -> {
            var session = new Session(connection);
            try {
                return work.run(session);
            } finally {
                session.active = false;
            }
        }, true, isolateUnknown);
    }

    /**
     * Acquires the authoritative Record -> Attempt rows on a separately verified physical connection.
     * SELECT ... FOR UPDATE waits for any prior business transaction holding Record to commit or roll back.
     * This method is called only after ControlPlane has released its first Record lock transaction.
     */
    @Override
    public PriorTransaction observe(Claim prior) throws SQLException {
        Objects.requireNonNull(prior);
        return inReadTransaction(connection -> {
            Scope scope = prior.request().scope();
            RecordRow row = query(connection, """
                    SELECT idempotency_record_id,request_hash,status,current_attempt_id,attempt_count,
                           lease_expires_at,result_ref,failure_code
                    FROM idempotency_record
                    WHERE principal_id=? AND operation=? AND idempotency_key=? FOR UPDATE
                    """, rs -> new RecordRow(scope, rs.getString(1), rs.getString(2), state(rs.getString(3)),
                    rs.getString(4), rs.getLong(5), instant(rs, "lease_expires_at"),
                    rs.getString(7), rs.getString(8)), scope.principal(), scope.operation(), scope.key());
            if (row == null || !row.id().equals(prior.recordId())
                    || !row.hash().equals(prior.request().hash())
                    || row.state() != State.PROCESSING
                    || !prior.attemptId().equals(row.attemptId())
                    || row.count() < 1 || row.lease() == null
                    || row.resultRef() != null || row.failureCode() != null) {
                return PriorTransaction.UNCONFIRMED;
            }
            AttemptRow attempt = query(connection, """
                    SELECT attempt_id,idempotency_record_id,attempt_status,replay_safe
                    FROM idempotency_attempt WHERE idempotency_record_id=? AND attempt_id=? FOR UPDATE
                    """, rs -> new AttemptRow(rs.getString(1), rs.getString(2), state(rs.getString(3)),
                    rs.getBoolean(4)), row.id(), prior.attemptId());
            if (attempt == null || !attempt.id().equals(prior.attemptId())
                    || !attempt.recordId().equals(row.id()) || attempt.state() != State.PROCESSING) {
                return PriorTransaction.UNCONFIRMED;
            }
            return PriorTransaction.ENDED_WITHOUT_COMMIT;
        });
    }

    private <T> T inTransaction(SqlWork<T> work) throws SQLException {
        return executeTransaction(work, true, false);
    }

    private <T> T inReadTransaction(SqlWork<T> work) throws SQLException {
        return executeTransaction(work, false, false);
    }

    private <T> T executeTransaction(SqlWork<T> work, boolean classifyCloseAfterCommit,
                                     boolean isolateUnknown) throws SQLException {
        Connection connection = Objects.requireNonNull(connections.open(), "Verified connection");
        boolean committed = false;
        Throwable primaryFailure = null;
        try {
            if (!connection.getAutoCommit()) {
                throw new SQLException("Control-plane transaction requires an idle connection");
            }
            connection.setAutoCommit(false);
            T result;
            try {
                result = work.run(connection);
            } catch (SQLException | RuntimeException | Error failure) {
                try {
                    connection.rollback();
                } catch (SQLException | RuntimeException rollbackFailure) {
                    var unknown = new TransactionOutcomeUnknown(rollbackFailure);
                    unknown.addSuppressed(failure);
                    throw unknown;
                }
                throw failure;
            }
            try {
                connection.commit();
                committed = true;
            } catch (SQLException | RuntimeException failure) {
                throw new TransactionOutcomeUnknown(failure);
            }
            return result;
        } catch (SQLException | RuntimeException | Error failure) {
            primaryFailure = failure;
            if (isolateUnknown && failure instanceof TransactionOutcomeUnknown uncertain) {
                try {
                    connection.abort(Runnable::run);
                    uncertain.isolated = true;
                } catch (SQLException | RuntimeException isolationFailure) {
                    uncertain.addSuppressed(isolationFailure);
                }
            }
            throw failure;
        } finally {
            try {
                connection.close();
            } catch (SQLException | RuntimeException closeFailure) {
                if (primaryFailure != null) {
                    if (primaryFailure != closeFailure) {
                        primaryFailure.addSuppressed(closeFailure);
                    }
                } else if (committed && classifyCloseAfterCommit) {
                    // A close failure after an acknowledged business commit must not look like a safe-to-retry
                    // business failure. The caller must perform authoritative readback before retrying.
                    throw new TransactionCommittedCloseFailure(closeFailure);
                } else {
                    throw closeFailure;
                }
            }
        }
    }

    private static final class Session implements Transaction {
        private final Connection connection;
        private final Connection businessView;
        private final Thread owner = Thread.currentThread();
        private boolean active = true;

        private Session(Connection connection) {
            this.connection = Objects.requireNonNull(connection);
            this.businessView = guardedConnection(this);
        }

        private Connection activeConnection() throws SQLException {
            if (Thread.currentThread() != owner || !active) {
                throw new SQLException("Business JDBC objects are restricted to their transaction callback");
            }
            return connection;
        }

        @Override
        public RecordRow lockRecord(Scope scope) throws SQLException {
            return query(activeConnection(), """
                    SELECT idempotency_record_id,request_hash,status,current_attempt_id,attempt_count,
                           lease_expires_at,result_ref,failure_code
                    FROM idempotency_record
                    WHERE principal_id=? AND operation=? AND idempotency_key=? FOR UPDATE
                    """, rs -> new RecordRow(scope, rs.getString(1), rs.getString(2), state(rs.getString(3)),
                    rs.getString(4), rs.getLong(5), instant(rs, "lease_expires_at"),
                    rs.getString(7), rs.getString(8)), scope.principal(), scope.operation(), scope.key());
        }

        @Override
        public AttemptRow lockAttempt(String recordId, String attemptId) throws SQLException {
            return query(activeConnection(), """
                    SELECT attempt_id,idempotency_record_id,attempt_status,replay_safe
                    FROM idempotency_attempt WHERE idempotency_record_id=? AND attempt_id=? FOR UPDATE
                    """, rs -> new AttemptRow(rs.getString(1), rs.getString(2), state(rs.getString(3)),
                    rs.getBoolean(4)), recordId, attemptId);
        }

        @Override
        public void insertRecord(RecordRow row, Instant now) throws SQLException {
            try {
                one(activeConnection(), """
                        INSERT INTO idempotency_record
                        (idempotency_record_id,principal_id,operation,idempotency_key,request_hash,status,
                         current_attempt_id,attempt_count,lease_expires_at,result_ref,failure_code,created_at,updated_at)
                        VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
                        """, row.id(), row.scope().principal(), row.scope().operation(), row.scope().key(), row.hash(),
                        value(row.state()), row.attemptId(), row.count(), row.lease(), row.resultRef(), row.failureCode(), now, now);
            } catch (SQLException failure) {
                if (failure.getErrorCode() == 1062) {
                    throw new DuplicateReservation(failure);
                }
                throw failure;
            }
        }

        @Override
        public void insertAttempt(AttemptRow row, Instant now) throws SQLException {
            one(activeConnection(), """
                    INSERT INTO idempotency_attempt
                    (attempt_id,idempotency_record_id,attempt_status,started_at,replay_safe) VALUES (?,?,?,?,?)
                    """, row.id(), row.recordId(), value(row.state()), now, row.replaySafe());
        }

        @Override
        public void replaceRecord(RecordRow row, Instant now) throws SQLException {
            one(activeConnection(), """
                    UPDATE idempotency_record SET status=?,current_attempt_id=?,attempt_count=?,lease_expires_at=?,
                     result_ref=?,failure_code=?,updated_at=? WHERE idempotency_record_id=? AND request_hash=?
                    """, value(row.state()), row.attemptId(), row.count(), row.lease(), row.resultRef(),
                    row.failureCode(), now, row.id(), row.hash());
        }

        @Override
        public void insertOutcome(Outcome outcome) throws SQLException {
            var a = outcome.audit();
            one(activeConnection(), """
                    INSERT INTO audit_event
                    (event_id,event_kind,actor_principal_id,action,target_type,target_id,request_id,before_hash,
                     after_hash,result,reason_code,occurred_at,trace_id,idempotency_record_id,attempt_id)
                    VALUES (?,'attempt_outcome',?,?,?,?,?,?,?,?,?,?,?,?,?)
                    """, outcome.id(), a.actor(), a.action(), a.targetType(), a.targetId(), a.requestId(),
                    a.beforeHash(), a.afterHash(), value(outcome.state()), outcome.code(), outcome.occurredAt(),
                    a.traceId(), outcome.claim().recordId(), outcome.claim().attemptId());
        }

        @Override
        public void finishAttempt(AttemptRow prior, Outcome outcome) throws SQLException {
            one(activeConnection(), """
                    UPDATE idempotency_attempt SET attempt_status=?,finished_at=?,outcome_code=?,
                     outcome_audit_event_id=? WHERE idempotency_record_id=? AND attempt_id=? AND attempt_status='processing'
                    """, value(outcome.state()), outcome.occurredAt(), outcome.code(), outcome.id(), prior.recordId(), prior.id());
        }

        @Override
        public Connection businessConnection() {
            return businessView;
        }

        @Override
        public void enqueue(OutboxEvent event, Instant now) throws SQLException {
            var identity = event.identity();
            Instant createdAt = outboxTime(now);
            one(activeConnection(), """
                    INSERT INTO transactional_outbox
                    (outbox_event_id,event_key,event_type,aggregate_ref,aggregate_generation,payload_bytes,payload_hash,
                     created_at,next_attempt_at) VALUES (?,?,?,?,?,?,?,?,?)
                    """, event.id(), event.key(), identity.type(), identity.aggregateRef(), identity.generation(),
                    event.payload(), event.payloadHash(), createdAt, createdAt);
        }
    }

    @Override
    public OutboxDelivery.Lease claim(String id, Instant now, Instant expiresAt, long maxAttempts) throws SQLException {
        requireOutboxRowId(id);
        Objects.requireNonNull(now, "Outbox claim time");
        Objects.requireNonNull(expiresAt, "Outbox lease expiry");
        Instant claimAt = outboxTime(now);
        Instant leaseUntil = outboxTime(expiresAt);
        if (!leaseUntil.isAfter(claimAt) || maxAttempts < 1 || maxAttempts > 9_007_199_254_740_991L) {
            throw new IllegalArgumentException("Invalid Outbox claim expiry or attempt budget");
        }
        return inTransaction(connection -> {
            Queued queued = query(connection, """
                    SELECT event_key,event_type,aggregate_ref,aggregate_generation,payload_bytes,payload_hash,
                     delivery_status,attempt_count,lease_fence,next_attempt_at,lease_expires_at
                    FROM transactional_outbox WHERE outbox_event_id=? FOR UPDATE
                    """, rs -> new Queued(rs.getString(1), rs.getString(2), rs.getString(3),
                    rs.getObject(4, Long.class), rs.getBytes(5), rs.getString(6),
                    DeliveryState.valueOf(rs.getString(7).toUpperCase(Locale.ROOT)), rs.getLong(8), rs.getLong(9),
                    instant(rs, "next_attempt_at"), instant(rs, "lease_expires_at")), id);
            if (queued == null || !isReady(queued, claimAt)) {
                return null;
            }
            if (queued.attempts() >= maxAttempts || queued.fence() >= 9_007_199_254_740_991L) {
                deadLetter(connection, id, "DELIVERY_BUDGET");
                return null;
            }
            long attempts = Math.addExact(queued.attempts(), 1);
            long fence = Math.addExact(queued.fence(), 1);
            OutboxDelivery.Lease lease;
            try {
                lease = new OutboxDelivery.Lease(id, queued.key(), queued.type(), queued.ref(), queued.generation(),
                        queued.payload(), queued.hash(), attempts, fence, leaseUntil);
                lease.verifiedPayload();
            } catch (IllegalArgumentException | NullPointerException invalidStoredPayload) {
                deadLetter(connection, id, "PAYLOAD_INTEGRITY");
                return null;
            }
            one(connection, """
                    UPDATE transactional_outbox SET delivery_status='leased',attempt_count=?,lease_fence=?,lease_expires_at=?
                    WHERE outbox_event_id=?
                    """, attempts, fence, leaseUntil, id);
            return lease;
        });
    }

    private static void deadLetter(Connection connection, String id, String reason) throws SQLException {
        one(connection, """
                UPDATE transactional_outbox SET delivery_status='dead_letter',lease_expires_at=NULL,
                 last_error_code=? WHERE outbox_event_id=?
                """, reason, id);
    }

    private static boolean isReady(Queued row, Instant now) {
        return switch (row.state()) {
            case PENDING -> !now.isBefore(row.ready());
            case LEASED -> !now.isBefore(row.expires());
            case DELIVERED, DEAD_LETTER -> false;
        };
    }

    @Override
    public boolean finish(OutboxDelivery.Lease lease, Instant now, DeliveryState next, Instant retryAt, String reason)
            throws SQLException {
        Objects.requireNonNull(lease, "Outbox lease");
        Objects.requireNonNull(now, "Outbox finish time");
        Objects.requireNonNull(next, "Outbox next state");
        if (next == DeliveryState.LEASED || (next == DeliveryState.PENDING) != (retryAt != null)
                || (retryAt != null && retryAt.isBefore(now))
                || (next == DeliveryState.DEAD_LETTER && (reason == null || reason.isBlank()))) {
            throw new IllegalArgumentException("Invalid Outbox transition");
        }
        if (reason != null && (reason.isBlank() || reason.length() > 64
                || !reason.chars().allMatch(character -> character >= 0x20 && character <= 0x7e))) {
            throw new IllegalArgumentException("Invalid Outbox error reason code");
        }
        Instant finishedAt = outboxTime(now);
        Instant readyAt = retryAt == null ? finishedAt : outboxTime(retryAt);
        return inTransaction(connection -> update(connection, """
                UPDATE transactional_outbox SET delivery_status=?,lease_expires_at=NULL,next_attempt_at=?,
                 delivered_at=?,last_error_code=?
                WHERE outbox_event_id=? AND delivery_status='leased' AND lease_fence=? AND lease_expires_at>?
                 AND event_key=? AND event_type=? AND aggregate_ref=? AND aggregate_generation <=> ? AND payload_hash=?
                """, value(next), readyAt, next == DeliveryState.DELIVERED ? finishedAt : null,
                reason, lease.id(), lease.fence(), finishedAt, lease.key(), lease.type(), lease.aggregateRef(),
                lease.generation(), lease.payloadHash()) == 1);
    }

    /**
     * Business repositories share the transaction's physical connection but must not own its lifecycle.
     * The guarded JDBC view also prevents Statement/ResultSet accessors and unwrap() from leaking the
     * underlying physical connection back to application code.
     */
    private static Connection guardedConnection(Session session) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    String name = method.getName();
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (name) {
                            case "toString" -> "GuardedBusinessConnection";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> throw new AssertionError(name);
                        };
                    }
                    if (name.equals("unwrap")) {
                        throw new SQLFeatureNotSupportedException("Unwrapping the physical transaction connection is forbidden");
                    }
                    if (name.equals("isWrapperFor")) {
                        return false;
                    }
                    if (name.equals("getMetaData")) {
                        throw new SQLFeatureNotSupportedException("Connection metadata is unavailable through the business view");
                    }
                    if (name.equals("setClientInfo")) {
                        throw new SQLClientInfoException(
                                "Business repositories cannot change physical connection client properties", null);
                    }
                    if (name.equals("commit") || name.equals("rollback") || name.equals("close")
                            || name.equals("abort") || name.equals("releaseSavepoint")
                            || name.equals("beginRequest") || name.equals("endRequest") || name.equals("prepareCall")
                            || name.equals("createStatement")
                            || name.startsWith("set")) {
                        throw new SQLFeatureNotSupportedException(
                                "Business repositories cannot change transaction or physical connection state");
                    }
                    if (name.equals("prepareStatement")) {
                        requireBusinessDml((String) args[0]);
                    }
                    try {
                        Object result = method.invoke(session.activeConnection(), args);
                        if (result instanceof PreparedStatement statement) {
                            return guardedStatement(statement, (Connection) proxy, session);
                        }
                        return result;
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    private static PreparedStatement guardedStatement(PreparedStatement delegate, Connection businessView,
                                                      Session session) {
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(), new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (name) {
                            case "toString" -> "GuardedBusinessStatement";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> method.invoke(delegate, args);
                        };
                    }
                    if (name.equals("getConnection")) {
                        session.activeConnection();
                        return businessView;
                    }
                    if (name.equals("unwrap")) {
                        throw new SQLFeatureNotSupportedException("Unwrapping a business statement is forbidden");
                    }
                    if (name.equals("isWrapperFor")) {
                        return false;
                    }
                    if (args != null && args.length > 0 && args[0] instanceof String
                            && (name.startsWith("execute") || name.equals("addBatch"))) {
                        throw new SQLFeatureNotSupportedException("Business statements cannot replace their prepared SQL");
                    }
                    try {
                        session.activeConnection();
                        Object result = method.invoke(delegate, args);
                        if (result instanceof java.sql.ResultSet rows) {
                            return guardedResultSet(rows, (Statement) proxy, session);
                        }
                        return result;
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    private static java.sql.ResultSet guardedResultSet(java.sql.ResultSet delegate, Statement businessStatement,
                                                        Session session) {
        return (java.sql.ResultSet) Proxy.newProxyInstance(java.sql.ResultSet.class.getClassLoader(),
                new Class<?>[]{java.sql.ResultSet.class}, (proxy, method, args) -> {
                    String name = method.getName();
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (name) {
                            case "toString" -> "GuardedBusinessResultSet";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> method.invoke(delegate, args);
                        };
                    }
                    if (name.equals("getStatement")) {
                        session.activeConnection();
                        return businessStatement;
                    }
                    if (name.equals("unwrap")) {
                        throw new SQLFeatureNotSupportedException("Unwrapping a business result set is forbidden");
                    }
                    if (name.equals("isWrapperFor")) {
                        return false;
                    }
                    try {
                        session.activeConnection();
                        return method.invoke(delegate, args);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    private static void requireBusinessDml(String sql) throws SQLException {
        // Only trusted, single prepared DML statements belong in the business repository.
        if (sql == null || sql.indexOf(';') >= 0 || !BUSINESS_DML.matcher(sql.stripLeading()).find()) {
            throw new SQLFeatureNotSupportedException("Business SQL must be a single prepared SELECT/INSERT/UPDATE/DELETE");
        }
    }

    private static Instant outboxTime(Instant time) {
        // Match DATETIME(6) before comparing and binding. The database must not round lease boundaries.
        Instant rounded = time.truncatedTo(ChronoUnit.MICROS);
        if (rounded.isBefore(MIN_DATETIME) || rounded.isAfter(MAX_DATETIME)) {
            throw new IllegalArgumentException("Outbox time exceeds the persisted DATETIME(6) range");
        }
        return rounded;
    }

    private static void requireOutboxRowId(String id) {
        if (id == null || id.isBlank() || id.codePointCount(0, id.length()) > 128) {
            throw new IllegalArgumentException("Invalid Outbox row identity");
        }
        try {
            java.nio.charset.StandardCharsets.UTF_8.newEncoder()
                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                    .encode(java.nio.CharBuffer.wrap(id));
        } catch (java.nio.charset.CharacterCodingException failure) {
            throw new IllegalArgumentException("Invalid UTF-8 Outbox row identity", failure);
        }
    }

    private static State state(String value) {
        return State.valueOf(value.toUpperCase(Locale.ROOT));
    }

    private static String value(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        LocalDateTime value = rs.getObject(column, LocalDateTime.class);
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }

    static <T> T query(Connection connection, String sql, ReadRow<T> mapper, Object... args) throws SQLException {
        try (PreparedStatement stmt = prepare(connection, sql, args); ResultSet rows = stmt.executeQuery()) {
            if (!rows.next()) {
                return null;
            }
            T result = mapper.read(rows);
            if (rows.next()) {
                throw new SQLException("Control-plane key did not identify a unique row");
            }
            return result;
        }
    }

    private static void one(Connection connection, String sql, Object... args) throws SQLException {
        if (update(connection, sql, args) != 1) {
            throw new SQLException("Control-plane write did not affect one row");
        }
    }

    static int update(Connection connection, String sql, Object... args) throws SQLException {
        try (PreparedStatement stmt = prepare(connection, sql, args)) {
            return stmt.executeUpdate();
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object[] args) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(sql);
        try {
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg instanceof byte[] bytes) {
                    stmt.setBytes(i + 1, bytes);
                } else {
                    stmt.setObject(i + 1, arg instanceof Instant time
                            ? LocalDateTime.ofInstant(time, ZoneOffset.UTC) : arg);
                }
            }
            return stmt;
        } catch (SQLException | RuntimeException failure) {
            try {
                stmt.close();
            } catch (SQLException close) {
                failure.addSuppressed(close);
            }
            throw failure;
        }
    }
}
