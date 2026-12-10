package com.oaknowledgelab.backend.content;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static com.oaknowledgelab.backend.content.StrictJsonPrevalidator.*;

/** Byte-local checks for the closed Manifest contracts. External reference validity is a separate read. */
public final class ManifestIdentity {
    private static final String FROZEN = "0bc14643f50d946971715ecdc9349a59d7d65605";
    private static final long MAX = 9_007_199_254_740_991L;

    public enum Kind {
        CLAIM_INVENTORY("claim-inventory-jcs-v2", "2", ManifestIdentity::claimInventory),
        AMENDMENT_SCOPE("amendment-scope-manifest-jcs-v2", "2", ManifestIdentity::amendmentScope),
        SOURCE_MAPPING("source-mapping-manifest-jcs-v3", "3", ManifestIdentity::sourceMapping),
        TOPIC_MAPPING("topic-mapping-manifest-jcs-v1", "1", ManifestIdentity::topicMapping),
        BUILD_SOURCE("build-source-snapshot-jcs-v3", "3", ManifestIdentity::buildSource);

        private final StrictJsonPrevalidator validator;

        Kind(String id, String version, Consumer<Value> check) {
            this.validator = new StrictJsonPrevalidator(new Profile() {
                private final ProfileIdentity identity = new ProfileIdentity(id, version,
                        ContentSha256.digest(bytes(FROZEN + "/" + id + "/" + LAB_LIMITS)));

                @Override public ProfileIdentity identity() { return identity; }

                @Override public void validate(Value value) { check.accept(value); }
            }, LAB_LIMITS);
        }
    }

    private ManifestIdentity() {}

    public static ValidatedJson validate(Kind kind, byte[] input) {
        if (kind == null) throw new Rejected(Category.INPUT_SOURCE_MISMATCH);
        ValidatedJson validated = kind.validator.validate(input);
        if (kind == Kind.BUILD_SOURCE) JcsCanonicalizer.verifyBuildSourceEntries(validated);
        return validated;
    }

    private record Section(long start, long end, long count) {}

    private static void claimInventory(Value value) {
        var root = fields(value, "schema_version", "inventory_id", "inventory_version", "document_version_id",
                "inventory_creator_principal_id", "canonical_text_sha256", "normalization_version",
                "section_inventory", "claims", "section_count", "claim_count");
        require("claim-inventory-jcs-v2".equals(text(root, "schema_version")));
        text(root, "inventory_id");
        integer(root, "inventory_version", 1);
        text(root, "document_version_id");
        text(root, "inventory_creator_principal_id");
        hash(root, "canonical_text_sha256");
        text(root, "normalization_version");
        var sections = new HashMap<String, Section>();
        String previous = null;
        for (Value row : array(root, "section_inventory")) {
            var section = fields(row, "section_version_id", "canonical_text_sha256", "start_cp", "end_cp", "claim_count");
            String id = text(section, "section_version_id");
            require(previous == null || compare(previous, id) < 0);
            previous = id;
            hash(section, "canonical_text_sha256");
            long start = integer(section, "start_cp", 0);
            long end = integer(section, "end_cp", 0);
            require(start <= end);
            sections.put(id, new Section(start, end, integer(section, "claim_count", 0)));
        }
        String previousSection = null;
        String previousClaim = null;
        var counts = new HashMap<String, Long>();
        List<Value> claims = array(root, "claims");
        for (Value row : claims) {
            var claim = fields(row, "section_version_id", "claim_key", "start_cp", "end_cp",
                    "claim_text_sha256", "evidence_anchor_id");
            String sectionId = text(claim, "section_version_id");
            String claimKey = text(claim, "claim_key");
            if (previousSection != null) {
                int order = compare(previousSection, sectionId);
                require(order < 0 || order == 0 && compare(previousClaim, claimKey) < 0);
            }
            previousSection = sectionId;
            previousClaim = claimKey;
            long start = integer(claim, "start_cp", 0);
            long end = integer(claim, "end_cp", 0);
            hash(claim, "claim_text_sha256");
            text(claim, "evidence_anchor_id");
            Section section = sections.get(sectionId);
            require(section != null && start < end && start >= section.start() && end <= section.end());
            counts.merge(sectionId, 1L, Long::sum);
        }
        require(integer(root, "section_count", 0) == sections.size());
        require(integer(root, "claim_count", 0) == claims.size());
        sections.forEach((id, section) -> require(counts.getOrDefault(id, 0L) == section.count()));
    }

