package com.oaknowledgelab.backend.content;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.*;
import static org.junit.jupiter.api.Assertions.*;

class PolicyAclSnapshotDecoderTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final PolicyAclSnapshotDecoder FIXTURE =
            new PolicyAclSnapshotDecoder(CapabilityProfile.A031_ISOLATED_FIXTURE_4);
    private static final Path VECTORS = Path.of("..", "experiments", "evidence",
            "p02a-a031-l035-contract-freeze", "a031-l035-golden-vectors.json");

    @Test
    void frozenPositiveVectorsMatchBytesAndDigest() throws Exception {
        var vectors = JSON.readTree(VECTORS.toFile()).get("positive_vectors");
        assertEquals(6, vectors.size());
        for (JsonNode vector : vectors) {
            var raw = bytes(vector.get("canonical_json").asText());
            var tree = JSON.readTree(raw);
            String hash = vector.get("expected_sha256").asText();
            assertEquals(vector.get("canonical_utf8_byte_length").asInt(), raw.length);
            assertEquals(vector.get("canonical_utf8_hex").asText(), HexFormat.of().formatHex(raw));
            assertEquals(hash, ContentSha256.digest(raw));
            if (POLICY_SCHEMA.equals(vector.get("schema_version").asText())) {
                var identity = new PolicyIdentity(tree.get("policy_domain_key").asText(),
                        tree.get("policy_version").asLong(), hash);
                assertEquals(identity, FIXTURE.decodePolicy(raw, POLICY_SCHEMA, identity).identity());
            } else {
                var expected = aclFixture(tree);
                assertEquals(expected, FIXTURE.decodeAcl(raw, hash, expected));
                var wrongScope = new Acl(new AclIdentity("different-scope", expected.identity().version(),
                        expected.identity().aclId(), expected.identity().documentId(), expected.identity().policy()),
                        expected.metadata(), expected.body(), expected.scope());
                assertEquals(AuthorityError.IDENTITY_MISMATCH, assertThrows(AuthorityRejected.class,
                        () -> FIXTURE.decodeAcl(raw, hash, wrongScope)).error());
                var extraMember = new LinkedHashSet<>(expected.scope().roles().members());
                extraMember.add("extra-fixture-role");
                var driftedScope = new Rule(new Dimension(expected.scope().roles().mode(), extraMember),
                        expected.scope().departments());
                assertEquals(AuthorityError.IDENTITY_MISMATCH, assertThrows(AuthorityRejected.class,
                        () -> FIXTURE.decodeAcl(raw, hash, new Acl(expected.identity(), expected.metadata(),
                                expected.body(), driftedScope))).error());
            }
            trace(Map.of("id", vector.get("vector_id").asText(), "sha256", ContentSha256.digest(raw),
                    "canonicalHex", HexFormat.of().formatHex(raw)));
        }
    }

    @Test
    void frozenNegativeVectorsMatchFirstFailureLayer() throws Exception {
        var vectors = JSON.readTree(VECTORS.toFile()).get("negative_vectors");
        assertEquals(18, vectors.size());
        for (JsonNode vector : vectors) {
            String id = vector.get("vector_id").asText();
            var raw = bytes(vector.get("raw_input_json").asText());
            String hash = vector.get("raw_input_sha256").asText();
            assertEquals(vector.get("raw_input_utf8_hex").asText(), HexFormat.of().formatHex(raw), id);
            assertEquals(hash, ContentSha256.digest(raw), id);
            org.junit.jupiter.api.function.Executable decode = () -> {
                if (POLICY_SCHEMA.equals(vector.get("schema_version").asText())) {
                    FIXTURE.decodePolicy(raw, POLICY_SCHEMA, new PolicyIdentity("fixture", 1, hash));
                } else {
                    FIXTURE.decodeAcl(raw, hash, null);
                }
            };
            String rejection;
            if ("WP05_STRICT_PREVALIDATOR".equals(vector.get("rejection_layer").asText())) {
                rejection = assertThrows(StrictJsonPrevalidator.Rejected.class, decode, id).category().name();
                assertEquals(vector.get("wp05_prevalidator_category").asText(), rejection, id);
            } else {
                rejection = assertThrows(AuthorityRejected.class, decode, id).error().name();
                assertEquals(vector.get("outer_authority_code").asText(), rejection, id);
            }
            trace(Map.of("id", id, "reject", rejection));
        }
    }

    @Test
    void authorityDigestPrecedesParsingAndProfilesStaySeparate() {
        var raw = bytes("{");
        assertEquals(AuthorityError.POLICY_HASH_MISMATCH, assertThrows(AuthorityRejected.class,
                () -> FIXTURE.decodePolicy(raw, POLICY_SCHEMA, new PolicyIdentity("fixture", 1, "0".repeat(64)))).error());
        assertEquals(AuthorityError.ACL_HASH_MISMATCH, assertThrows(AuthorityRejected.class,
                () -> FIXTURE.decodeAcl(raw, "0".repeat(64), null)).error());
        assertFalse(CapabilityProfile.PRODUCTION_FROZEN_22.permits("fixture:op:read-body"));
        assertFalse(CapabilityProfile.A031_ISOLATED_FIXTURE_4.permits("lab:document:read-content"));
    }

    @Test
    void productionProfileAcceptsEveryFrozenCapabilityAndRejectsFixtureMembers() throws Exception {
        var file = VECTORS.resolveSibling("a031-l035-capability-whitelists.json");
        var profile = JSON.readTree(file.toFile()).get("profiles").get("PRODUCTION_FROZEN_22");
        var allowed = new TreeSet<String>();
        for (String field : Set.of("content_read_gate", "api_operation_capabilities")) {
            profile.get(field).forEach(value -> allowed.add(value.asText()));
        }
        assertEquals(22, allowed.size());
        var decoded = decodeRules(new PolicyAclSnapshotDecoder(CapabilityProfile.PRODUCTION_FROZEN_22), allowed);
        assertEquals(allowed, decoded.operations().keySet());
        assertThrows(StrictJsonPrevalidator.Rejected.class, () -> decodeRules(FIXTURE, allowed));
        allowed.add("fixture:op:read-body");
        assertThrows(StrictJsonPrevalidator.Rejected.class,
                () -> decodeRules(new PolicyAclSnapshotDecoder(CapabilityProfile.PRODUCTION_FROZEN_22), allowed));
    }

    @Test
    void combinedErrorsRespectDeclaredFieldAndOuterAuthorityOrder() {
        byte[] input = bytes("""
                {"operations":[null],"policy_domain_key":"fixture","policy_version":1.5,
                 "schema_version":"policy-definition-jcs-v1"}
                """);
        var bound = new PolicyIdentity("fixture", 1, ContentSha256.digest(input));
        assertEquals(StrictJsonPrevalidator.Category.INTEGER_NOT_EXACT,
                assertThrows(StrictJsonPrevalidator.Rejected.class,
                        () -> FIXTURE.decodePolicy(input, POLICY_SCHEMA, bound)).category());
        input[0] = '[';
        assertEquals(AuthorityError.POLICY_HASH_MISMATCH,
                assertThrows(AuthorityRejected.class, () -> FIXTURE.decodePolicy(input, POLICY_SCHEMA, bound)).error());
    }

    private static Policy decodeRules(PolicyAclSnapshotDecoder decoder, Set<String> capabilities) {
        String operations = String.join(",", capabilities.stream().map(capability ->
                "{\"capability\":\"" + capability + "\",\"department_allow_set\":[],"
                        + "\"department_mode\":\"UNRESTRICTED\",\"role_allow_set\":[],"
                        + "\"role_mode\":\"UNRESTRICTED\"}").toList());
        byte[] raw = bytes("{\"operations\":[" + operations + "],\"policy_domain_key\":\"fixture\","
                + "\"policy_version\":1,\"schema_version\":\"policy-definition-jcs-v1\"}");
        return decoder.decodePolicy(raw, POLICY_SCHEMA, new PolicyIdentity("fixture", 1, ContentSha256.digest(raw)));
    }

    private static void trace(Map<String, String> result) throws Exception {
        if (Boolean.getBoolean("l033.acceptance")) {
            System.out.println("L037_VECTOR " + JSON.writeValueAsString(result));
        }
    }

    private static Acl aclFixture(JsonNode tree) {
        var policy = new PolicyIdentity(tree.get("policy_domain_key").asText(),
                tree.get("policy_version").asLong(), tree.get("policy_hash").asText());
        var identity = new AclIdentity(tree.get("access_scope_id").asText(), tree.get("acl_version").asLong(),
                tree.get("acl_version_id").asText(), tree.get("logical_document_id").asText(), policy);
        return new Acl(identity, Visibility.valueOf(tree.get("metadata_visibility").asText()),
                Visibility.valueOf(tree.get("body_visibility").asText()), new Rule(fixtureDimension(tree, "role"),
                fixtureDimension(tree, "department")));
    }

    private static Dimension fixtureDimension(JsonNode tree, String name) {
        var members = new LinkedHashSet<String>();
        tree.get(name + "_allow_set").forEach(value -> members.add(value.asText()));
        return new Dimension(Mode.valueOf(tree.get(name + "_mode").asText()), members);
    }

    private static byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
