package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.persistence.LabVerifiedConnections;
import com.oaknowledgelab.backend.persistence.LockPlan;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.oaknowledgelab.backend.persistence.LockPlan.Entity.POLICY_GUARD;
import static com.oaknowledgelab.backend.persistence.LockPlan.Entity.PRINCIPAL_MAPPING_GUARD;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.Decision;

/** Transaction and Guard coordination for A-03.1. No authority schema or HTTP entry point is installed. */
final class JdbcReadOnlyAuthority {
    private static final int MAX_ATTEMPTS = 3;
    private static final String POLICY_SQL = """
            SELECT policy_version, policy_hash
            FROM policy_guard WHERE policy_domain_key = ? FOR SHARE
            """;
    private static final String MAPPING_SQL = """
            SELECT mapping_version, mapping_hash
            FROM principal_mapping_guard WHERE principal_mapping_domain_key = ? FOR SHARE
            """;

    record Principal(String id) {
        Principal {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Missing trusted principal identity");
        }
    }

    record Guard(LockPlan.Entity type, ReadAuthorization.Revision revision) {
        Guard {
            if (type != POLICY_GUARD && type != PRINCIPAL_MAPPING_GUARD) {
                throw new IllegalArgumentException("Unexpected authority Guard type");
            }
            Objects.requireNonNull(revision);
            if (!revision.valid()) throw new IllegalArgumentException("Invalid authority Guard revision");
        }

        LockPlan.Key key() {
            return LockPlan.Key.single(type, revision.domain());
        }
    }

    record Closure(List<Guard> guards, String bindingIdentity) {
        Closure {
            guards = guards.stream().sorted((a, b) -> LockPlan.ORDER.compare(a.key(), b.key())).toList();
            if (bindingIdentity == null || bindingIdentity.isBlank()) {
                throw new IllegalArgumentException("Missing complete authority closure identity");
            }
        }
    }

    /**
     * Trusted persistence adapter. Discovery only plans locks. The current read must check the full binding,
     * parent and dependency identities and use current reads on the same connection before evaluating.
     * A missing or stale profile must fail closed. A returned decision describes the guarded read at that
     * instant. A later response with protected content requires its own authoritative revalidation.
     */
    interface AuthorityRows {
        Closure discover(Connection connection, Principal principal, String document) throws SQLException;

        Current current(Connection connection, Principal principal, String document,
                        Map<LockPlan.Key, ReadAuthorization.Revision> locked) throws SQLException;
    }

    record Current(Closure closure, ReadAuthorization.Snapshot snapshot) {}

    private final LabVerifiedConnections connections;
    private final AuthorityRows authority;

    JdbcReadOnlyAuthority(LabVerifiedConnections connections, AuthorityRows authority) {
        this.connections = Objects.requireNonNull(connections);
        this.authority = Objects.requireNonNull(authority);
    }

    Decision evaluate(Principal principal, String document, String capability, boolean body) {
        if (principal == null) return Decision.PRINCIPAL_REQUIRED;
        if (document == null || document.isBlank()) return Decision.NOT_VISIBLE;
        var request = new ReadAuthorization.Request(principal.id(), document, capability, body);
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            try (Connection connection = connections.open()) {
                connection.setReadOnly(true);
                connection.setAutoCommit(false);
                try {
                    Closure planned = authority.discover(connection, principal, document);
                    if (planned == null) return Decision.AUTHORITY_UNAVAILABLE;
                    Map<LockPlan.Key, ReadAuthorization.Revision> locked = acquire(connection, planned);
                    if (locked == null) continue;
                    Current current = authority.current(connection, principal, document, locked);
                    if (current == null || !planned.equals(current.closure())) continue;
                    if (current.snapshot() == null) return Decision.AUTHORITY_UNAVAILABLE;
                    if (!matches(locked, POLICY_GUARD, current.snapshot().policyGuard())
                            || !matches(locked, PRINCIPAL_MAPPING_GUARD, current.snapshot().mappingGuard())) {
                        return Decision.AUTHORITY_UNAVAILABLE;
                    }
                    return ReadAuthorization.evaluate(request, current.snapshot());
                } finally {
                    connection.rollback();
                }
            } catch (SQLException | RuntimeException unavailable) {
                return Decision.AUTHORITY_UNAVAILABLE;
            }
        }
        return Decision.AUTHORITY_UNAVAILABLE;
    }

    private static boolean matches(Map<LockPlan.Key, ReadAuthorization.Revision> locked,
                                   LockPlan.Entity type, ReadAuthorization.Revision revision) {
        return revision != null && revision.valid()
                && revision.equals(locked.get(LockPlan.Key.single(type, revision.domain())));
    }

    private static Map<LockPlan.Key, ReadAuthorization.Revision> acquire(Connection connection, Closure closure)
            throws SQLException {
        var revisions = new HashMap<LockPlan.Key, ReadAuthorization.Revision>();
        for (Guard guard : closure.guards()) {
            if (revisions.putIfAbsent(guard.key(), guard.revision()) != null) return null;
        }
        if (revisions.keySet().stream().noneMatch(key -> key.entity() == POLICY_GUARD)
                || revisions.keySet().stream().noneMatch(key -> key.entity() == PRINCIPAL_MAPPING_GUARD)) return null;
        for (var key : LockPlan.sorted(revisions.keySet())) {
            var expected = revisions.get(key);
            String sql = key.entity() == POLICY_GUARD ? POLICY_SQL : MAPPING_SQL;
            try (var statement = connection.prepareStatement(sql)) {
                statement.setString(1, expected.domain());
                try (var row = statement.executeQuery()) {
                    if (!row.next() || row.getLong(1) != expected.version()
                            || !expected.hash().equals(row.getString(2)) || row.next()) return null;
                }
            }
        }
        return Map.copyOf(revisions);
    }
}
