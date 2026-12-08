package com.oaknowledgelab.backend.readiness;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Isolated B-01/A-03.2 checks over independently loaded authoritative projections, with no writes. */
public final class DependencyRevalidation {
    private DependencyRevalidation() {}

    public record SourceBinding(String buildId, String mappingId, String sourceEntryKey, long mappingVersion,
                                String topic, String documentId, String documentVersionId) {}
    public record TopicMembership(String topic, String documentId, String documentVersionId, String mappingId) {}
    public record Generation(long sourceEpoch, long publicationGeneration) {}

    public record Discovery(Set<String> topics, Set<SourceBinding> bindings, Set<TopicMembership> members) {
        public Discovery {
            topics = Set.copyOf(topics);
            bindings = Set.copyOf(bindings);
            members = Set.copyOf(members);
        }
    }

    private record Key(String buildId, String mappingId) {}

    /**
     * Snapshot is the authority. Entry and reverse Ref must match in both directions, with no
     * last-row-wins behavior. The transactional caller still owns exhaustive queries and parent locks.
     */
    public static Set<String> affectedTopics(Set<String> changedDocuments, Collection<SourceBinding> snapshot,
                                             Collection<SourceBinding> entries, Collection<SourceBinding> refs,
                                             Collection<TopicMembership> oldMembers,
                                             Collection<TopicMembership> newMembers) {
        var authoritative = byIdentity(snapshot);
        if (!authoritative.equals(byIdentity(entries)) || !authoritative.equals(byIdentity(refs))) {
            throw new IllegalStateException("Snapshot, Entry and Ref projections disagree");
        }
        var impacted = new HashSet<String>();
        for (SourceBinding binding : authoritative.values()) {
            if (changedDocuments.contains(binding.documentId())) impacted.add(binding.topic());
        }
        collectMembers(changedDocuments, oldMembers, impacted);
        collectMembers(changedDocuments, newMembers, impacted);
        return Set.copyOf(impacted);
    }

    /** Requires a complete CAS expectation and performs no mutations, even when some topics match. */
    public static void requireCurrent(Discovery beforeLocks, Discovery underLocks,
                                      Map<String, Generation> expected, Map<String, Generation> current) {
        if (!beforeLocks.equals(underLocks) || !underLocks.topics().equals(expected.keySet())
                || expected.values().stream().anyMatch(g -> g == null || g.sourceEpoch() < 0
                    || g.sourceEpoch() > 9_007_199_254_740_991L || g.publicationGeneration() < 0
                    || g.publicationGeneration() > 9_007_199_254_740_991L) || !expected.equals(current)) {
            throw new IllegalStateException("Authoritative closure or generation changed; abort this transaction");
        }
    }

    private static Map<Key, SourceBinding> byIdentity(Collection<SourceBinding> values) {
        var result = new HashMap<Key, SourceBinding>();
        for (SourceBinding item : values) {
            Objects.requireNonNull(item);
            if (!present(item.buildId()) || !present(item.mappingId()) || !present(item.topic())
                    || !present(item.documentId()) || !present(item.documentVersionId())
                    || !item.mappingId().equals(item.sourceEntryKey()) || item.mappingVersion() < 1
                    || item.mappingVersion() > 9_007_199_254_740_991L
                    || result.putIfAbsent(new Key(item.buildId(), item.mappingId()), item) != null) {
                throw new IllegalStateException("Duplicate or invalid authoritative source identity");
            }
        }
        return result;
    }

    private static void collectMembers(Set<String> changedDocuments, Collection<TopicMembership> members,
                                       Set<String> impacted) {
        var seen = new HashSet<String>();
        for (TopicMembership member : members) {
            if (!present(member.topic()) || !present(member.documentId()) || !present(member.documentVersionId())
                    || !present(member.mappingId()) || !seen.add(member.mappingId())) {
                throw new IllegalStateException("Duplicate or invalid topic member identity");
            }
            if (changedDocuments.contains(member.documentId())) impacted.add(member.topic());
        }
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
