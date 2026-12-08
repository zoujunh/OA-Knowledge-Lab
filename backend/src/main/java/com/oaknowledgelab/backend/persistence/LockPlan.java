package com.oaknowledgelab.backend.persistence;

import java.io.ByteArrayOutputStream;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public final class LockPlan {
    public enum Entity {
        IDEMPOTENCY_RECORD(0, 0), IDEMPOTENCY_ATTEMPT(5, 0), POLICY_GUARD(10, 0),
        PRINCIPAL_MAPPING_GUARD(20, 0), LOGICAL_DOCUMENT(30, 0), DOCUMENT_VERSION(40, 0),
        DOCUMENT_RELATION(50, 0), ACCESS_SCOPE_BINDING(60, 10), ACL_VERSION(60, 20),
        POLICY_VERSION(60, 30), POLICY_DEFINITION(60, 40), DOCUMENT_REVIEW(70, 10),
        CLAIM_INVENTORY(70, 20), CLAIM_INVENTORY_ATTESTATION(70, 30), AMENDMENT_SCOPE(70, 40),
        SCOPE_REVIEW_EVENT(70, 50), WIKI_BUILD(80, 0), TOPIC_MAPPING_MANIFEST(85, 0),
        WIKI_CONTRIBUTION(90, 10), BUILD_SOURCE_SNAPSHOT(90, 20), BUILD_SOURCE_SNAPSHOT_ENTRY(90, 30),
        SOURCE_TOPIC_MAPPING(90, 40), PRINCIPAL_MAPPING_DEPENDENCY(90, 50), BUILD_SOURCE_REF(90, 60),
        TOPIC_GENERATION(100, 0), SEARCH_INDEX_GENERATION(110, 0), PUBLICATION_EVENT(120, 10), AUDIT_EVENT(120, 20);

        private final int layer;
        private final int rank;

        Entity(int layer, int rank) {
            this.layer = layer;
            this.rank = rank;
        }

        public int layer() { return layer; }
        public int rank() { return rank; }
    }

    public record Key(Entity entity, byte[] canonicalStableId) {
        public Key {
            java.util.Objects.requireNonNull(entity);
            if (canonicalStableId.length == 0) {
                throw new IllegalArgumentException("Empty stable identity");
            }
            canonicalStableId = canonicalStableId.clone();
        }

        public static Key single(Entity entity, String rawId) {
            return new Key(entity, encodeUtf8(rawId));
        }

        /**
         * Encodes a composite stable identity using 4-byte big-endian unsigned UTF-8 byte length prefixes
         * for each part so distinct part tuples never collide under concatenation.
         */
        public static Key composite(Entity entity, String... parts) {
            if (parts == null || parts.length == 0) {
                throw new IllegalArgumentException("Composite identity requires at least one part");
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
                var bytes = StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(rawId));
                byte[] canonical = new byte[bytes.remaining()];
                bytes.get(canonical);
                return canonical;
            } catch (CharacterCodingException invalid) {
                throw new IllegalArgumentException("Invalid UTF-8 identity", invalid);
            }
        }

        @Override
        public byte[] canonicalStableId() {
            return canonicalStableId.clone();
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
