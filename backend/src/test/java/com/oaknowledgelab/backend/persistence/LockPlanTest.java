package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.oaknowledgelab.backend.persistence.LockPlan.Entity.*;
import static com.oaknowledgelab.backend.persistence.LockPlan.Key.composite;
import static com.oaknowledgelab.backend.persistence.LockPlan.Key.single;
import static org.junit.jupiter.api.Assertions.*;

class LockPlanTest {
    @Test
    void sortsByFrozenLayerRankAndUnsignedIdentity() {
        var earlier = single(LOGICAL_DOCUMENT, "a");
        var later = single(LOGICAL_DOCUMENT, "é");
        var audit = single(AUDIT_EVENT, "a");
        var publication = single(PUBLICATION_EVENT, "z");
        assertEquals(List.of(earlier, later, publication, audit),
                LockPlan.sorted(List.of(audit, later, publication, earlier)));
        assertEquals(28, LockPlan.Entity.values().length);
        assertEquals(28, Set.copyOf(List.of(LockPlan.Entity.values()).stream()
                .map(x -> x.layer() + ":" + x.rank()).toList()).size());
        assertThrows(IllegalArgumentException.class, () -> LockPlan.sorted(List.of(earlier, earlier)));
    }

    @Test
    void changedClosureRollsBackRatherThanAddingAnyLock() throws Exception {
        var build = single(WIKI_BUILD, "build");
        var root = single(TOPIC_MAPPING_MANIFEST, "topic");
        var acquired = new ArrayList<LockPlan.Key>();
        assertThrows(LockPlan.ClosureChanged.class, () -> LockPlan.acquireBusinessClosure(
                List.of(root, build), acquired::add, () -> List.of(build, root, single(LOGICAL_DOCUMENT, "new"))));
        assertEquals(List.of(build, root), acquired);
    }

    @Test
    void closureRejectsRecordScopeBeforeTakingAnyLocks() {
        var acquired = new ArrayList<LockPlan.Key>();
        assertThrows(IllegalArgumentException.class, () -> LockPlan.acquireBusinessClosure(
                List.of(single(WIKI_BUILD, "build"), single(IDEMPOTENCY_RECORD, "record")),
                acquired::add, List::of));
        assertTrue(acquired.isEmpty());
    }

    @Test
    void compositeKeysUseUnambiguousUtf8LengthPrefixesAndAreDeterministic() {
        // 1. Different parts with identical naive concatenation
        var ab_c = composite(BUILD_SOURCE_REF, "ab", "c");
        var a_bc = composite(BUILD_SOURCE_REF, "a", "bc");
        assertNotEquals(0, LockPlan.ORDER.compare(ab_c, a_bc));

        // 2. Empty string parts remain distinct
        var emptyFirst = composite(BUILD_SOURCE_REF, "", "a");
        var emptySecond = composite(BUILD_SOURCE_REF, "a", "");
        var twoEmpty = composite(BUILD_SOURCE_REF, "", "");
        assertEquals(3, LockPlan.sorted(List.of(emptyFirst, emptySecond, twoEmpty)).size());

        // 3. Delimiters inside parts do not cause ambiguity
        var colonLeft = composite(BUILD_SOURCE_REF, "a:b", "c");
        var colonRight = composite(BUILD_SOURCE_REF, "a", "b:c");
        var slashLeft = composite(BUILD_SOURCE_REF, "a/b", "c");
        var slashRight = composite(BUILD_SOURCE_REF, "a", "b/c");
        assertEquals(4, LockPlan.sorted(List.of(colonLeft, colonRight, slashLeft, slashRight)).size());

        // 4. Chinese and multi-byte UTF-8 characters use UTF-8 byte lengths (not String.length())
        var cjk = composite(POLICY_VERSION, "文档", "一");
        byte[] cjkBytes = cjk.canonicalStableId();
        // "文档" = 6 UTF-8 bytes, "一" = 3 UTF-8 bytes => 4+6 + 4+3 = 17 bytes
        assertEquals(17, cjkBytes.length);
        assertEquals(6, cjkBytes[3] & 0xFF);
        assertEquals(3, cjkBytes[13] & 0xFF);

        var multibyte = composite(POLICY_DEFINITION, "é", "😀");
        byte[] mbBytes = multibyte.canonicalStableId();
        // "é" = 2 UTF-8 bytes, "😀" = 4 UTF-8 bytes => 4+2 + 4+4 = 14 bytes
        assertEquals(14, mbBytes.length);
        assertEquals(2, mbBytes[3] & 0xFF);
        assertEquals(4, mbBytes[9] & 0xFF);
        assertArrayEquals("😀".getBytes(StandardCharsets.UTF_8),
                java.util.Arrays.copyOfRange(mbBytes, 10, 14));

        // 5. Different length prefixes preserve exact big-endian prefix & unsigned ordering
        var shortKey = composite(BUILD_SOURCE_SNAPSHOT_ENTRY, "b", "m");
        var longerKey = composite(BUILD_SOURCE_SNAPSHOT_ENTRY, "bb", "m");
        assertTrue(LockPlan.ORDER.compare(shortKey, longerKey) < 0);
        assertEquals(1, shortKey.canonicalStableId()[3] & 0xFF);
        assertEquals(2, longerKey.canonicalStableId()[3] & 0xFF);

        // 6. Determinism: identical inputs produce identical bytes & reject duplicates in sorted()
        var first = composite(PRINCIPAL_MAPPING_DEPENDENCY, "文档", "a:b");
        var second = composite(PRINCIPAL_MAPPING_DEPENDENCY, "文档", "a:b");
        assertArrayEquals(first.canonicalStableId(), second.canonicalStableId());
        assertEquals(0, LockPlan.ORDER.compare(first, second));
        assertThrows(IllegalArgumentException.class, () -> LockPlan.sorted(List.of(first, second)));

        // 7. Distinct composite keys sort alongside frozen (layer, rank, stable ID) rules & preserve part order
        var docKey = single(LOGICAL_DOCUMENT, "doc-1");
        var swapped = composite(BUILD_SOURCE_REF, "map-2", "build-1");
        var ordered = composite(BUILD_SOURCE_REF, "build-1", "map-2");
        assertNotEquals(0, LockPlan.ORDER.compare(ordered, swapped));
        assertEquals(List.of(docKey, swapped, ordered), LockPlan.sorted(List.of(swapped, docKey, ordered)));
    }

