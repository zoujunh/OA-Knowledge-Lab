package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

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
        var ab_c = composite(WIKI_BUILD, "ab", "c");
        var a_bc = composite(WIKI_BUILD, "a", "bc");
        assertNotEquals(0, LockPlan.ORDER.compare(ab_c, a_bc));

        // 2. Empty string parts remain distinct
        var emptyFirst = composite(WIKI_BUILD, "", "a");
        var emptySecond = composite(WIKI_BUILD, "a", "");
        var twoEmpty = composite(WIKI_BUILD, "", "");
        var oneEmpty = composite(WIKI_BUILD, "");
        assertEquals(4, LockPlan.sorted(List.of(emptyFirst, emptySecond, twoEmpty, oneEmpty)).size());

        // 3. Delimiters inside parts do not cause ambiguity
        var colonLeft = composite(WIKI_BUILD, "a:b", "c");
        var colonRight = composite(WIKI_BUILD, "a", "b:c");
        var slashLeft = composite(WIKI_BUILD, "a/b", "c");
        var slashRight = composite(WIKI_BUILD, "a", "b/c");
        assertEquals(4, LockPlan.sorted(List.of(colonLeft, colonRight, slashLeft, slashRight)).size());

        // 4. Chinese and multi-byte UTF-8 characters use UTF-8 byte lengths (not String.length())
        var cjk = composite(WIKI_BUILD, "文档", "一");
        byte[] cjkBytes = cjk.canonicalStableId();
        // "文档" = 6 UTF-8 bytes, "一" = 3 UTF-8 bytes => 4+6 + 4+3 = 17 bytes
        assertEquals(17, cjkBytes.length);
        assertEquals(6, cjkBytes[3] & 0xFF);
        assertEquals(3, cjkBytes[13] & 0xFF);

        var multibyte = composite(WIKI_BUILD, "é", "😀");
        byte[] mbBytes = multibyte.canonicalStableId();
        // "é" = 2 UTF-8 bytes, "😀" = 4 UTF-8 bytes => 4+2 + 4+4 = 14 bytes
        assertEquals(14, mbBytes.length);
        assertEquals(2, mbBytes[3] & 0xFF);
        assertEquals(4, mbBytes[9] & 0xFF);
        assertArrayEquals("😀".getBytes(StandardCharsets.UTF_8),
                java.util.Arrays.copyOfRange(mbBytes, 10, 14));

        // 5. Different length prefixes preserve exact big-endian prefix & unsigned ordering
        var shortKey = composite(WIKI_BUILD, "a");
        var longerKey = composite(WIKI_BUILD, "ab");
        assertTrue(LockPlan.ORDER.compare(shortKey, longerKey) < 0);
        assertEquals(1, shortKey.canonicalStableId()[3] & 0xFF);
        assertEquals(2, longerKey.canonicalStableId()[3] & 0xFF);

        // 6. Determinism: identical inputs produce identical bytes & reject duplicates in sorted()
        var first = composite(WIKI_BUILD, "文档", "a:b");
        var second = composite(WIKI_BUILD, "文档", "a:b");
        assertArrayEquals(first.canonicalStableId(), second.canonicalStableId());
        assertEquals(0, LockPlan.ORDER.compare(first, second));
        assertThrows(IllegalArgumentException.class, () -> LockPlan.sorted(List.of(first, second)));

        // 7. Distinct composite keys sort alongside frozen (layer, rank, stable ID) rules
        var docKey = composite(LOGICAL_DOCUMENT, "doc", "1");
        var sorted = LockPlan.sorted(List.of(a_bc, docKey, ab_c));
        assertEquals(List.of(docKey, a_bc, ab_c), sorted);

        assertThrows(IllegalArgumentException.class, () -> composite(WIKI_BUILD));
        assertThrows(NullPointerException.class, () -> composite(WIKI_BUILD, "a", null));
    }
}
