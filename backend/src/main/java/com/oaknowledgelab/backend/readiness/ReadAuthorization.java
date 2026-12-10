package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.CapabilityProfile;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Isolated A-03.1 policy decisions over already verified, current reads. No roles or snapshots are installed. */
public final class ReadAuthorization {
    private ReadAuthorization() {}

    public enum Decision { ALLOW, PRINCIPAL_REQUIRED, NOT_VISIBLE, DENIED, AUTHORITY_UNAVAILABLE }

    public record Failure(int status, String code) {}

    /** WP-03 projection for internal callers. No HTTP entry point is installed. */
    public static Failure failure(Decision decision) {
        return switch (decision) {
            case PRINCIPAL_REQUIRED -> new Failure(401, "PRINCIPAL_REQUIRED");
            case DENIED -> new Failure(403, "ACCESS_DENIED");
            case NOT_VISIBLE -> new Failure(404, "NOT_FOUND_OR_NOT_VISIBLE");
            case AUTHORITY_UNAVAILABLE -> new Failure(503, "DEPENDENCY_UNAVAILABLE");
            case ALLOW -> throw new IllegalArgumentException("An allowed decision has no error projection");
        };
    }

    public record Request(String serverPrincipalId, String resourceId, String operation, boolean readsBody) {}

    public record Revision(String domain, long version, String hash) {
        boolean valid() {
            return present(domain) && version > 0 && version <= 9_007_199_254_740_991L
                    && hash != null && hash.matches("[0-9a-f]{64}");
        }
    }

    public record Membership(String principalId, Revision mapping, Set<String> roles, Set<String> departments) {
        public Membership {
            roles = Set.copyOf(roles);
            departments = Set.copyOf(departments);
        }
    }

    public record Rule(Set<String> roles, boolean unrestrictedRole,
                       Set<String> departments, boolean unrestrictedDepartment) {
        public Rule {
            roles = Set.copyOf(roles);
            departments = Set.copyOf(departments);
        }

        boolean matches(Membership subject) {
            return (unrestrictedRole || roles.stream().anyMatch(subject.roles()::contains))
                    && (unrestrictedDepartment || departments.stream().anyMatch(subject.departments()::contains));
        }
    }

    public record Snapshot(String principalId, boolean enabled, String resourceId,
                           Revision policyGuard, Revision policyDefinition, Revision mappingGuard,
                           Membership domainMembership, Rule metadata, Rule body, Map<String, Rule> operations,
                           CapabilityProfile profile) {
        public Snapshot {
            operations = Map.copyOf(operations);
            Objects.requireNonNull(profile);
        }

        public Snapshot(String principalId, boolean enabled, String resourceId,
                        Revision policyGuard, Revision policyDefinition, Revision mappingGuard,
                        Membership domainMembership, Rule metadata, Rule body, Map<String, Rule> operations) {
            this(principalId, enabled, resourceId, policyGuard, policyDefinition, mappingGuard, domainMembership,
                    metadata, body, operations, CapabilityProfile.PRODUCTION_FROZEN_22);
        }
    }

    public enum Visibility { ALLOW, DENY }

    /** Applies explicit scope visibility before membership and capability checks. */
    static Rule visibleRule(Visibility visibility, Rule scope) {
        return visibility == Visibility.ALLOW ? scope : null;
    }

    /** The caller must authenticate serverPrincipalId and obtain both current shared Guard reads in frozen order. */
    public static Decision evaluate(Request request, Snapshot snapshot) {
        if (request == null || !present(request.serverPrincipalId())) return Decision.PRINCIPAL_REQUIRED;
        if (snapshot == null) return Decision.AUTHORITY_UNAVAILABLE;
        if (!request.serverPrincipalId().equals(snapshot.principalId()) || !snapshot.enabled()) {
            return Decision.PRINCIPAL_REQUIRED;
        }
        if (!present(request.resourceId()) || !request.resourceId().equals(snapshot.resourceId())) {
            return Decision.NOT_VISIBLE;
        }
        if (!sameCurrent(snapshot.policyGuard(), snapshot.policyDefinition())
                || snapshot.domainMembership() == null
                || !request.serverPrincipalId().equals(snapshot.domainMembership().principalId())
                || !sameCurrent(snapshot.mappingGuard(), snapshot.domainMembership().mapping())) {
            return Decision.AUTHORITY_UNAVAILABLE;
        }
        Membership membership = snapshot.domainMembership();
        Rule visibility = request.readsBody() ? snapshot.body() : snapshot.metadata();
        if (visibility == null || !visibility.matches(membership)) return Decision.NOT_VISIBLE;
        if (request.readsBody() && !allows(snapshot, membership, snapshot.profile().readContent())) {
            return Decision.DENIED;
        }
        return allows(snapshot, membership, request.operation()) ? Decision.ALLOW : Decision.DENIED;
    }

    private static boolean allows(Snapshot snapshot, Membership membership, String capability) {
        if (!snapshot.profile().permits(capability)) return false;
        Rule rule = snapshot.operations().get(capability);
        return rule != null && rule.matches(membership);
    }

    private static boolean sameCurrent(Revision guard, Revision read) {
        return guard != null && guard.valid() && guard.equals(read);
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
