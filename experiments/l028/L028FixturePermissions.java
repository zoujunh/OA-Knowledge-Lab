import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

final class L028FixturePermissions {
    private static final String FIXTURE = "oa_l028_fixture";
    private static final String DIAGNOSTIC = "oa_l028_diagnostic";
    private static final String DB = L028Provision.DB;
    private static final List<String> INSERT_TABLES = List.of(
            "experiment_principal", "policy_version", "policy_definition", "policy_guard", "access_scope",
            "principal_mapping_domain", "principal_mapping_guard",
            "topic_generation", "wiki_page", "wiki_build", "search_index_generation", "publication_event",
            "transactional_outbox", "transactional_inbox", "idempotency_record", "idempotency_attempt", "audit_event");
    private static final List<String> RECEIVER_READ_TABLES = List.of(
            "policy_guard", "principal_mapping_guard", "wiki_build", "topic_generation", "search_index_generation", "publication_event");

    private static final List<String> SOURCE_TABLES = List.of(
            "logical_document", "document_version", "document_review", "access_scope_binding", "acl_version",
            "policy_binding", "principal_membership", "principal_mapping_dependency", "source_mapping_manifest_snapshot",
            "topic_mapping_manifest", "topic_mapping_manifest_snapshot", "source_topic_mapping", "source_topic_mapping_version",
            "build_source_snapshot", "build_snapshot_source_version", "build_source_snapshot_entry", "build_source_ref",
            "wiki_build_validation_event", "wiki_build_review_event");