    private static void topicMapping(Value value) {
        var root = fields(value, "schema_version", "topic_key", "topic_mapping_version", "source_topic_mappings");
        require("topic-mapping-manifest-jcs-v1".equals(text(root, "schema_version")));
        text(root, "topic_key");
        integer(root, "topic_mapping_version", 0);
        String previous = null;
        var versions = new HashSet<String>();
        for (Value row : array(root, "source_topic_mappings")) {
            var mapping = fields(row, "mapping_id", "logical_document_id", "document_version_id", "mapping_version");
            String id = text(mapping, "mapping_id");
            require(previous == null || compare(previous, id) < 0);
            previous = id;
            text(mapping, "logical_document_id");
            require(versions.add(text(mapping, "document_version_id")));
            integer(mapping, "mapping_version", 1);
        }
    }

    private record ClaimReference(String document, String section, String key) {}

    private static void amendmentScope(Value value) {
        var root = fields(value, "schema_version", "relation_id", "source_claim_inventory_id",
                "source_claim_inventory_hash", "source_inventory_attestation_id", "target_claim_inventory_id",
                "target_claim_inventory_hash", "target_inventory_attestation_id", "source_claim_count",
                "target_claim_count", "entries");
        allowed(root, "schema_version", "amendment-scope-manifest-jcs-v2");
        String relation = text(root, "relation_id");
        for (String side : List.of("source", "target")) {
            text(root, side + "_claim_inventory_id");
            hash(root, side + "_claim_inventory_hash");
            text(root, side + "_inventory_attestation_id");
        }
        long sourceCount = integer(root, "source_claim_count", 0);
        long targetCount = integer(root, "target_claim_count", 0);
        var source = new HashSet<ClaimReference>();
        var target = new HashSet<ClaimReference>();
        for (var entry : ordered(root, "entries", "scope_entry_id", "relation_id", "disposition",
                "source_document_version_id", "source_section_version_id", "source_claim_key", "source_claim_text_sha256",
                "target_document_version_id", "target_section_version_id", "target_claim_key", "target_claim_text_sha256",
                "evidence_anchor_refs", "reason_code", "validation_status")) {
            require(relation.equals(text(entry, "relation_id")));
            String disposition = allowed(entry, "disposition", "mapped", "carried_forward", "unchanged", "removed", "added");
            claimReference(entry, "source", !"added".equals(disposition), source);
            boolean hasTarget = "mapped".equals(disposition) || "carried_forward".equals(disposition)
                    || "added".equals(disposition);
            claimReference(entry, "target", hasTarget, target);
            if ("carried_forward".equals(disposition)) {
                require(entry.get("source_claim_text_sha256").equals(entry.get("target_claim_text_sha256")));
            }
            var anchors = ordered(entry, "evidence_anchor_refs", "evidence_id");
            if (hasTarget) require(!anchors.isEmpty());
            text(entry, "reason_code");
            allowed(entry, "validation_status", "validated", "unresolved", "rejected");
        }
        require(source.size() == sourceCount && target.size() == targetCount);
    }

    private static void claimReference(Map<String, Value> entry, String side, boolean applicable,
                                       Set<ClaimReference> references) {
        String document = side + "_document_version_id";
        String section = side + "_section_version_id";
        String key = side + "_claim_key";
        String sha256 = side + "_claim_text_sha256";
        if (applicable) {
            require(references.add(new ClaimReference(text(entry, document), text(entry, section), text(entry, key))));
            hash(entry, sha256);
        } else {
            require(entry.get(document) == Literal.NULL && entry.get(section) == Literal.NULL
                    && entry.get(key) == Literal.NULL && entry.get(sha256) == Literal.NULL);
        }
    }

