package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder;
import com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.*;
import com.oaknowledgelab.backend.persistence.LabPooledConnections;
import com.oaknowledgelab.backend.persistence.LockPlan;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

import static com.oaknowledgelab.backend.persistence.LockPlan.Entity.*;
import static com.oaknowledgelab.backend.readiness.JdbcReadOnlyAuthority.*;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.Decision;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.Revision;

/** L-038 option C. Discovery values select keys only. Never authorize from a verifier snapshot. */
final class PhysicalAuthorityRows implements AuthorityRows {
    private final LabPooledConnections verifier;
    private final PolicyAclSnapshotDecoder decoder;
    private final Trace trace;

    PhysicalAuthorityRows(LabPooledConnections verifier, CapabilityProfile profile, Trace trace) {
        this.verifier = verifier;
        this.decoder = new PolicyAclSnapshotDecoder(profile);
        this.trace = trace;
    }

    static final class Absent extends SQLException {
        final Decision decision;
        Absent(Decision decision) { this.decision = decision; }
    }

    record Member(String dimension, String key) implements Comparable<Member> {
        // The omitted leading PK fields are identical within either collection.
        @Override public int compareTo(Member other) {
            int d = part(dimension, other.dimension);
            return d != 0 ? d : part(key, other.key);
        }
        private static int part(String a, String b) {
            byte[] x = a.getBytes(StandardCharsets.UTF_8), y = b.getBytes(StandardCharsets.UTF_8);
            return x.length == y.length ? Arrays.compareUnsigned(x, y) : Integer.compare(x.length, y.length);
        }
    }

    record Links(String domain, String mapping, String access, String scope, String binding,
                 String acl, long bindingVersion, List<Member> members) {}
    record Plan(Links links, List<Member> memberships) {}

    private record Row(Map<String, String> fields, byte[] bytes) {
        String get(String key) { return Objects.requireNonNull(fields.get(key)); }
        long number(String key) { return Long.parseLong(get(key)); }
        void expect(String key, String expected) throws SQLException {
            if (!get(key).equals(expected)) throw new SQLException("Inconsistent authority column " + key);
        }
        Revision revision(boolean policy) {
            return policy ? new Revision(get("policy_domain_key"), number("policy_version"), get("policy_hash"))
                    : new Revision(get("principal_mapping_domain_key"), number("mapping_version"), get("mapping_hash"));
        }
    }