    public static void main(String[] args) throws Exception {
        try (var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String account = A022Provision.read(input);
            String secret = A022Provision.read(input);
            String trustPassword = A022Provision.read(input);
            String fixturePassword = A022Provision.read(input);
            String diagnosticPassword = A022Provision.read(input);
            A022Provision.need(account.matches("[A-Za-z0-9_.-]{1,32}"), "admin account syntax");
            try (var connection = A022Provision.open(Path.of(args[0]), trustPassword, account, secret, null);
                 var control = connection.createStatement()) {
                var diagnostic = A022Provision.account(DIAGNOSTIC);
                var fixture = A022Provision.account(FIXTURE);
                var receiver = A022Provision.account(L028Provision.RECEIVER);
                if ("grant".equals(args[1])) {
                    A022Provision.need(A022Provision.count(control, """
                            SELECT COUNT(*) FROM information_schema.tables
                            WHERE table_schema='oa_knowledge_lab_a022_l028'
                            """) == 64, "expanded schema");
                    verifyBaseline(control, "before");
                    activate(connection, FIXTURE, fixturePassword);
                    activate(connection, DIAGNOSTIC, diagnosticPassword);
                    control.executeUpdate("GRANT SELECT ON " + DB + ".idempotency_record TO " + diagnostic);
                    for (String table : List.of("data_locks", "data_lock_waits", "threads")) {
                        control.executeUpdate("GRANT SELECT ON performance_schema." + table + " TO " + diagnostic);
                    }
                    control.executeUpdate("GRANT PROCESS ON *.* TO " + diagnostic);
                    System.out.println("temporary_diagnostic_grants=true");
                    for (String table : INSERT_TABLES) {
                        control.executeUpdate("GRANT INSERT ON " + DB + "." + table + " TO " + fixture);
                    }
                    control.executeUpdate("GRANT SELECT, UPDATE (publication_generation,active_build_id,"
                            + "active_index_generation_id,availability_state) ON " + DB + ".topic_generation TO " + fixture);
                    control.executeUpdate("GRANT SELECT, UPDATE (delivery_status,attempt_count,lease_fence,"
                            + "lease_expires_at,next_attempt_at,delivered_at,last_error_code) ON " + DB
                            + ".transactional_outbox TO " + fixture);
                    for (String table : List.of("experiment_principal","policy_guard","principal_mapping_guard","wiki_build","search_index_generation","publication_event","audit_event")) {
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + fixture);
                    }
                    for (String table : List.of("idempotency_record","idempotency_attempt")) {
                        control.executeUpdate("GRANT SELECT, UPDATE ON " + DB + "." + table + " TO " + fixture);
                    }
                    for (String table : SOURCE_TABLES) {
                        control.executeUpdate("GRANT SELECT, INSERT ON " + DB + "." + table + " TO " + fixture);
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + receiver);
                    }
                    for (String table : List.of("policy_version", "policy_definition")) {
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + fixture);
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + receiver);
                    }
                    control.executeUpdate("GRANT UPDATE (current_review_id) ON " + DB + ".document_version TO " + fixture);
                    control.executeUpdate("GRANT UPDATE (workflow_status,current_validation_event_id,current_review_event_id,"
                            + "candidate_index_generation_id,candidate_index_hash) ON " + DB + ".wiki_build TO " + fixture);
                    control.executeUpdate("GRANT UPDATE (status) ON " + DB + ".search_index_generation TO " + fixture);
                    for (String table : RECEIVER_READ_TABLES) {
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + receiver);
                    }
                    control.executeUpdate("GRANT UPDATE (status) ON " + DB + ".search_index_generation TO " + receiver);
                    System.out.println("temporary_fixture_and_receiver_domain_grants=true");
                } else {
                    A022Provision.need("revoke".equals(args[1]), "unknown operation");
                    control.executeUpdate("REVOKE ALL PRIVILEGES, GRANT OPTION FROM " + fixture);
                    control.executeUpdate("ALTER USER " + fixture + " ACCOUNT LOCK");
                    control.executeUpdate("REVOKE IF EXISTS ALL PRIVILEGES, GRANT OPTION FROM " + diagnostic + " IGNORE UNKNOWN USER");
                    control.executeUpdate("ALTER USER IF EXISTS " + diagnostic + " ACCOUNT LOCK");
                    for (String table : RECEIVER_READ_TABLES) {
                        control.executeUpdate("REVOKE IF EXISTS SELECT ON " + DB + "." + table + " FROM " + receiver);
                    }
                    for (String table : SOURCE_TABLES) {
                        control.executeUpdate("REVOKE IF EXISTS SELECT ON " + DB + "." + table + " FROM " + receiver);
                    }
                    for (String table : List.of("policy_version", "policy_definition")) {
                        control.executeUpdate("REVOKE IF EXISTS SELECT ON " + DB + "." + table + " FROM " + receiver);
                    }
                    control.executeUpdate("REVOKE IF EXISTS UPDATE (status) ON " + DB + ".search_index_generation FROM " + receiver);
                    verifyBaseline(control, "after");
                    System.out.println("temporary_domain_grants_revoked=true");
                }
            }
        } catch (java.sql.SQLException failure) {
            System.err.printf("FAIL operation=%s sqlstate=%s errno=%d%n", args[1], failure.getSQLState(), failure.getErrorCode());
            System.exit(1);
        }
    }
    private static void verifyBaseline(java.sql.Statement sql, String phase) throws Exception {
        String usage = "GRANT USAGE ON *.* TO ";
        for (String role : List.of(FIXTURE, DIAGNOSTIC, L028Provision.RECEIVER, L028Provision.OBSERVER,
                L028Restore.WRITER, L028Restore.READER, "oa_a022_runtime")) {
            var grants = new java.util.ArrayList<String>();
            try (var rows = sql.executeQuery("SHOW GRANTS FOR " + A022Provision.account(role))) {
                while (rows.next()) grants.add(rows.getString(1));
            }
            A022Provision.need(grants.stream().anyMatch(grant -> grant.startsWith(usage)), "missing baseline usage");
            if (List.of(FIXTURE, DIAGNOSTIC, L028Restore.WRITER).contains(role)) {
                A022Provision.need(grants.size() == 1, "unexpected temporary permissions for " + role);
                A022Provision.need(A022Provision.count(sql, "SELECT COUNT(*) FROM mysql.user WHERE User='" + role
                        + "' AND Host='127.0.0.1' AND account_locked='Y'") == 1, "expected locked role " + role);
                System.out.printf("phase=%s role=%s account_locked=Y%n", phase, role);
            }
            if (L028Provision.RECEIVER.equals(role)) {
                A022Provision.need(grants.size() == 3 && grants.stream().anyMatch(g ->
                        g.startsWith("GRANT SELECT, INSERT ON ") && g.contains(".`transactional_inbox`"))
                        && grants.stream().anyMatch(g -> g.startsWith("GRANT SELECT ON ") && g.contains(".`transactional_outbox`")),
                        "receiver permissions differ from approved baseline");
            }
            if (role.equals(L028Provision.OBSERVER) || role.equals(L028Restore.READER)) {
                A022Provision.need(grants.size() == 2 && grants.stream().anyMatch(g -> g.startsWith("GRANT SELECT ON ")),
                        "observer permissions differ from approved baseline");
            }
            for (String grant : grants) System.out.printf("phase=%s role=%s %s%n", phase, role, grant);
        }
    }

    private static void activate(java.sql.Connection connection, String name, String password) throws Exception {
        String subject = A022Provision.account(name);
        try (var control = connection.createStatement()) {
            String principal = " FROM mysql.user WHERE User='" + name + "' AND Host='127.0.0.1'";
            if (A022Provision.count(control, "SELECT COUNT(*)" + principal) == 0) {
                A022Provision.create(connection, name, password);
                return;
            }
            A022Provision.need(A022Provision.count(control,
                    "SELECT COUNT(*)" + principal + " AND account_locked='Y'") == 1, "previous login must be locked");
            try (var grants = control.executeQuery("SHOW GRANTS FOR " + subject)) {
                A022Provision.need(grants.next() && grants.getString(1).startsWith("GRANT USAGE ON *.*")
                        && !grants.next(), "previous login must be unprivileged");
            }
            try (var rotate = connection.prepareStatement("ALTER USER " + subject + " IDENTIFIED BY ? REQUIRE SSL ACCOUNT UNLOCK")) {
                rotate.setString(1, password);
                rotate.executeUpdate();
            }
        }
    }
}
