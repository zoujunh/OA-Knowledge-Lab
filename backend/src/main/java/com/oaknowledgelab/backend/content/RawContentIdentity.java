package com.oaknowledgelab.backend.content;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/** Unwired A-05.1 candidate for checking a caller-supplied, already authorized Raw/Canonical pair. */
public final class RawContentIdentity {
    private RawContentIdentity() {}

    public record Root(String id, String namespace, String stableKey, String guardIdentity) {}
    public record Version(String id, String rootId, String normalizationVersion,
                          String rawSha256, String canonicalSha256) {}
    public record Expected(String rootId, String namespace, String stableKey, String versionId,
                           String normalizationVersion) {}

    public static final class VerifiedPair {
        private final Version version;
        private final byte[] raw;
        private final byte[] canonical;

        private VerifiedPair(Version version, byte[] raw, byte[] canonical) {
            this.version = version;
            this.raw = raw;
            this.canonical = canonical;
        }

        public Version version() { return version; }
        public byte[] rawBytes() { return raw.clone(); }
        public byte[] canonicalBytes() { return canonical.clone(); }
    }

    /** Complements authoritative reads. This method does no IO, policy evaluation, or normalization. */
    public static VerifiedPair verify(Expected expected, Root root, Version version, byte[] raw, byte[] canonical) {
        if (expected == null || root == null || version == null || raw == null || canonical == null
                || !same(expected.rootId(), root.id()) || !same(root.id(), root.guardIdentity())
                || !same(root.id(), version.rootId()) || !same(expected.namespace(), root.namespace())
                || !same(expected.stableKey(), root.stableKey()) || !same(expected.versionId(), version.id())
                || !same(expected.normalizationVersion(), version.normalizationVersion())) {
            throw new IllegalArgumentException("Raw root or version identity mismatch");
        }
        byte[] rawCopy = raw.clone();
        byte[] canonicalCopy = canonical.clone();
        if (!ContentSha256.digest(rawCopy).equals(version.rawSha256())
                || !ContentSha256.digest(canonicalCopy).equals(version.canonicalSha256())) {
            throw new IllegalArgumentException("Raw or Canonical byte digest mismatch");
        }
        try {
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(canonicalCopy));
        } catch (CharacterCodingException invalid) {
            throw new IllegalArgumentException("Canonical text is not valid UTF-8");
        }
        return new VerifiedPair(version, rawCopy, canonicalCopy);
    }

    private static boolean same(String expected, String actual) {
        return expected != null && !expected.isBlank() && expected.equals(actual);
    }
}