    private static void sourceMapping(Value value) {
        var root = fields(value, "schema_version", "logical_document_id", "source_mapping_version",
                "document_versions", "relations", "access_scope_bindings", "document_reviews",
                "claim_inventory_attestations", "amendment_scope_refs", "policy_bindings", "principal_mapping_snapshots");
        allowed(root, "schema_version", "source-mapping-manifest-jcs-v3");
        String document = text(root, "logical_document_id");
        integer(root, "source_mapping_version", 1);
        for (var row : ordered(root, "document_versions", "document_version_id", "logical_document_id",
                "lifecycle_state", "published_at", "effective_from", "valid_until_exclusive", "withdrawal_event_at",
                "raw_bytes_sha256", "canonical_text_sha256", "normalization_version")) {
            require(document.equals(text(row, "logical_document_id")));
            allowed(row, "lifecycle_state", "draft", "pending_review", "published", "withdrawn");
            for (String field : List.of("published_at", "effective_from", "valid_until_exclusive", "withdrawal_event_at")) {
                timestamp(row, field, true);
            }
            hash(row, "raw_bytes_sha256");
            hash(row, "canonical_text_sha256");
            text(row, "normalization_version");
        }
        var validatedAmendments = new HashMap<String, Value>();
        for (var row : ordered(root, "relations", "relation_id", "source_document_version_id",
                "target_document_version_id", "relation_type", "effective_at", "validation_status", "scope_manifest_hash")) {
            text(row, "source_document_version_id");
            text(row, "target_document_version_id");
            String type = allowed(row, "relation_type", "full_supersedes", "partial_amends", "related");
            timestamp(row, "effective_at", "related".equals(type));
            String status = allowed(row, "validation_status", "validated", "unresolved", "rejected");
            boolean validated = "partial_amends".equals(type) && "validated".equals(status);
            if (validated || row.get("scope_manifest_hash") != Literal.NULL) hash(row, "scope_manifest_hash");
            if (validated) validatedAmendments.put(text(row, "relation_id"), row.get("scope_manifest_hash"));
        }
        for (var row : ordered(root, "access_scope_bindings", "binding_id", "logical_document_id",
                "access_scope_id", "policy_domain_key", "binding_version", "status")) {
            binding(row, document, "binding_version");
        }
        for (var row : ordered(root, "document_reviews", "review_id", "document_version_id",
                "reviewed_content_hash", "decision", "reviewer_principal_id", "reviewed_at")) {
            text(row, "document_version_id");
            hash(row, "reviewed_content_hash");
            allowed(row, "decision", "approved", "rejected");
            text(row, "reviewer_principal_id");
            timestamp(row, "reviewed_at", false);
        }
        for (var row : ordered(root, "claim_inventory_attestations", "attestation_id", "inventory_id",
                "inventory_version", "inventory_manifest_hash", "reviewer_principal_id", "attested_at",
                "result", "review_note_hash")) {
            text(row, "inventory_id");
            integer(row, "inventory_version", 1);
            hash(row, "inventory_manifest_hash");
            text(row, "reviewer_principal_id");
            timestamp(row, "attested_at", false);
            allowed(row, "result", "complete", "incomplete", "rejected");
            if (row.get("review_note_hash") != Literal.NULL) hash(row, "review_note_hash");
        }
        for (var row : ordered(root, "amendment_scope_refs", "relation_id", "source_claim_inventory_hash",
                "target_claim_inventory_hash", "source_inventory_attestation_id", "target_inventory_attestation_id",
                "scope_manifest_hash", "scope_review_event_id", "scope_validation_status")) {
            String status = allowed(row, "scope_validation_status", "validated", "unresolved", "rejected");
            boolean validated = "validated".equals(status);
            for (String field : List.of("source_claim_inventory_hash", "target_claim_inventory_hash", "scope_manifest_hash")) {
                if (validated || row.get(field) != Literal.NULL) hash(row, field);
            }
            for (String field : List.of("source_inventory_attestation_id", "target_inventory_attestation_id",
                    "scope_review_event_id")) {
                if (validated || row.get(field) != Literal.NULL) text(row, field);
            }
            if (validated) {
                require(row.get("scope_manifest_hash").equals(validatedAmendments.remove(text(row, "relation_id"))));
            }
        }
        require(validatedAmendments.isEmpty());
        for (var row : ordered(root, "policy_bindings", "binding_id", "logical_document_id", "access_scope_id",
                "policy_domain_key", "policy_version", "policy_hash", "acl_hash", "status")) {
            binding(row, document, "policy_version");
            hash(row, "policy_hash");
            hash(row, "acl_hash");
        }
        for (var row : ordered(root, "principal_mapping_snapshots", "principal_mapping_domain_key",
                "mapping_version", "mapping_hash")) {
            integer(row, "mapping_version", 1);
            hash(row, "mapping_hash");
        }
    }

    private static void binding(Map<String, Value> row, String document, String versionKey) {
        require(document.equals(text(row, "logical_document_id")));
        text(row, "access_scope_id");
        text(row, "policy_domain_key");
        integer(row, versionKey, 1);
        allowed(row, "status", "active", "removed");
    }

