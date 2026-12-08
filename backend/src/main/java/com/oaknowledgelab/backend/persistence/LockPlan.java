package com.oaknowledgelab.backend.persistence;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;

public final class LockPlan {
    public enum Entity {
        IDEMPOTENCY_RECORD(0, 0, 1), IDEMPOTENCY_ATTEMPT(5, 0, 1), POLICY_GUARD(10, 0, 1),
        PRINCIPAL_MAPPING_GUARD(20, 0, 1), LOGICAL_DOCUMENT(30, 0, 1), DOCUMENT_VERSION(40, 0, 1),
        DOCUMENT_RELATION(50, 0, 1), ACCESS_SCOPE_BINDING(60, 10, 1), ACL_VERSION(60, 20, 1),
        POLICY_VERSION(60, 30, 2), POLICY_DEFINITION(60, 40, 2), DOCUMENT_REVIEW(70, 10, 1),
        CLAIM_INVENTORY(70, 20, 1), CLAIM_INVENTORY_ATTESTATION(70, 30, 1), AMENDMENT_SCOPE(70, 40, 1),
        SCOPE_REVIEW_EVENT(70, 50, 1), WIKI_BUILD(80, 0, 1), TOPIC_MAPPING_MANIFEST(85, 0, 1),
        WIKI_CONTRIBUTION(90, 10, 1), BUILD_SOURCE_SNAPSHOT(90, 20, 1), BUILD_SOURCE_SNAPSHOT_ENTRY(90, 30, 2),
        SOURCE_TOPIC_MAPPING(90, 40, 1), PRINCIPAL_MAPPING_DEPENDENCY(90, 50, 2), BUILD_SOURCE_REF(90, 60, 2),
        TOPIC_GENERATION(100, 0, 1), SEARCH_INDEX_GENERATION(110, 0, 1), PUBLICATION_EVENT(120, 10, 1), AUDIT_EVENT(120, 20, 1);

        private final int layer;
        private final int rank;
        private final int keyArity;

        Entity(int layer, int rank, int keyArity) {
            this.layer = layer;
            this.rank = rank;
            this.keyArity = keyArity;
        }

        public int layer() { return layer; }
        public int rank() { return rank; }
        public int keyArity() { return keyArity; }
        public boolean isComposite() { return keyArity > 1; }
    }

    public static final class Key {
        private final Entity entity;
        private final byte[] canonicalStableId;

        private Key(Entity entity, byte[] canonicalStableId) {
            this.entity = java.util.Objects.requireNonNull(entity);
            if (canonicalStableId == null || canonicalStableId.length == 0) {
                throw new IllegalArgumentException("Empty stable identity");
            }
            byte[] copy = canonicalStableId.clone();
            validateEncodedIdentity(entity, copy);
            this.canonicalStableId = copy;
        }

        private static void validateEncodedIdentity(Entity entity, byte[] encoded) {
            if (entity.isComposite()) {
                int offset = 0;
                int parts = 0;
                while (offset < encoded.length) {
                    if (encoded.length - offset < 4) {
                        throw new IllegalArgumentException("Truncated composite length prefix");
                    }
                    int partLen = ((encoded[offset] & 0xFF) << 24)
                            | ((encoded[offset + 1] & 0xFF) << 16)
                            | ((encoded[offset + 2] & 0xFF) << 8)
                            | (encoded[offset + 3] & 0xFF);
                    offset += 4;
                    if (partLen < 0 || partLen > encoded.length - offset) {
                        throw new IllegalArgumentException("Invalid composite part length");
                    }
                    decodeStrictUtf8(encoded, offset, partLen);
                    offset += partLen;
                    parts++;
                }
                if (parts != entity.keyArity()) {
                    throw new IllegalArgumentException(
                            "Entity " + entity + " requires exactly " + entity.keyArity() + " composite parts");
                }
            } else {
                decodeStrictUtf8(encoded, 0, encoded.length);
            }
        }

