package com.oaknowledgelab.backend.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

import com.oaknowledgelab.backend.persistence.JdbcControlStore.TransactionCommittedCloseFailure;
import com.oaknowledgelab.backend.persistence.JdbcControlStore.TransactionOutcomeUnknown;
import com.oaknowledgelab.backend.persistence.OutboxDelivery.Acknowledgement;
import com.oaknowledgelab.backend.persistence.OutboxDelivery.Lease;
import com.oaknowledgelab.backend.persistence.OutboxEvent.PersistedPayload;

/** Durable receiver for the explicitly bound A-02.2 synthetic consumer. */
public final class JdbcTransactionalInbox implements OutboxDelivery.AtomicReceiver {
    public static final String SYNTHETIC_SCOPE = "a022.synthetic_receiver";
    private static final Pattern INBOX_UK_ERROR = Pattern.compile(
            "for key '(?:transactional_inbox\\.)?uk_1'\\z");
    private static final String ENVELOPE_SCHEMA = "oa-outbox-event/v1";
    private static final long MAX_GENERATION = 9_007_199_254_740_991L;

    public interface Domain {
        /** Validate the committed authority event and acquire the complete ordered domain lock plan. */
        long lockAuthority(Connection transaction, PersistedPayload event) throws SQLException;

        /** Apply only the approved non-active derived DB effect using the supplied guarded transaction. */
        String apply(Connection transaction, PersistedPayload event) throws SQLException;
    }

    private final JdbcControlStore transactions;
    private final JdbcControlStore readback;
    private final String scope;
    private final String eventType;
    private final OutboxEvent.Admission admission;
    private final Domain domain;
    private final int maximumAttempts;

    public JdbcTransactionalInbox(JdbcControlStore.VerifiedConnections transactions,
                                  JdbcControlStore.VerifiedConnections independentPhysicalReadback,
                                  String scope, String eventType, OutboxEvent.Admission admission,
                                  Domain domain, int maximumAttempts) {
        if (!SYNTHETIC_SCOPE.equals(scope)) {
            throw new IllegalArgumentException("Inbox consumer scope is not authorized");
        }
        if (eventType == null || eventType.isBlank() || !eventType.equals(eventType.strip())
                || eventType.length() > 64 || !eventType.chars().allMatch(c -> c >= 0x20 && c <= 0x7e)) {
            throw new IllegalArgumentException("Invalid Inbox event type binding");
        }
        if (maximumAttempts < 1 || maximumAttempts > 16) {
            throw new IllegalArgumentException("Inbox transaction attempts must be between 1 and 16");
        }
        this.transactions = new JdbcControlStore(transactions);
        this.readback = new JdbcControlStore(independentPhysicalReadback);
        this.scope = scope;
        this.eventType = eventType;
        this.admission = Objects.requireNonNull(admission);
        this.domain = Objects.requireNonNull(domain);
        this.maximumAttempts = maximumAttempts;
    }

    @Override
    public Acknowledgement receiveOnce(Lease lease) throws SQLException {
        PersistedPayload event = verify(lease);
        for (int attempt = 1; attempt <= maximumAttempts; attempt++) {
            try {
                return transactions.transactionWithIsolation(tx -> receive(tx.businessConnection(), lease, event));
            } catch (FutureGeneration future) {
                return Acknowledgement.RETRY;
            } catch (TransactionOutcomeUnknown uncertain) {
                if (!uncertain.isolated()) throw uncertain;
                return recover(lease, event, uncertain);
            } catch (TransactionCommittedCloseFailure uncertain) {
                return recover(lease, event, uncertain);
            } catch (SQLException failure) {
                if (!isRetryable(failure)) {
                    throw failure;
                }
            }
        }
        return Acknowledgement.RETRY;
    }

    private PersistedPayload verify(Lease lease) throws OutboxDelivery.PayloadIntegrityFailure {
        try {
            PersistedPayload event = lease.verifiedPayload();
            if (!eventType.equals(event.identity().type()) || event.identity().generation() == null
                    || !event.eventKey().equals(event.eventKey().strip())
                    || !event.eventKey().equals(admission.stableKey(event.identity()))) {
                throw new IllegalArgumentException("Event does not match the Inbox admission");
            }
            return event;
        } catch (IllegalArgumentException failure) {
            throw new OutboxDelivery.PayloadIntegrityFailure(failure);
        }
    }