    private static void buildSource(Value value) {
        var root = fields(value, "schema_version", "build_id", "topic_key", "topic_mapping_snapshot",
                "source_mapping_snapshots", "sources");
        allowed(root, "schema_version", "build-source-snapshot-jcs-v3");
        text(root, "build_id");
        String topic = text(root, "topic_key");
        var snapshot = fields(root.get("topic_mapping_snapshot"), "topic_key", "topic_mapping_version",
                "topic_mapping_hash");
        require(topic.equals(text(snapshot, "topic_key")));
        integer(snapshot, "topic_mapping_version", 0);
        hash(snapshot, "topic_mapping_hash");
        var sourceDocuments = new HashSet<String>();
        for (var row : ordered(root, "source_mapping_snapshots", "logical_document_id", "source_mapping_version",
                "source_mapping_hash")) {
            sourceDocuments.add(text(row, "logical_document_id"));
            integer(row, "source_mapping_version", 1);
            hash(row, "source_mapping_hash");
        }
        var usedDocuments = new HashSet<String>();
        var mappingIds = new HashSet<String>();
        for (var row : ordered(root, "sources", "document_version_id", "source_entry_key", "mapping_id", "mapping_version",
                "logical_document_id", "raw_bytes_sha256", "canonical_text_sha256", "normalization_version",
                "captured_source_epoch", "access_scope_id", "policy_version", "policy_hash", "acl_hash", "published_at",
                "effective_from", "valid_until_exclusive", "withdrawal_event_at", "relation_scope_refs",
                "snapshot_entry_hash")) {
            String mapping = text(row, "mapping_id");
            require(mapping.equals(text(row, "source_entry_key")) && mappingIds.add(mapping));
            integer(row, "mapping_version", 1);
            usedDocuments.add(text(row, "logical_document_id"));
            text(row, "normalization_version");
            text(row, "access_scope_id");
            integer(row, "captured_source_epoch", 0);
            integer(row, "policy_version", 1);
            for (String field : List.of("raw_bytes_sha256", "canonical_text_sha256", "policy_hash", "acl_hash",
                    "snapshot_entry_hash")) hash(row, field);
            timestamp(row, "published_at", false);
            timestamp(row, "effective_from", false);
            timestamp(row, "valid_until_exclusive", true);
            require(row.get("withdrawal_event_at") == Literal.NULL);
            for (var ref : ordered(row, "relation_scope_refs", "relation_id", "scope_manifest_hash")) {
                hash(ref, "scope_manifest_hash");
            }
        }
        require(!mappingIds.isEmpty() && sourceDocuments.equals(usedDocuments));
    }

    private static List<Map<String, Value>> ordered(Map<String, Value> root, String arrayKey, String sortKey,
                                                    String... otherKeys) {
        String[] keys = Arrays.copyOf(otherKeys, otherKeys.length + 1);
        keys[otherKeys.length] = sortKey;
        var result = new ArrayList<Map<String, Value>>();
        String previous = null;
        for (Value value : array(root, arrayKey)) {
            var row = fields(value, keys);
            String key = text(row, sortKey);
            require(previous == null || compare(previous, key) < 0);
            previous = key;
            result.add(row);
        }
        return result;
    }

    private static String allowed(Map<String, Value> row, String key, String... options) {
        String value = text(row, key);
        require(Set.of(options).contains(value));
        return value;
    }

    private static void timestamp(Map<String, Value> row, String field, boolean nullable) {
        if (nullable && row.get(field) == Literal.NULL) return;
        String value = text(row, field);
        require(value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\\.[0-9]{6}Z"));
        try {
            LocalDateTime.parse(value.substring(0, value.length() - 1), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException invalid) {
            throw new Rejected(Category.SCHEMA_INVALID);
        }
    }

    private static int compare(String a, String b) {
        return Arrays.compareUnsigned(bytes(a), bytes(b));
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static Map<String, Value> fields(Value value, String... keys) {
        if (value instanceof ObjectValue object && object.members().keySet().equals(Set.of(keys))) {
            return object.members();
        }
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static String text(Map<String, Value> fields, String key) {
        if (fields.get(key) instanceof TextValue value && !value.text().isEmpty()) return value.text();
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static List<Value> array(Map<String, Value> fields, String key) {
        if (fields.get(key) instanceof ArrayValue value) return value.elements();
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static void hash(Map<String, Value> fields, String key) {
        require(text(fields, key).matches("[0-9a-f]{64}"));
    }

    private static long integer(Map<String, Value> fields, String key, long min) {
        if (fields.get(key) instanceof NumberValue value) return value.safeInteger(min, MAX);
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static void require(boolean condition) {
        if (!condition) throw new Rejected(Category.SCHEMA_INVALID);
    }
}
