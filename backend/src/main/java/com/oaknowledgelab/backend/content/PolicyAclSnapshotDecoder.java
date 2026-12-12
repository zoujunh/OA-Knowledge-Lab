package com.oaknowledgelab.backend.content;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.oaknowledgelab.backend.content.StrictJsonPrevalidator.*;

/** L-035 persisted PolicyDefinition and single-document ACL contracts. */
public final class PolicyAclSnapshotDecoder {
    public static final String POLICY_SCHEMA = "policy-definition-jcs-v1";
    public static final String ACL_SCHEMA = "acl-snapshot-jcs-v1";
    private static final String CONTRACT = "dabf6ad632089ddd0a9d443e12ed8774bf3a595a";

    public enum CapabilityProfile {
        PRODUCTION_FROZEN_22("lab:document:read-content", Set.of(
                "lab:document:import", "lab:document:version:create", "document_withdrawer",
                "lab:wiki:build", "lab:wiki:validate", "lab:wiki:review", "lab:wiki:publish",
                "lab:search:execute", "lab:evidence:read", "lab:qa:execute", "lab:experiment:run:create",
                "lab:experiment:query:record", "lab:experiment:run:read", "lab:document:read-metadata",
                "document_reviewer", "document_publisher", "evaluator", "lab:claim-inventory:create",
                "lab:claim-inventory:attest", "lab:amendment-scope:submit", "lab:amendment-scope:review")),
        A031_ISOLATED_FIXTURE_4("fixture:op:read-content", Set.of(
                "fixture:op:read-body", "fixture:op:read-metadata", "fixture:op:restricted-action"));

        private final String readContent;
        private final Set<String> operations;

        CapabilityProfile(String readContent, Set<String> operations) {
            this.readContent = readContent;
            this.operations = operations;
        }

        public String readContent() { return readContent; }
        public boolean permits(String capability) {
            return capability != null && (readContent.equals(capability) || operations.contains(capability));
        }
    }

    public enum Mode { ALLOW_SET, UNRESTRICTED }
    public enum Visibility { ALLOW, DENY }
    public enum AuthorityError { POLICY_HASH_MISMATCH, ACL_HASH_MISMATCH, NON_CANONICAL_JCS, IDENTITY_MISMATCH }

    public static final class AuthorityRejected extends IllegalArgumentException {
        private final AuthorityError error;

        AuthorityRejected(AuthorityError error) {
            super(error.name());
            this.error = error;
        }

        public AuthorityError error() { return error; }
    }

    public record Dimension(Mode mode, Set<String> members) {
        public Dimension { members = Set.copyOf(members); }
    }
    public record Rule(Dimension roles, Dimension departments) {}
    public record PolicyIdentity(String domain, long version, String hash) {}
    public record Policy(PolicyIdentity identity, Map<String, Rule> operations, CapabilityProfile profile) {
        public Policy { operations = Map.copyOf(operations); }
    }
    public record AclIdentity(String scopeId, long version, String aclId, String documentId, PolicyIdentity policy) {}
    public record Acl(AclIdentity identity, Visibility metadata, Visibility body, Rule scope) {}

    private final CapabilityProfile capabilities;
    private final StrictJsonPrevalidator policyValidator;
    private final StrictJsonPrevalidator aclValidator;

    public PolicyAclSnapshotDecoder(CapabilityProfile capabilities) {
        this.capabilities = Objects.requireNonNull(capabilities);
        this.policyValidator = validator(POLICY_SCHEMA, capabilities.name());
        this.aclValidator = validator(ACL_SCHEMA, "single-document");
    }

    /** expected identity comes from the joined, current policy rows, including the stored byte digest. */
    public Policy decodePolicy(byte[] raw, String storedSchema, PolicyIdentity expected) {
        var validated = verified(raw, expected.hash(), policyValidator, AuthorityError.POLICY_HASH_MISMATCH);
        var policy = policy(validated.root(), validated.inputSha256());
        if (!POLICY_SCHEMA.equals(storedSchema) || !expected.equals(policy.identity())) {
            throw new AuthorityRejected(AuthorityError.IDENTITY_MISMATCH);
        }
        return policy;
    }

    /** expected contains the scalar identity and both complete member sets read from current relation rows. */
    public Acl decodeAcl(byte[] raw, String storedHash, Acl expected) {
        var validated = verified(raw, storedHash, aclValidator, AuthorityError.ACL_HASH_MISMATCH);
        var acl = acl(validated.root());
        if (!acl.equals(expected)) throw new AuthorityRejected(AuthorityError.IDENTITY_MISMATCH);
        return acl;
    }

    private StrictJsonPrevalidator validator(String schema, String configuration) {
        return new StrictJsonPrevalidator(new Profile() {
            private final ProfileIdentity id = new ProfileIdentity(schema, "1",
                    ContentSha256.digest(utf8(CONTRACT + "/" + configuration + "/" + LAB_LIMITS)));

            @Override public ProfileIdentity identity() { return id; }

            @Override public void validate(Value value) {
                if (POLICY_SCHEMA.equals(schema)) policy(value, null);
                else acl(value);
            }
        }, LAB_LIMITS);
    }