    @Test
    void enforcesSingleVersusCompositeArityPerEntityToPreventCrossEncodingCollisions() {
        long singleCount = java.util.Arrays.stream(LockPlan.Entity.values()).filter(e -> !e.isComposite()).count();
        long compositeCount = java.util.Arrays.stream(LockPlan.Entity.values()).filter(LockPlan.Entity::isComposite).count();
        assertEquals(23, singleCount);
        assertEquals(5, compositeCount);

        for (LockPlan.Entity entity : LockPlan.Entity.values()) {
            if (entity.isComposite()) {
                assertThrows(IllegalArgumentException.class, () -> single(entity, "\u0000\u0000\u0000\u0001a"));
                assertThrows(IllegalArgumentException.class, () -> composite(entity, "only-one"));
                assertThrows(IllegalArgumentException.class, () -> composite(entity, "a", "b", "c"));
                assertThrows(NullPointerException.class, () -> composite(entity, "a", null));
            } else {
                assertThrows(IllegalArgumentException.class, () -> composite(entity, "a"));
                assertThrows(IllegalArgumentException.class, () -> composite(entity, "a", "b"));
                assertNotNull(single(entity, "\u0000\u0000\u0000\u0001a"));
            }
        }
    }

    @Test
    void keyCannotBypassFactoriesAndRejectsInvalidUtf8AndWrongArity() throws Exception {
        // 1. No public constructor exists to bypass Entity.keyArity or UTF-8 validation
        assertEquals(0, LockPlan.Key.class.getConstructors().length);

        // 2. Direct factory misuse for composite / single entities is rejected
        assertThrows(IllegalArgumentException.class, () -> single(POLICY_VERSION, "single"));
        assertThrows(IllegalArgumentException.class, () -> composite(LOGICAL_DOCUMENT, "a", "b"));

        // 3. Invalid UTF-8 input is rejected
        assertThrows(IllegalArgumentException.class, () -> single(LOGICAL_DOCUMENT, "\uD800"));
        assertThrows(IllegalArgumentException.class, () -> composite(POLICY_VERSION, "dom", "\uD800"));

        // 4. Defense-in-depth private constructor also rejects invalid UTF-8 and malformed/single bytes for composite
        var ctor = LockPlan.Key.class.getDeclaredConstructor(LockPlan.Entity.class, byte[].class);
        ctor.setAccessible(true);
        var invalidUtf8 = assertThrows(InvocationTargetException.class,
                () -> ctor.newInstance(LOGICAL_DOCUMENT, new byte[]{(byte) 0xFF}));
        assertInstanceOf(IllegalArgumentException.class, invalidUtf8.getCause());

        var rawSingleForComposite = assertThrows(InvocationTargetException.class,
                () -> ctor.newInstance(POLICY_VERSION, "raw".getBytes(StandardCharsets.UTF_8)));
        assertInstanceOf(IllegalArgumentException.class, rawSingleForComposite.getCause());

        // 5. Value-based equals/hashCode/toString preserved
        var k1 = single(LOGICAL_DOCUMENT, "doc-1");
        var k2 = single(LOGICAL_DOCUMENT, "doc-1");
        var c1 = composite(POLICY_VERSION, "dom", "1");
        var c2 = composite(POLICY_VERSION, "dom", "1");
        assertEquals(k1, k2);
        assertEquals(k1.hashCode(), k2.hashCode());
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertNotEquals(k1, c1);
        assertTrue(k1.toString().contains("LOGICAL_DOCUMENT"));
    }
}