        private static void decodeStrictUtf8(byte[] bytes, int offset, int length) {
            try {
                StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes, offset, length));
            } catch (CharacterCodingException invalid) {
                throw new IllegalArgumentException("Invalid UTF-8 identity", invalid);
            }
        }

        public static Key single(Entity entity, String rawId) {
            java.util.Objects.requireNonNull(entity);
            if (entity.isComposite()) {
                throw new IllegalArgumentException(
                        "Entity " + entity + " requires a composite key of " + entity.keyArity() + " parts");
            }
            return new Key(entity, encodeUtf8(rawId));
        }

        /**
         * Encodes a composite stable identity using 4-byte big-endian unsigned UTF-8 byte length prefixes
         * for each part so distinct part tuples never collide under concatenation.
         */
        public static Key composite(Entity entity, String... parts) {
            java.util.Objects.requireNonNull(entity);
            if (!entity.isComposite()) {
                throw new IllegalArgumentException("Entity " + entity + " requires a single-part key");
            }
            if (parts == null || parts.length != entity.keyArity()) {
                throw new IllegalArgumentException(
                        "Entity " + entity + " requires exactly " + entity.keyArity() + " composite parts");
            }
            var out = new ByteArrayOutputStream();
            for (String part : parts) {
                java.util.Objects.requireNonNull(part, "Composite identity part must not be null");
                byte[] utf8 = encodeUtf8(part);
                int len = utf8.length;
                out.write((len >>> 24) & 0xFF);
                out.write((len >>> 16) & 0xFF);
                out.write((len >>> 8) & 0xFF);
                out.write(len & 0xFF);
                out.writeBytes(utf8);
            }
            return new Key(entity, out.toByteArray());
        }

        private static byte[] encodeUtf8(String rawId) {
            java.util.Objects.requireNonNull(rawId, "Stable identity must not be null");
            try {
                var bytes = StandardCharsets.UTF_8.newEncoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .encode(CharBuffer.wrap(rawId));
                byte[] canonical = new byte[bytes.remaining()];
                bytes.get(canonical);
                return canonical;
            } catch (CharacterCodingException invalid) {
                throw new IllegalArgumentException("Invalid UTF-8 identity", invalid);
            }
        }

        public Entity entity() {
            return entity;
        }

        public byte[] canonicalStableId() {
            return canonicalStableId.clone();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            return other instanceof Key key
                    && entity == key.entity
                    && Arrays.equals(canonicalStableId, key.canonicalStableId);
        }

        @Override
        public int hashCode() {
            return 31 * entity.hashCode() + Arrays.hashCode(canonicalStableId);
        }

        @Override
        public String toString() {
            return "Key[entity=" + entity + ", canonicalStableId=" + HexFormat.of().formatHex(canonicalStableId) + "]";
        }
    }

    public static final Comparator<Key> ORDER = Comparator.comparingInt((Key key) -> key.entity().layer())
            .thenComparingInt(key -> key.entity().rank())
            .thenComparing((a, b) -> Arrays.compareUnsigned(a.canonicalStableId, b.canonicalStableId));

    @FunctionalInterface
    public interface Acquire {
        void lock(Key key) throws SQLException;
    }

    @FunctionalInterface
    public interface Discover {
        Collection<Key> currentRead() throws SQLException;
    }

    public static final class ClosureChanged extends SQLException {
        ClosureChanged() {
            super("Lock closure changed; roll back and discover again from the first layer");
        }
    }

    private LockPlan() {}

    /** Composite keys must use {@link Key#composite(Entity, String...)} unambiguous length-prefixed encoding. */
    public static List<Key> sorted(Collection<Key> discovered) {
        var sorted = new ArrayList<>(discovered);
        sorted.sort(ORDER);
        for (int i = 1; i < sorted.size(); i++) {
            if (ORDER.compare(sorted.get(i - 1), sorted.get(i)) == 0) {
                throw new IllegalArgumentException("Duplicate logical lock identity");
            }
        }
        return List.copyOf(sorted);
    }

    /** Invoked after Record/Attempt are already held. Never adds locks after current-read. */
    public static void acquireBusinessClosure(Collection<Key> discovered, Acquire acquire, Discover discover)
            throws SQLException {
        List<Key> expected = sorted(discovered);
        for (Key key : expected) {
            int layer = key.entity().layer();
            if (layer <= Entity.IDEMPOTENCY_ATTEMPT.layer() || layer >= Entity.PUBLICATION_EVENT.layer()) {
                throw new IllegalArgumentException("Expected only Guard/entity locks");
            }
        }
        for (Key key : expected) {
            acquire.lock(key);
        }
        List<Key> actual = sorted(discover.currentRead());
        if (expected.size() != actual.size()) {
            throw new ClosureChanged();
        }
        for (int i = 0; i < expected.size(); i++) {
            if (ORDER.compare(expected.get(i), actual.get(i)) != 0) {
                throw new ClosureChanged();
            }
        }
    }
}