    private Acknowledgement receive(Connection connection, Lease lease, PersistedPayload event) throws SQLException {
        Acknowledgement existing = readReceipt(connection, lease, event);
        verifyCommittedOutbox(connection, lease);
        if (existing != null) {
            return existing;
        }

        LocalDateTime receivedAt = JdbcControlStore.query(connection, "SELECT UTC_TIMESTAMP(6)",
                row -> row.getObject(1, LocalDateTime.class));
        long currentGeneration = domain.lockAuthority(connection, event);
        if (currentGeneration < 0 || currentGeneration > MAX_GENERATION) {
            throw new SQLException("Invalid committed authority generation");
        }
        long generation = event.identity().generation();
        if (generation > currentGeneration) {
            throw new FutureGeneration();
        }
        if (generation < currentGeneration) {
            insert(connection, lease, event, "stale", null, receivedAt);
            return Acknowledgement.STALE;
        }
        String effect = domain.apply(connection, event);
        if (effect == null || effect.isBlank() || effect.codePointCount(0, effect.length()) > 128) {
            throw new SQLException("Inbox effect requires a valid durable reference");
        }
        insert(connection, lease, event, "applied", effect, receivedAt);
        return Acknowledgement.APPLIED;
    }

    private Acknowledgement recover(Lease lease, PersistedPayload event, SQLException uncertain) throws SQLException {
        Acknowledgement receipt;
        try {
            receipt = readback.transaction(tx -> {
                Connection connection = tx.businessConnection();
                Acknowledgement existing = readReceipt(connection, lease, event);
                verifyCommittedOutbox(connection, lease);
                return existing;
            });
        } catch (SQLException failure) {
            uncertain.addSuppressed(failure);
            throw uncertain;
        }
        if (receipt == null) {
            throw uncertain;
        }
        return receipt;
    }

    private Acknowledgement readReceipt(Connection connection, Lease lease, PersistedPayload event) throws SQLException {
        return JdbcControlStore.query(connection, """
                SELECT event_type, aggregate_ref, immutable_event_ref, aggregate_generation,
                       payload_hash, envelope_schema, disposition
                FROM transactional_inbox WHERE consumer_scope=? AND event_key=? FOR SHARE
                """, row -> {
                    var identity = event.identity();
                    if (!identity.type().equals(row.getString(1))
                            || !identity.aggregateRef().equals(row.getString(2))
                            || !identity.immutableEventRef().equals(row.getString(3))
                            || !Objects.equals(identity.generation(), row.getObject(4, Long.class))
                            || !lease.payloadHash().equals(row.getString(5))
                            || !ENVELOPE_SCHEMA.equals(row.getString(6))) {
                        return Acknowledgement.CONFLICT;
                    }
                    return switch (row.getString(7)) {
                        case "applied" -> Acknowledgement.DUPLICATE;
                        case "stale" -> Acknowledgement.STALE;
                        default -> throw new SQLException("Invalid committed Inbox disposition");
                    };
                }, scope, event.eventKey());
    }

    private static void verifyCommittedOutbox(Connection connection, Lease lease) throws SQLException {
        Boolean matches = JdbcControlStore.query(connection, """
                SELECT event_key, event_type, aggregate_ref, aggregate_generation, payload_bytes, payload_hash
                FROM transactional_outbox WHERE outbox_event_id=?
                """, row -> lease.key().equals(row.getString(1))
                        && lease.type().equals(row.getString(2))
                        && lease.aggregateRef().equals(row.getString(3))
                        && Objects.equals(lease.generation(), row.getObject(4, Long.class))
                        && Arrays.equals(lease.payload(), row.getBytes(5))
                        && lease.payloadHash().equals(row.getString(6)), lease.id());
        if (!Boolean.TRUE.equals(matches)) {
            throw new SQLException("Inbox rejected unverified committed Outbox origin");
        }
    }

    private void insert(Connection connection, Lease lease, PersistedPayload event, String disposition,
                        String effect, LocalDateTime receivedAt) throws SQLException {
        var identity = event.identity();
        try {
            JdbcControlStore.update(connection, """
                    INSERT INTO transactional_inbox
                      (inbox_entry_id, consumer_scope, event_key, event_type, aggregate_ref,
                       immutable_event_ref, aggregate_generation, payload_hash, envelope_schema,
                       disposition, effect_ref, received_at, completed_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GREATEST(?, UTC_TIMESTAMP(6)))
                    """, UUID.randomUUID().toString(), scope, event.eventKey(), identity.type(),
                    identity.aggregateRef(), identity.immutableEventRef(), identity.generation(), lease.payloadHash(),
                    ENVELOPE_SCHEMA, disposition, effect, receivedAt, receivedAt);
        } catch (SQLException failure) {
            if (failure.getErrorCode() == 1062 && "23000".equals(failure.getSQLState())
                    && failure.getMessage() != null && INBOX_UK_ERROR.matcher(failure.getMessage()).find()) {
                throw new ReceiptKeyRace(failure);
            }
            throw failure;
        }
    }

    private static boolean isRetryable(SQLException failure) {
        return failure instanceof ReceiptKeyRace || failure instanceof LockPlan.ClosureChanged
                || failure.getErrorCode() == 1205 || failure.getErrorCode() == 1213;
    }

    private static final class FutureGeneration extends SQLException {}

    private static final class ReceiptKeyRace extends SQLException {
        ReceiptKeyRace(SQLException cause) {
            super("Concurrent Inbox receipt", cause);
        }
    }
}
