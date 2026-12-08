package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.content.RawContentIdentity;

import java.io.IOException;
import java.util.Objects;

/** A-05.1 port-level read candidate. The authority and byte stores have no production bindings. */
public final class AuthorizedRawReader {
    public enum Kind { RAW, CANONICAL }

    public record Selection(RawContentIdentity.Root root, RawContentIdentity.Version version,
                            String rawKey, String canonicalKey, ReadAuthorization.Snapshot authorization) {}

    @FunctionalInterface
    public interface CurrentRead {
        /** Read current root/version, bound storage keys and authorization, under the appropriate shared Guards. */
        Selection load(ReadAuthorization.Request request, RawContentIdentity.Expected expected) throws IOException;
    }

    @FunctionalInterface
    public interface ObjectBytes {
        /** Locators are opaque and come from the current authoritative Selection. */
        byte[] read(Kind kind, String opaqueKey) throws IOException;
    }

    private final CurrentRead authority;
    private final ObjectBytes objects;

    public AuthorizedRawReader(CurrentRead authority, ObjectBytes objects) {
        this.authority = Objects.requireNonNull(authority);
        this.objects = Objects.requireNonNull(objects);
    }

    public RawContentIdentity.VerifiedPair read(ReadAuthorization.Request request, RawContentIdentity.Expected expected)
            throws IOException {
        if (request == null || expected == null || !request.readsBody()
                || !Objects.equals(expected.rootId(), request.resourceId())) {
            throw new IOException("Raw byte read was not authorized");
        }
        Selection first = resolve(request, expected);
        // Snapshot each stream before the other read. The stores may supply reused mutable buffers.
        byte[] raw = snapshot(Kind.RAW, first.rawKey());
        byte[] canonical = snapshot(Kind.CANONICAL, first.canonicalKey());
        var pair = RawContentIdentity.verify(expected, first.root(), first.version(), raw, canonical);
        if (!first.equals(resolve(request, expected))) {
            throw new IOException("Raw authority changed before the response");
        }
        return pair;
    }

    private Selection resolve(ReadAuthorization.Request request, RawContentIdentity.Expected expected)
            throws IOException {
        Selection row = authority.load(request, expected);
        if (row == null || ReadAuthorization.evaluate(request, row.authorization()) != ReadAuthorization.Decision.ALLOW
                || row.root() == null || row.version() == null || !Objects.equals(row.root().id(), expected.rootId())
                || !Objects.equals(row.root().namespace(), expected.namespace())
                || !Objects.equals(row.root().stableKey(), expected.stableKey())
                || !Objects.equals(row.root().guardIdentity(), expected.rootId())
                || !Objects.equals(row.version().rootId(), expected.rootId())
                || !Objects.equals(row.version().id(), expected.versionId())
                || !Objects.equals(row.version().normalizationVersion(), expected.normalizationVersion())
                || !present(row.rawKey()) || !present(row.canonicalKey())
                || !validHash(row.version().rawSha256()) || !validHash(row.version().canonicalSha256())) {
            throw new IOException("Raw source was not authorized or its identity was incomplete");
        }
        return row;
    }

    private byte[] snapshot(Kind kind, String key) throws IOException {
        byte[] result = objects.read(kind, key);
        if (result == null) throw new IOException("Authoritative content bytes were unavailable");
        return result.clone();
    }

    private static boolean validHash(String value) {
        return value != null && value.matches("[0-9a-f]{64}");
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
