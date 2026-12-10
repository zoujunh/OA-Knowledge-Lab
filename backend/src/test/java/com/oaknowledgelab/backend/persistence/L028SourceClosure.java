package com.oaknowledgelab.backend.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.oaknowledgelab.backend.content.ContentSha256;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.oaknowledgelab.backend.persistence.JdbcControlStore.query;
import static com.oaknowledgelab.backend.persistence.JdbcControlStore.update;
import static com.oaknowledgelab.backend.persistence.LockPlan.Entity.*;
import static org.junit.jupiter.api.Assertions.*;

/** One published synthetic document with immutable mapping and build snapshots. */
final class L028SourceClosure {
    static final List<String> TABLES = List.of(
            "logical_document", "document_version", "document_review", "access_scope_binding", "acl_version",
            "policy_binding", "principal_membership", "principal_mapping_dependency", "source_mapping_manifest_snapshot",
            "topic_mapping_manifest", "topic_mapping_manifest_snapshot", "source_topic_mapping", "source_topic_mapping_version",
            "build_source_snapshot", "build_snapshot_source_version", "build_source_snapshot_entry", "build_source_ref",
            "wiki_build_validation_event", "wiki_build_review_event");
    private static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    private static final String SOURCE_SCHEMA = "source-mapping-manifest-jcs-v3";
    private static final String TOPIC_SCHEMA = "topic-mapping-manifest-jcs-v1";
    private static final String BUILD_SCHEMA = "build-source-snapshot-jcs-v3";
    private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 1, 0, 0);
    private static final String UTC = "2026-12-01T00:00:00.000000Z";
    private static final String NORMALIZATION = "canon-v1";
    private final String prefix;
    private final String topic;
    private final String actor;
    private final String policy;
    private final String scope;
    private final String mappingDomain;
    private final String doc;
    private final String version;
    private final String review;
    private final String mapping;
    private final String binding;
    private final String acl;
    private final String policyBinding;
    private final String reviewer;
    final byte[] policyBytes;
    final byte[] mappingBytes;
    final byte[] aclBytes;
    private final byte[] sourceBytes;
    private final byte[] topicBytes;
    private final Map<String, Object> entry;
    private final String rawHash;

    L028SourceClosure(String prefix, String topic, String actor, String policy, String scope, String mappingDomain) {
        this.prefix = prefix;
        this.topic = topic;
        this.actor = actor;
        this.policy = policy;
        this.scope = scope;
        this.mappingDomain = mappingDomain;
        doc = prefix + "-document";
        version = prefix + "-version";
        review = prefix + "-doc-review";
        mapping = prefix + "-mapping";
        binding = prefix + "-binding";
        acl = prefix + "-acl";
        policyBinding = prefix + "-policy-binding";
        reviewer = prefix + "-reviewer";
        byte[] text = ("Synthetic A-02.2 source for " + prefix + "\n").getBytes(StandardCharsets.UTF_8);
        rawHash = digest(text);
        policyBytes = bytes(values("policy_domain_key", policy, "policy_version", 1,
                "metadata_visibility", "DENY", "body_visibility", "DENY"));
        mappingBytes = bytes(values("principal_mapping_domain_key", mappingDomain, "mapping_version", 1,
                "memberships", List.of(values("principal_id", actor, "dimension", "ROLE", "member_key", "synthetic"))));
        aclBytes = bytes(values("access_scope_id", scope, "role_mode", "UNRESTRICTED", "department_mode", "UNRESTRICTED",
                "metadata_visibility", "DENY", "body_visibility", "DENY", "policy_version", 1));
        String policyHash = digest(policyBytes);
        String mappingHash = digest(mappingBytes);
        String aclHash = digest(aclBytes);
        sourceBytes = bytes(values("schema_version", SOURCE_SCHEMA, "logical_document_id", doc, "source_mapping_version", 1,
                "document_versions", List.of(values("document_version_id", version, "logical_document_id", doc,
                        "lifecycle_state", "published", "published_at", UTC, "effective_from", UTC,
                        "valid_until_exclusive", null, "withdrawal_event_at", null, "raw_bytes_sha256", rawHash,
                        "canonical_text_sha256", rawHash, "normalization_version", NORMALIZATION)),
                "relations", List.of(), "amendment_scope_refs", List.of(), "claim_inventory_attestations", List.of(),
                "access_scope_bindings", List.of(values("binding_id", binding, "logical_document_id", doc,
                        "access_scope_id", scope, "policy_domain_key", policy, "binding_version", 1, "status", "active")),
                "document_reviews", List.of(values("review_id", review, "document_version_id", version,
                        "reviewed_content_hash", rawHash, "decision", "approved", "reviewer_principal_id", reviewer, "reviewed_at", UTC)),
                "policy_bindings", List.of(values("binding_id", policyBinding, "logical_document_id", doc,
                        "access_scope_id", scope, "policy_domain_key", policy, "policy_version", 1, "policy_hash", policyHash,
                        "acl_hash", aclHash, "status", "active")),
                "principal_mapping_snapshots", List.of(values("principal_mapping_domain_key", mappingDomain,
                        "mapping_version", 1, "mapping_hash", mappingHash))));
        topicBytes = bytes(values("schema_version", TOPIC_SCHEMA, "topic_key", topic, "topic_mapping_version", 1,
                "source_topic_mappings", List.of(values("mapping_id", mapping, "logical_document_id", doc,
                        "document_version_id", version, "mapping_version", 1))));
        entry = values("source_entry_key", mapping, "mapping_id", mapping, "mapping_version", 1,
                "document_version_id", version, "logical_document_id", doc, "raw_bytes_sha256", rawHash,
                "canonical_text_sha256", rawHash, "normalization_version", NORMALIZATION, "captured_source_epoch", 1,
                "access_scope_id", scope, "policy_version", 1, "policy_hash", policyHash, "acl_hash", aclHash,
                "published_at", UTC, "effective_from", UTC, "valid_until_exclusive", null,
                "withdrawal_event_at", null, "relation_scope_refs", List.of());
        entry.put("snapshot_entry_hash", digest(bytes(entry)));
    }

    void load(Connection c) throws SQLException {
        write(c, """
                INSERT INTO experiment_principal (principal_id,principal_key,enabled,created_at,updated_at)
                VALUES (?,?,1,?,?)
                """, reviewer, reviewer, AT, AT);
        write(c, "INSERT INTO principal_membership VALUES (?,?,'ROLE','synthetic')", actor, mappingDomain);
        write(c, """
                INSERT INTO logical_document
                (logical_document_id,namespace,stable_doc_key,category,owner_domain,source_mapping_version,
                 source_mapping_hash,guard_identity,created_at)
                VALUES (?,'l028-synthetic',?,'source',?,1,?,?,?)
                """, doc, doc, policy, digest(sourceBytes), doc, AT);
        write(c, """
                INSERT INTO document_version (document_version_id,logical_document_id,version_label,title,lifecycle_status,
                   creator_principal_id,published_at,effective_from,access_scope_id,raw_bytes_sha256,
                   canonical_text_sha256,normalization_version,raw_storage_key,canonical_storage_key,created_at)
                VALUES (?,?,'1','Synthetic L-028 source','published',?,?,?,?,?,?,?,?,?,?)
                """, version, doc, actor, AT, AT, scope, rawHash, rawHash, NORMALIZATION, "fixture-raw/" + rawHash,
                "fixture-canonical/" + rawHash, AT);
        write(c, """
                INSERT INTO document_review (review_id,document_version_id,review_seq,reviewer_principal_id,decision,
                    reviewed_content_hash,raw_bytes_sha256,canonical_text_sha256,normalization_version,reviewed_at,trace_id)
                VALUES (?,?,1,?,'approved',?,?,?,?,?,?)
                """, review, version, reviewer, rawHash, rawHash, rawHash, NORMALIZATION, AT, prefix);
        write(c, "UPDATE document_version SET current_review_id=? WHERE document_version_id=?", review, version);
        write(c, """
                INSERT INTO access_scope_binding (binding_id,logical_document_id,access_scope_id,policy_domain_key,
                  binding_version,status,created_at,changed_at) VALUES (?,?,?,?,1,'active',?,?)
                """, binding, doc, scope, policy, AT, AT);
        write(c, """
                INSERT INTO acl_version (acl_version_id,logical_document_id,access_scope_id,policy_domain_key,acl_version,
                   acl_hash,acl_snapshot_jcs_bytes,policy_version,policy_hash,created_at) VALUES (?,?,?,?,1,?,?,1,?,?)
                """, acl, doc, scope, policy, digest(aclBytes), aclBytes, digest(policyBytes), AT);
        write(c, """
                INSERT INTO policy_binding (binding_id,access_binding_id,logical_document_id,access_scope_id,
                   policy_domain_key,acl_version_id,policy_version,policy_hash,acl_hash,status)
                VALUES (?,?,?,?,?,?,1,?,?,'active')
                """, policyBinding, binding, doc, scope, policy, acl, digest(policyBytes), digest(aclBytes));
        write(c, "INSERT INTO principal_mapping_dependency VALUES (?,?,1,?,?,?)",
                mappingDomain, doc, digest(mappingBytes), AT, AT);
        write(c, "INSERT INTO source_mapping_manifest_snapshot VALUES (?,1,?,?,?,?)",
                doc, SOURCE_SCHEMA, digest(sourceBytes), sourceBytes, AT);
        write(c, "INSERT INTO topic_mapping_manifest VALUES (?,1,?,?)", topic, digest(topicBytes), AT);
        write(c, "INSERT INTO topic_mapping_manifest_snapshot VALUES (?,1,?,?,?,?)",
                topic, TOPIC_SCHEMA, digest(topicBytes), topicBytes, AT);
        write(c, """
                INSERT INTO source_topic_mapping (mapping_id,topic_key,logical_document_id,document_version_id,
                    mapping_version,member_state,created_at,changed_at) VALUES (?,?,?,?,1,'active',?,?)
                """, mapping, topic, doc, version, AT, AT);
        write(c, "INSERT INTO source_topic_mapping_version VALUES (?,1,?,?,?,?)", mapping, topic, doc, version, AT);
    }

    byte[] buildBytes(String build) {
        return bytes(values("schema_version", BUILD_SCHEMA, "build_id", build, "topic_key", topic,
                "topic_mapping_snapshot", values("topic_key", topic, "topic_mapping_version", 1, "topic_mapping_hash", digest(topicBytes)),
                "source_mapping_snapshots", List.of(values("logical_document_id", doc, "source_mapping_version", 1,
                        "source_mapping_hash", digest(sourceBytes))), "sources", List.of(entry)));
    }

    void installBuildSnapshot(Connection c, String build, String index, String artifactHash, String indexHash) throws SQLException {
        byte[] root = buildBytes(build);
        write(c, "INSERT INTO build_source_snapshot VALUES (?,?,?,1,?,?,?,?)",
                build, BUILD_SCHEMA, topic, digest(topicBytes), digest(root), root, AT);
        write(c, "INSERT INTO build_snapshot_source_version VALUES (?,?,1,?)", build, doc, digest(sourceBytes));
        write(c, """
                INSERT INTO build_source_snapshot_entry
                 (build_id,topic_key,mapping_id,mapping_version,source_entry_key,logical_document_id,document_version_id,
                 raw_bytes_sha256,canonical_text_sha256,normalization_version,captured_source_epoch,access_scope_id,
                 policy_version,policy_hash,acl_hash,published_at,effective_from,relation_scope_refs_jcs,snapshot_entry_hash)
                VALUES (?,?,?,1,?,?,?,?,?,?,1,?,1,?,?,?,?,?,?)
                """, build, topic, mapping, mapping, doc, version, rawHash, rawHash, NORMALIZATION, scope,
                digest(policyBytes), digest(aclBytes), AT, AT, bytes(List.of()), entry.get("snapshot_entry_hash"));
        write(c, "INSERT INTO build_source_ref VALUES (?,?,1,?,?,?,?,'derived')", build, mapping, mapping, doc, version, topic);
        String validation = build + "-validation";
        String approval = build + "-review";
        write(c, """
                INSERT INTO wiki_build_validation_event (validation_event_id,build_id,output_hash,validation_seq,
                  build_source_snapshot_hash,result,result_hash,validator_principal_id,validated_at)
                VALUES (?,?,?,1,?,'valid',?,?,?)
                """, validation, build, artifactHash, digest(root), digest(bytes(values("result", "valid"))), reviewer, AT);
        write(c, """
                INSERT INTO wiki_build_review_event (review_event_id,build_id,output_hash,validation_event_id,
                  reviewer_principal_id,decision,review_note_hash,reviewed_at) VALUES (?,?,?,?,?,'approved',?,?)
                """, approval, build, artifactHash, validation, reviewer, digest(bytes(values("decision", "approved"))), AT);
        write(c, """
                UPDATE wiki_build SET current_validation_event_id=?,current_review_event_id=?,
                    candidate_index_generation_id=?,candidate_index_hash=? WHERE build_id=?
                """, validation, approval, index, indexHash, build);
    }

    record RowLock(LockPlan.Key key, String table, String where, List<String> parameters) {
        void require(Connection c, boolean locking) throws SQLException {
            assertNotNull(query(c, "SELECT 1 FROM " + table + " WHERE " + where + (locking ? " FOR SHARE" : ""),
                    row -> row.getInt(1), parameters.toArray()), table + " " + parameters);
        }
    }

    List<RowLock> locks(List<String> builds) {
        var rows = new java.util.ArrayList<>(List.of(
                single(LOGICAL_DOCUMENT, doc, "logical_document", "logical_document_id"),
                single(DOCUMENT_VERSION, version, "document_version", "document_version_id"),
                single(ACCESS_SCOPE_BINDING, binding, "access_scope_binding", "binding_id"),
                single(ACL_VERSION, acl, "acl_version", "acl_version_id"),
                new RowLock(LockPlan.Key.composite(POLICY_VERSION, policy, "1"), "policy_version",
                        "policy_domain_key=? AND policy_version=?", List.of(policy, "1")),
                new RowLock(LockPlan.Key.composite(POLICY_DEFINITION, policy, "1"), "policy_definition",
                        "policy_domain_key=? AND policy_version=?", List.of(policy, "1")),
                single(DOCUMENT_REVIEW, review, "document_review", "review_id"),
                single(TOPIC_MAPPING_MANIFEST, topic, "topic_mapping_manifest", "topic_key"),
                single(SOURCE_TOPIC_MAPPING, mapping, "source_topic_mapping", "mapping_id"),
                new RowLock(LockPlan.Key.composite(PRINCIPAL_MAPPING_DEPENDENCY, mappingDomain, doc),
                        "principal_mapping_dependency", "principal_mapping_domain_key=? AND logical_document_id=?",
                        List.of(mappingDomain, doc))));
        for (String build : builds) {
            rows.add(single(BUILD_SOURCE_SNAPSHOT, build, "build_source_snapshot", "build_id"));
            rows.add(new RowLock(LockPlan.Key.composite(BUILD_SOURCE_SNAPSHOT_ENTRY, build, mapping),
                    "build_source_snapshot_entry", "build_id=? AND mapping_id=?", List.of(build, mapping)));
            rows.add(new RowLock(LockPlan.Key.composite(BUILD_SOURCE_REF, build, mapping),
                    "build_source_ref", "build_id=? AND mapping_id=?", List.of(build, mapping)));
        }
        return rows;
    }

    void verify(Connection c, List<String> builds) throws SQLException {
        assertArrayEquals(sourceBytes, query(c, """
                SELECT manifest_jcs_bytes FROM source_mapping_manifest_snapshot WHERE logical_document_id=?
                AND source_mapping_version=1 AND source_mapping_hash=? FOR SHARE
                """, row -> row.getBytes(1), doc, digest(sourceBytes)));
        assertArrayEquals(topicBytes, query(c, """
                SELECT manifest_jcs_bytes FROM topic_mapping_manifest_snapshot WHERE topic_key=?
                AND topic_mapping_version=1 AND topic_mapping_hash=? FOR SHARE
                """, row -> row.getBytes(1), topic, digest(topicBytes)));
        for (String build : builds) {
            byte[] expected = buildBytes(build);
            assertArrayEquals(expected, query(c, """
                    SELECT manifest_jcs_bytes FROM build_source_snapshot WHERE build_id=?
                    AND build_source_snapshot_hash=? FOR SHARE
                    """, row -> row.getBytes(1), build, digest(expected)));
            assertEquals(mapping, query(c, """
                    SELECT mapping_id FROM build_source_snapshot_entry WHERE build_id=?
                    AND snapshot_entry_hash=? AND document_version_id=? FOR SHARE
                    """, row -> row.getString(1), build, entry.get("snapshot_entry_hash"), version));
            assertEquals(mapping, query(c, """
                    SELECT mapping_id FROM build_source_ref WHERE build_id=? AND document_version_id=? AND topic_key=? FOR SHARE
                    """, row -> row.getString(1), build, version, topic));
        }
    }

    private static RowLock single(LockPlan.Entity kind, String value, String table, String column) {
        return new RowLock(LockPlan.Key.single(kind, value), table, column + "=?", List.of(value));
    }

    private static Map<String, Object> values(Object... pairs) {
        var value = new LinkedHashMap<String, Object>();
        for (int i = 0; i < pairs.length; i += 2) value.put((String) pairs[i], pairs[i + 1]);
        return value;
    }

    static byte[] bytes(Object value) {
        try {
            return JSON.writeValueAsBytes(value);
        } catch (java.io.IOException failure) {
            throw new IllegalArgumentException("Could not encode synthetic source fixture", failure);
        }
    }

    static String digest(byte[] bytes) { return ContentSha256.digest(bytes); }

    private static void write(Connection c, String statement, Object... args) throws SQLException {
        assertEquals(1, update(c, statement, args));
    }
}