    private List<Row> query(Connection c, String sql, String... params) throws SQLException {
        var result = new ArrayList<Row>();
        try (var s = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) s.setString(i + 1, params[i]);
            try (var r = s.executeQuery()) {
                var meta = r.getMetaData();
                while (r.next()) {
                    var fields = new HashMap<String, String>();
                    byte[] bytes = null;
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        String name = meta.getColumnLabel(i);
                        if (name.endsWith("_jcs_bytes")) bytes = r.getBytes(i);
                        else fields.put(name, r.getString(i));
                    }
                    result.add(new Row(fields, bytes));
                }
            }
        }
        trace.event(sql + " " + Arrays.toString(params) + " rows=" + result.size());
        return result;
    }

    private static Row one(List<Row> rows) throws SQLException {
        if (rows.size() != 1) throw new SQLException("Expected one authority row");
        return rows.get(0);
    }

    private Row lock(Connection c, String table, String predicate, String... keys) throws SQLException {
        // All identifiers and complete primary predicates are fixed at private call sites.
        var rows = query(c, "SELECT * FROM " + table + " FORCE INDEX (PRIMARY) WHERE " + predicate + " FOR SHARE", keys);
        if (rows.isEmpty() && table.equals("experiment_principal")) throw new Absent(Decision.PRINCIPAL_REQUIRED);
        if (rows.isEmpty() && table.equals("logical_document")) throw new Absent(Decision.NOT_VISIBLE);
        return one(rows);
    }

    private List<Member> members(Connection c, String principal, String domain) throws SQLException {
        return sorted(query(c, "SELECT dimension, member_key FROM principal_membership WHERE principal_id=? AND domain_key=?",
                principal, domain));
    }

    private static List<Member> sorted(List<Row> rows) {
        return rows.stream().map(r -> new Member(r.get("dimension"), r.get("member_key"))).sorted().toList();
    }

    private Links links(Connection c, String doc) throws SQLException {
        var deps = query(c, "SELECT principal_mapping_domain_key FROM principal_mapping_dependency WHERE logical_document_id=?", doc);
        var accesses = query(c, "SELECT binding_id,access_scope_id,policy_domain_key,binding_version FROM access_scope_binding WHERE logical_document_id=? AND status='active'", doc);
        var bindings = query(c, "SELECT binding_id,acl_version_id FROM policy_binding WHERE logical_document_id=? AND status='active'", doc);
        if (deps.size() != 1 || accesses.size() != 1 || bindings.size() != 1) return null;
        var access = accesses.get(0);
        String scope = access.get("access_scope_id");
        return new Links(access.get("policy_domain_key"), deps.get(0).get("principal_mapping_domain_key"),
                access.get("binding_id"), scope, bindings.get(0).get("binding_id"), bindings.get(0).get("acl_version_id"), access.number("binding_version"),
                sorted(query(c, "SELECT dimension,member_key FROM access_scope_member WHERE access_scope_id=?", scope)));
    }

    @Override public Closure discover(Connection c, Principal principal, String doc) throws SQLException {
        Links l = links(c, doc);
        if (l == null) return new Closure(List.of(), "incomplete");
        var policy = one(query(c, "SELECT * FROM policy_guard WHERE policy_domain_key=?", l.domain)).revision(true);
        var mapping = one(query(c, "SELECT * FROM principal_mapping_guard WHERE principal_mapping_domain_key=?", l.mapping)).revision(false);
        String version = Long.toString(policy.version());
        var order = List.of(LockPlan.Key.single(POLICY_GUARD, l.domain),
                LockPlan.Key.single(PRINCIPAL_MAPPING_GUARD, l.mapping),
                LockPlan.Key.single(LOGICAL_DOCUMENT, doc), LockPlan.Key.single(ACCESS_SCOPE_BINDING, l.access),
                LockPlan.Key.single(ACL_VERSION, l.acl), LockPlan.Key.composite(POLICY_VERSION, l.domain, version),
                LockPlan.Key.composite(POLICY_DEFINITION, l.domain, version),
                LockPlan.Key.composite(PRINCIPAL_MAPPING_DEPENDENCY, l.mapping, doc));
        if (!order.equals(LockPlan.sorted(order))) throw new SQLException("LockPlan ordering mismatch");
        return new Closure(List.of(new Guard(POLICY_GUARD, policy), new Guard(PRINCIPAL_MAPPING_GUARD, mapping)),
                l.binding, new Plan(l, members(c, principal.id(), l.mapping)));
    }

    private boolean verify(Plan plan, String principal, String doc, boolean v1) throws SQLException {
        try (var c = verifier.open()) {
            begin(c, true);
            try {
                boolean same = v1 ? plan.memberships.equals(members(c, principal, plan.links.mapping))
                        : plan.links.equals(links(c, doc));
                trace.event((v1 ? "V1 " : "V2 ") + same);
                return same;
            } finally {
                c.rollback();
            }
        }
    }

    @Override public Current current(Connection c, Principal principal, String doc,
                                     Map<LockPlan.Key, Revision> locked, Closure closure) throws SQLException {
        String p = principal.id();
        Plan plan = closure.plan();
        if (plan == null) {
            // No complete guard set. Only distinguish absent roots; never authorize this path.
            enabled(c, p);
            lock(c, "logical_document", "logical_document_id=?", doc);
            // Empty-to-complete transition: abandon this attempt before acquiring any earlier key.
            try (var fresh = verifier.open()) {
                begin(fresh, true);
                try {
                    boolean complete = links(fresh, doc) != null;
                    trace.event("V2 incomplete -> complete " + complete);
                    if (complete) return null;
                } finally {
                    fresh.rollback();
                }
            }
            throw new SQLException("Incomplete or ambiguous authority");
        }
        Links l = plan.links;
        Revision policy = locked.get(LockPlan.Key.single(POLICY_GUARD, l.domain));
        Revision mapping = locked.get(LockPlan.Key.single(PRINCIPAL_MAPPING_GUARD, l.mapping));
        var domain = lock(c, "principal_mapping_domain", "principal_mapping_domain_key=?", l.mapping);
        if (!mapping.equals(domain.revision(false))) throw new SQLException("Stale domain");
        enabled(c, p);
        if (!verify(plan, p, doc, true)) return null;
        var memberships = new ArrayList<Row>();
        for (var m : plan.memberships) {
            memberships.add(lock(c, "principal_membership", "principal_id=? AND domain_key=? AND dimension=? AND member_key=?",
                    p, l.mapping, m.dimension, m.key));
        }
        lock(c, "logical_document", "logical_document_id=?", doc).expect("guard_identity", doc);
        if (!verify(plan, p, doc, false)) return null;

        var access = lock(c, "access_scope_binding", "binding_id=?", l.access);
        var scope = lock(c, "access_scope", "access_scope_id=?", l.scope);
        var allowed = new ArrayList<Row>();
        for (var m : l.members) {
            allowed.add(lock(c, "access_scope_member", "access_scope_id=? AND dimension=? AND member_key=?",
                    l.scope, m.dimension, m.key));
        }
        var binding = lock(c, "policy_binding", "binding_id=?", l.binding);
        var acl = lock(c, "acl_version", "acl_version_id=?", l.acl);
        String version = Long.toString(policy.version());
        var pv = lock(c, "policy_version", "policy_domain_key=? AND policy_version=?", l.domain, version);
        var definition = lock(c, "policy_definition", "policy_domain_key=? AND policy_version=?", l.domain, version);
        var dependency = lock(c, "principal_mapping_dependency", "principal_mapping_domain_key=? AND logical_document_id=?", l.mapping, doc);

        if (!mapping.equals(dependency.revision(false))) throw new SQLException("Stale dependency");
        for (Row row : List.of(access, scope, binding, acl)) {
            row.expect("policy_domain_key", l.domain);
            row.expect("access_scope_id", l.scope);
            if (row != scope) row.expect("logical_document_id", doc);
        }
        access.expect("status", "active");
        access.expect("binding_version", Long.toString(l.bindingVersion));
        binding.expect("status", "active");
        binding.expect("access_binding_id", l.access);
        binding.expect("acl_version_id", l.acl);
        binding.expect("acl_hash", acl.get("acl_hash"));
        scope.expect("policy_version", version);
        for (Row row : List.of(binding, acl, pv, definition)) {
            if (!policy.equals(row.revision(true))) throw new SQLException("Stale policy");
        }
        var identity = new PolicyIdentity(l.domain, policy.version(), policy.hash());
        var decoded = decoder.decodePolicy(definition.bytes, definition.get("schema_version"), identity);
        var expected = new Acl(new AclIdentity(l.scope, acl.number("acl_version"), l.acl, doc, identity),
                Visibility.valueOf(scope.get("metadata_visibility")), Visibility.valueOf(scope.get("body_visibility")),
                new Rule(new Dimension(Mode.valueOf(scope.get("role_mode")), values(allowed, "ROLE")),
                        new Dimension(Mode.valueOf(scope.get("department_mode")), values(allowed, "DEPARTMENT"))));
        decoder.decodeAcl(acl.bytes, acl.get("acl_hash"), expected);
        var subject = new ReadAuthorization.Membership(p, mapping, values(memberships, "ROLE"), values(memberships, "DEPARTMENT"));
        var operations = new HashMap<String, ReadAuthorization.Rule>();
        decoded.operations().forEach((k, v) -> operations.put(k, rule(v)));
        var restriction = rule(expected.scope());
        return new Current(closure, new ReadAuthorization.Snapshot(p, true, doc, policy, definition.revision(true),
                mapping, subject, expected.metadata() == Visibility.ALLOW ? restriction : null,
                expected.body() == Visibility.ALLOW ? restriction : null, operations, decoded.profile()), l.acl, acl.get("acl_hash"));
    }

    private void enabled(Connection c, String p) throws SQLException {
        var row = lock(c, "experiment_principal", "principal_id=?", p);
        if (row.number("enabled") != 1) throw new Absent(Decision.PRINCIPAL_REQUIRED);
    }

    private static Set<String> values(List<Row> rows, String dimension) {
        var values = new HashSet<String>();
        for (var row : rows) if (row.get("dimension").equals(dimension)) values.add(row.get("member_key"));
        return values;
    }

    private static ReadAuthorization.Rule rule(Rule r) {
        return new ReadAuthorization.Rule(r.roles().members(), r.roles().mode() == Mode.UNRESTRICTED,
                r.departments().members(), r.departments().mode() == Mode.UNRESTRICTED);
    }
}
