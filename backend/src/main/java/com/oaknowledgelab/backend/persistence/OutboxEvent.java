package com.oaknowledgelab.backend.persistence;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;

public final class OutboxEvent {
    public record Identity(String type, String aggregateRef, Long generation, String immutableEventRef) {
        public Identity {
            Objects.requireNonNull(type);
            Objects.requireNonNull(aggregateRef);
            Objects.requireNonNull(immutableEventRef);
            if (generation != null && (generation < 0 || generation > 9_007_199_254_740_991L)) {
                throw new IllegalArgumentException("Invalid aggregate generation");
            }
        }
    }

    /** Approved, type-specific projection; must reject unapproved fields before encoding canonical bytes. */
    public interface Admission {
        String stableKey(Identity identity);
        byte[] validateAndEncode(Identity identity, Map<String, ?> metadata);
    }

    private final String id;
    private final String key;
    private final Identity identity;
    private final byte[] payload;
    private final String payloadHash;

    private OutboxEvent(String id, String key, Identity identity, byte[] payload) {
        this.id = Objects.requireNonNull(id);
        this.key = Objects.requireNonNull(key);
        if (id.isBlank() || key.isBlank()) {
            throw new IllegalArgumentException("Missing Outbox identity");
        }
        this.identity = Objects.requireNonNull(identity);
        this.payload = payload.clone();
        try {
            this.payloadHash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(this.payload));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }

    public static OutboxEvent prepare(String id, Identity identity, Map<String, ?> metadata, Admission admission) {
        byte[] bytes = admission.validateAndEncode(identity, Map.copyOf(metadata));
        return new OutboxEvent(id, admission.stableKey(identity), identity, bytes);
    }

    public String id() { return id; }
    public String key() { return key; }
    public Identity identity() { return identity; }
    public byte[] payload() { return payload.clone(); }
    public String payloadHash() { return payloadHash; }
}
