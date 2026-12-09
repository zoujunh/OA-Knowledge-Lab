package com.oaknowledgelab.backend.persistence;

import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Explicit pump entry point, with no scheduling, receiver binding, or default retry policy. */
public final class OutboxDelivery {
    public enum Acknowledgement { APPLIED, DUPLICATE, STALE, RETRY, CONFLICT }
    static final class PayloadIntegrityFailure extends SQLException {
        PayloadIntegrityFailure(Throwable cause) {
            super("Outbox payload does not match receiver admission", cause);
        }
    }

    public enum DeliveryState { PENDING, LEASED, DELIVERED, DEAD_LETTER }

    public record Lease(String id, String key, String type, String aggregateRef, Long generation,
                        byte[] payload, String payloadHash, long attempts, long fence, Instant expiresAt) {
        public Lease {
            requireColumnText(id, 128, "Outbox row identity");
            requireColumnText(key, 128, "Outbox event key");
            requireAsciiColumnText(type, 64, "Outbox event type");
            requireColumnText(aggregateRef, 128, "Outbox aggregate reference");
            payload = Objects.requireNonNull(payload, "Outbox payload").clone();
            if (payload.length == 0 || payload.length > 16_777_215) {
                throw new IllegalArgumentException("Outbox payload is empty or exceeds MEDIUMBLOB capacity");
            }
            if (payloadHash == null || !payloadHash.matches("[0-9a-f]{64}")) {
                throw new IllegalArgumentException("Invalid Outbox payload hash");
            }
            if (generation != null && (generation < 0 || generation > 9_007_199_254_740_991L)) {
                throw new IllegalArgumentException("Invalid Outbox aggregate generation");
            }
            if (attempts < 1 || attempts > 9_007_199_254_740_991L
                    || fence < 1 || fence > 9_007_199_254_740_991L) {
                throw new IllegalArgumentException("Invalid Outbox lease attempt or fence");
            }
            Objects.requireNonNull(expiresAt, "Outbox lease expiry");
        }

        @Override
        public byte[] payload() {
            return payload.clone();
        }

        /** Immutable identity persisted inside the versioned payload envelope. */
        public String immutableEventRef() {
            return verifiedPayload().identity().immutableEventRef();
        }

        OutboxEvent.PersistedPayload verifiedPayload() {
            return OutboxEvent.verifyPayload(payload, payloadHash, key, type, aggregateRef, generation);
        }
    }

    public interface Store {
        /** Committed lease transaction. Returns null when not ready or another lease is valid. */
        Lease claim(String id, Instant now, Instant expiresAt, long maxAttempts) throws SQLException;
        /** CAS by row, active fence and persisted event projection. A stale or mismatched receipt changes nothing. */
        boolean finish(Lease lease, Instant now, DeliveryState next, Instant retryAt, String reason) throws SQLException;
    }

    /**
     * Only register a receiver that atomically revalidates generation, records event_key and applies the effect.
     * An existing key may return DUPLICATE only if the immutable event identity and payload hash both match.
     */
    @FunctionalInterface
    public interface AtomicReceiver {
        Acknowledgement receiveOnce(Lease event) throws SQLException;
    }

    public record Policy(Duration lease, Duration backoff, long maximumAttempts) {
        public Policy {
            Objects.requireNonNull(lease, "Outbox lease duration");
            Objects.requireNonNull(backoff, "Outbox retry backoff");
            if (lease.isNegative() || lease.isZero() || backoff.isNegative()
                    || maximumAttempts < 1 || maximumAttempts > 9_007_199_254_740_991L) {
                throw new IllegalArgumentException("Invalid approved delivery policy");
            }
        }
    }

    private final Store store;
    private final AtomicReceiver receiver;
    private final Policy policy;
    private final Clock clock;

    public OutboxDelivery(Store store, AtomicReceiver receiver, Policy policy, Clock clock) {
        this.store = Objects.requireNonNull(store);
        this.receiver = Objects.requireNonNull(receiver);
        this.policy = Objects.requireNonNull(policy);
        this.clock = Objects.requireNonNull(clock);
    }

    public boolean deliver(String id) throws SQLException {
        requireColumnText(id, 128, "Outbox row identity");
        Instant now = clock.instant();
        Lease lease = store.claim(id, now, plus(now, policy.lease(), "Outbox lease"),
                policy.maximumAttempts());
        if (lease == null || !id.equals(lease.id()) || !clock.instant().isBefore(lease.expiresAt())) {
            return false;
        }
        if (!verify(lease)) {
            return store.finish(lease, clock.instant(), DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY");
        }
        // No database transaction surrounds the receiver call. On an uncertain send, leave the lease
        // for recovery and reuse event_key; the receiver must make replay harmless.
        Acknowledgement ack;
        try {
            ack = Objects.requireNonNull(receiver.receiveOnce(lease));
        } catch (PayloadIntegrityFailure invalid) {
            return store.finish(lease, clock.instant(), DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY");
        }
        Instant completed = clock.instant();
        return switch (ack) {
            case APPLIED, DUPLICATE -> store.finish(lease, completed, DeliveryState.DELIVERED, null, null);
            case STALE -> store.finish(lease, completed, DeliveryState.DELIVERED, null, "STALE_GENERATION");
            case CONFLICT -> store.finish(lease, completed, DeliveryState.DEAD_LETTER, null, "INBOX_CONFLICT");
            case RETRY -> lease.attempts() >= policy.maximumAttempts()
                    ? store.finish(lease, completed, DeliveryState.DEAD_LETTER, null, "DELIVERY_BUDGET")
                    : store.finish(lease, completed, DeliveryState.PENDING,
                            plus(completed, policy.backoff(), "Outbox retry backoff"), "RETRY");
        };
    }

    private static Instant plus(Instant base, Duration duration, String label) {
        try {
            return base.plus(duration);
        } catch (java.time.DateTimeException | ArithmeticException failure) {
            throw new IllegalArgumentException(label + " exceeds the supported instant range", failure);
        }
    }

    private static void requireColumnText(String value, int maximumCharacters, String label) {
        requireText(value, label);
        if (value.codePointCount(0, value.length()) > maximumCharacters) {
            throw new IllegalArgumentException(label + " exceeds its physical VARCHAR character limit");
        }
        try {
            StandardCharsets.UTF_8.newEncoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .encode(java.nio.CharBuffer.wrap(value));
        } catch (CharacterCodingException failure) {
            throw new IllegalArgumentException("Invalid UTF-8 " + label, failure);
        }
    }

    private static void requireAsciiColumnText(String value, int maximumCharacters, String label) {
        requireColumnText(value, maximumCharacters, label);
        if (!value.chars().allMatch(character -> character >= 0x20 && character <= 0x7e)) {
            throw new IllegalArgumentException(label + " must contain printable ASCII characters");
        }
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing " + label);
        }
    }

    private static boolean verify(Lease lease) {
        try {
            lease.verifiedPayload();
            return true;
        } catch (IllegalArgumentException failure) {
            return false;
        }
    }
}