    private static ValidatedJson verified(byte[] supplied, String storedHash, StrictJsonPrevalidator validator,
                                          AuthorityError badHash) {
        if (supplied == null) throw new AuthorityRejected(badHash);
        // Hold one input identity through both the authority digest and the WP-05 validation.
        byte[] raw = supplied.clone();
        if (!ContentSha256.digest(raw).equals(storedHash)) throw new AuthorityRejected(badHash);
        var json = validator.validate(raw);
        if (!Arrays.equals(raw, JcsCanonicalizer.canonicalize(json))) {
            throw new AuthorityRejected(AuthorityError.NON_CANONICAL_JCS);
        }
        return json;
    }

    private Policy policy(Value value, String hash) {
        var root = fields(value, "schema_version", "policy_domain_key", "policy_version", "operations");
        require(POLICY_SCHEMA.equals(text(root, "schema_version")));
        var identity = new PolicyIdentity(text(root, "policy_domain_key"), integer(root, "policy_version"), hash);
        var operations = new LinkedHashMap<String, Rule>();
        String previous = null;
        for (Value member : array(root, "operations")) {
            var row = fields(member, "capability", "role_mode", "role_allow_set",
                    "department_mode", "department_allow_set");
            String capability = text(row, "capability");
            require(capabilities.permits(capability));
            strictlyAfter(previous, capability);
            operations.put(capability, new Rule(dimension(row, "role", false), dimension(row, "department", false)));
            previous = capability;
        }
        return new Policy(identity, operations, capabilities);
    }

    private static Acl acl(Value value) {
        var row = fields(value, "access_scope_id", "acl_version", "acl_version_id", "body_visibility",
                "department_allow_set", "department_mode", "logical_document_id", "metadata_visibility",
                "policy_domain_key", "policy_hash", "policy_version", "role_allow_set", "role_mode", "schema_version");
        String scope = text(row, "access_scope_id");
        long version = integer(row, "acl_version");
        String aclId = text(row, "acl_version_id");
        Visibility body = literal(row, "body_visibility", Visibility.class);
        Dimension departments = dimension(row, "department", true);
        String document = text(row, "logical_document_id");
        Visibility metadata = literal(row, "metadata_visibility", Visibility.class);
        String domain = text(row, "policy_domain_key");
        String hash = text(row, "policy_hash");
        require(hash.matches("[0-9a-f]{64}"));
        long policyVersion = integer(row, "policy_version");
        Dimension roles = dimension(row, "role", true);
        require(ACL_SCHEMA.equals(text(row, "schema_version")));
        return new Acl(new AclIdentity(scope, version, aclId, document, new PolicyIdentity(domain, policyVersion, hash)),
                metadata, body, new Rule(roles, departments));
    }

    private static Dimension dimension(Map<String, Value> row, String name, boolean listFirst) {
        Mode mode = listFirst ? null : literal(row, name + "_mode", Mode.class);
        var members = new LinkedHashSet<String>();
        String previous = null;
        for (Value value : array(row, name + "_allow_set")) {
            String member = text(value);
            strictlyAfter(previous, member);
            members.add(member);
            previous = member;
        }
        if (listFirst) mode = literal(row, name + "_mode", Mode.class);
        require(mode != Mode.UNRESTRICTED || members.isEmpty());
        return new Dimension(mode, members);
    }

    private static Map<String, Value> fields(Value value, String... names) {
        if (!(value instanceof ObjectValue object) || !object.members().keySet().equals(Set.of(names))) {
            throw new Rejected(Category.SCHEMA_INVALID);
        }
        return object.members();
    }

    private static List<Value> array(Map<String, Value> object, String field) {
        if (!(object.get(field) instanceof ArrayValue value)) throw new Rejected(Category.SCHEMA_INVALID);
        return value.elements();
    }

    private static long integer(Map<String, Value> object, String field) {
        if (!(object.get(field) instanceof NumberValue value)) throw new Rejected(Category.SCHEMA_INVALID);
        return value.safeInteger(1, 9_007_199_254_740_991L);
    }

    private static String text(Map<String, Value> object, String field) {
        return text(object.get(field));
    }

    private static String text(Value value) {
        if (!(value instanceof TextValue text)) throw new Rejected(Category.SCHEMA_INVALID);
        String result = text.text();
        int length = result.codePointCount(0, result.length());
        require(length >= 1 && length <= 128);
        return result;
    }

    private static <E extends Enum<E>> E literal(Map<String, Value> row, String field, Class<E> kind) {
        try {
            return Enum.valueOf(kind, text(row, field));
        } catch (IllegalArgumentException invalid) {
            throw new Rejected(Category.SCHEMA_INVALID);
        }
    }

    private static void strictlyAfter(String previous, String next) {
        require(previous == null || Arrays.compareUnsigned(utf8(previous), utf8(next)) < 0);
    }

    private static byte[] utf8(String value) { return value.getBytes(StandardCharsets.UTF_8); }

    private static void require(boolean condition) {
        if (!condition) throw new Rejected(Category.SCHEMA_INVALID);
    }
}
