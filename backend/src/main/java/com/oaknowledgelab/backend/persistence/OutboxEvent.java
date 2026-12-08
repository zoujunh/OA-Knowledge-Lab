package com.oaknowledgelab.backend.persistence;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class OutboxEvent {
    private static final String ENVELOPE_SCHEMA = "oa-outbox-event/v1";
    private static final ObjectMapper JSON = new ObjectMapper(
            JsonFactory.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build());

    public record Identity(String type, String aggregateRef, Long generation, String immutableEventRef) {
        public Identity {
            requireIdentityText(type, "event type");
            requireIdentityText(aggregateRef, "aggregate reference");
            requireIdentityText(immutableEventRef, "immutable event reference");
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

    /** Versioned payload envelope persisted in the existing JSON payload_bytes column. */
    public record PersistedPayload(String eventKey, Identity identity, byte[] metadataBytes) {
        public PersistedPayload {
            requireIdentityText(eventKey, "event key");
            Objects.requireNonNull(identity);
            metadataBytes = Objects.requireNonNull(metadataBytes).clone();
        }

        @Override
        public byte[] metadataBytes() {
            return metadataBytes.clone();
        }
    }

    private final String id;
    private final String key;
    private final Identity identity;
    private final byte[] payload;
    private final String payloadHash;

    private OutboxEvent(String id, String key, Identity identity, byte[] payload, String payloadHash) {
        this.id = Objects.requireNonNull(id);
        this.key = Objects.requireNonNull(key);
        if (id.isBlank()) {
            throw new IllegalArgumentException("Missing Outbox row identity");
        }
        requireIdentityText(key, "event key");
        this.identity = Objects.requireNonNull(identity);
        this.payload = payload.clone();
        this.payloadHash = Objects.requireNonNull(payloadHash);
    }

    public static OutboxEvent prepare(String id, Identity identity, Map<String, ?> metadata, Admission admission) {
        Objects.requireNonNull(admission);
        byte[] metadataBytes = Objects.requireNonNull(
                admission.validateAndEncode(Objects.requireNonNull(identity), Map.copyOf(metadata)),
                "Admission returned null metadata bytes");
        String key = admission.stableKey(identity);
        PersistedPayload persisted = new PersistedPayload(key, identity, metadataBytes);
        return new OutboxEvent(id, key, identity, encode(persisted), payloadHash(persisted));
    }

    public static PersistedPayload decodePayload(byte[] bytes) {
        Objects.requireNonNull(bytes);
        try {
            JsonNode root;
            try (JsonParser parser = JSON.getFactory().createParser(bytes)) {
                root = JSON.readTree(parser);
                if (parser.nextToken() != null) {
                    throw new IllegalArgumentException("Trailing data in Outbox payload envelope");
                }
            }
            if (root == null || !root.isObject() || root.size() != 7
                    || !root.path("schema").isTextual()
                    || !ENVELOPE_SCHEMA.equals(root.path("schema").textValue())
                    || !root.path("eventKey").isTextual()
                    || !root.path("eventType").isTextual()
                    || !root.path("aggregateRef").isTextual()
                    || !root.has("aggregateGeneration")
                    || !root.path("immutableEventRef").isTextual()
                    || !root.path("metadataBase64").isTextual()) {
                throw new IllegalArgumentException("Invalid Outbox payload envelope");
            }
            JsonNode generationNode = root.get("aggregateGeneration");
            Long generation;
            if (generationNode == null || generationNode.isNull()) {
                generation = null;
            } else if (generationNode.isIntegralNumber() && generationNode.canConvertToLong()) {
                generation = generationNode.longValue();
            } else {
                throw new IllegalArgumentException("Invalid Outbox aggregate generation");
            }
            byte[] metadata = Base64.getDecoder().decode(root.path("metadataBase64").textValue());
            return new PersistedPayload(root.path("eventKey").textValue(),
                    new Identity(root.path("eventType").textValue(), root.path("aggregateRef").textValue(),
                            generation, root.path("immutableEventRef").textValue()), metadata);
        } catch (IllegalArgumentException failure) {
            throw failure;
        } catch (Exception failure) {
            throw new IllegalArgumentException("Invalid Outbox payload envelope", failure);
        }
    }

    public static boolean matchesProjection(PersistedPayload payload, String eventKey, String eventType,
                                            String aggregateRef, Long generation) {
        Identity identity = payload.identity();
        return payload.eventKey().equals(eventKey)
                && identity.type().equals(eventType)
                && identity.aggregateRef().equals(aggregateRef)
                && Objects.equals(identity.generation(), generation);
    }

    /**
     * Hash a deterministic length-prefixed binary projection, not the JSON text stored by MySQL.
     * MySQL's JSON binary storage may normalize key order/whitespace when read back.
     */
    public static String payloadHash(PersistedPayload payload) {
        try {
            byte[] canonical = canonicalBytes(payload);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }

    private static byte[] canonicalBytes(PersistedPayload payload) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(buffer)) {
            writeBytes(output, ENVELOPE_SCHEMA.getBytes(StandardCharsets.UTF_8));
            writeBytes(output, payload.eventKey().getBytes(StandardCharsets.UTF_8));
            writeBytes(output, payload.identity().type().getBytes(StandardCharsets.UTF_8));
            writeBytes(output, payload.identity().aggregateRef().getBytes(StandardCharsets.UTF_8));
            if (payload.identity().generation() == null) {
                output.writeByte(0);
            } else {
                output.writeByte(1);
                output.writeLong(payload.identity().generation());
            }
            writeBytes(output, payload.identity().immutableEventRef().getBytes(StandardCharsets.UTF_8));
            writeBytes(output, payload.metadataBytes());
        } catch (IOException impossible) {
            throw new IllegalStateException("Could not encode canonical Outbox identity", impossible);
        }
        return buffer.toByteArray();
    }

    private static void writeBytes(DataOutputStream output, byte[] value) throws IOException {
        output.writeInt(value.length);
        output.write(value);
    }

    private static byte[] encode(PersistedPayload payload) {
        ObjectNode envelope = JSON.createObjectNode();
        envelope.put("schema", ENVELOPE_SCHEMA);
        envelope.put("eventKey", payload.eventKey());
        envelope.put("eventType", payload.identity().type());
        envelope.put("aggregateRef", payload.identity().aggregateRef());
        if (payload.identity().generation() == null) {
            envelope.putNull("aggregateGeneration");
        } else {
            envelope.put("aggregateGeneration", payload.identity().generation());
        }
        envelope.put("immutableEventRef", payload.identity().immutableEventRef());
        envelope.put("metadataBase64", Base64.getEncoder().encodeToString(payload.metadataBytes()));
        try {
            return JSON.writeValueAsBytes(envelope);
        } catch (Exception failure) {
            throw new IllegalArgumentException("Could not encode Outbox payload envelope", failure);
        }
    }

    private static void requireIdentityText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing " + label);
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

    public String id() { return id; }
    public String key() { return key; }
    public Identity identity() { return identity; }
    public byte[] payload() { return payload.clone(); }
    public String payloadHash() { return payloadHash; }
}
