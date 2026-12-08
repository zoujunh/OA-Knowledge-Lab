package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.oaknowledgelab.backend.persistence.LockPlan.Entity.*;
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
}
