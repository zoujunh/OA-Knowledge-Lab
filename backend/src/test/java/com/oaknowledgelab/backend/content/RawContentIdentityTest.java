package com.oaknowledgelab.backend.content;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import static com.oaknowledgelab.backend.content.RawContentIdentity.*;
import static org.junit.jupiter.api.Assertions.*;

class RawContentIdentityTest {
    private static final Expected EXPECTED = new Expected("doc-1", "fixture", "source-a", "dv-1", "canonical-text-v1");
    private static final Root ROOT = new Root("doc-1", "fixture", "source-a", "doc-1");

    @Test
    void verifiesTheTwoByteStreamsSeparatelyAndKeepsOwnedCopies() {
        byte[] raw = bytes("line\r\n");
        byte[] canonical = bytes("line\n");
        Version version = version(raw, canonical);
        var verified = RawContentIdentity.verify(EXPECTED, ROOT, version, raw, canonical);

        raw[0] = 'x';
        canonical[0] = 'y';
        verified.rawBytes()[1] = 'z';
        assertArrayEquals(bytes("line\r\n"), verified.rawBytes());
        assertArrayEquals(bytes("line\n"), verified.canonicalBytes());
        assertEquals(version, verified.version());
    }

    @Test
    void rejectsWrongVersionNamespaceAndByteSide() {
        byte[] raw = bytes("raw");
        byte[] canonical = bytes("canonical");
        var version = version(raw, canonical);
        assertThrows(IllegalArgumentException.class, () -> RawContentIdentity.verify(EXPECTED,
                new Root("doc-1", "other-namespace", "source-a", "doc-1"), version, raw, canonical));
        assertThrows(IllegalArgumentException.class, () -> RawContentIdentity.verify(EXPECTED, ROOT,
                new Version("dv-2", "doc-1", version.normalizationVersion(), version.rawSha256(),
                        version.canonicalSha256()), raw, canonical));
        assertThrows(IllegalArgumentException.class,
                () -> RawContentIdentity.verify(EXPECTED, ROOT, version, canonical, raw));
    }

    @Test
    void rejectsCorruptCanonicalUtf8EvenWithAMatchingDigest() {
        byte[] raw = bytes("raw");
        byte[] malformed = {(byte) 0xc3, 0x28};
        assertThrows(IllegalArgumentException.class, () -> RawContentIdentity.verify(
                EXPECTED, ROOT, version(raw, malformed), raw, malformed));
    }

    private static Version version(byte[] raw, byte[] canonical) {
        return new Version("dv-1", "doc-1", "canonical-text-v1",
                ContentSha256.digest(raw), ContentSha256.digest(canonical));
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
