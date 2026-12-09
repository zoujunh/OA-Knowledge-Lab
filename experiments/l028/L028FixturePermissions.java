import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

final class L028FixturePermissions {
    private static final String FIXTURE = "oa_l028_fixture";
    private static final String DB = L028Provision.DB;
    private static final List<String> INSERT_TABLES = List.of(
            "experiment_principal", "policy_version", "policy_definition", "policy_guard", "access_scope",
            "topic_generation", "wiki_page", "wiki_build", "search_index_generation", "publication_event",
            "transactional_outbox", "transactional_inbox", "idempotency_record", "idempotency_attempt", "audit_event");
    private static final List<String> RECEIVER_READ_TABLES = List.of(
            "policy_guard", "topic_generation", "search_index_generation", "publication_event");

    public static void main(String[] args) throws Exception {
        try (var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String account = A022Provision.read(input);
            String secret = A022Provision.read(input);
            String trustPassword = A022Provision.read(input);
            String fixturePassword = A022Provision.read(input);
            A022Provision.need(account.matches("[A-Za-z0-9_.-]{1,32}"), "admin account syntax");
            try (var connection = A022Provision.open(Path.of(args[0]), trustPassword, account, secret, null);
                 var control = connection.createStatement()) {
                var fixture = A022Provision.account(FIXTURE);
                var receiver = A022Provision.account(L028Provision.RECEIVER);
                if ("grant".equals(args[1])) {
                    A022Provision.need(A022Provision.count(control, """
                            SELECT COUNT(*) FROM information_schema.tables
                            WHERE table_schema='oa_knowledge_lab_a022_l028'
                            """) == 64, "expanded schema");
                    long previous = A022Provision.count(control, """
                            SELECT COUNT(*) FROM mysql.user
                            WHERE User='oa_l028_fixture' AND Host='127.0.0.1'
                            """);
                    if (previous == 0) {
                        A022Provision.create(connection, FIXTURE, fixturePassword);
                    } else {
                        A022Provision.need(A022Provision.count(control, """
                                SELECT COUNT(*) FROM mysql.user
                                WHERE User='oa_l028_fixture' AND Host='127.0.0.1' AND account_locked='Y'
                                """) == 1, "previous fixture identity must be locked");
                        try (var grants = control.executeQuery("SHOW GRANTS FOR " + fixture)) {
                            A022Provision.need(grants.next() && grants.getString(1).startsWith("GRANT USAGE ON *.*")
                                    && !grants.next(), "previous fixture identity must be unprivileged");
                        }
                        try (var rotate = connection.prepareStatement(
                                "ALTER USER " + fixture + " IDENTIFIED BY ? REQUIRE SSL ACCOUNT UNLOCK")) {
                            rotate.setString(1, fixturePassword);
                            rotate.executeUpdate();
                        }
                    }
                    for (String table : INSERT_TABLES) {
                        control.executeUpdate("GRANT INSERT ON " + DB + "." + table + " TO " + fixture);
                    }
                    control.executeUpdate("GRANT SELECT, UPDATE (publication_generation,active_build_id,"
                            + "active_index_generation_id,availability_state) ON " + DB + ".topic_generation TO " + fixture);
                    control.executeUpdate("GRANT SELECT, UPDATE (delivery_status,attempt_count,lease_fence,"
                            + "lease_expires_at,next_attempt_at,delivered_at,last_error_code) ON " + DB
                            + ".transactional_outbox TO " + fixture);
                    for (String table : List.of("experiment_principal","policy_guard","wiki_build","search_index_generation","publication_event","audit_event")) {
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + fixture);
                    }
                    for (String table : List.of("idempotency_record","idempotency_attempt")) {
                        control.executeUpdate("GRANT SELECT, UPDATE ON " + DB + "." + table + " TO " + fixture);
                    }
                    for (String table : RECEIVER_READ_TABLES) {
                        control.executeUpdate("GRANT SELECT ON " + DB + "." + table + " TO " + receiver);
                    }
                    control.executeUpdate("GRANT UPDATE (status) ON " + DB + ".search_index_generation TO " + receiver);
                    System.out.println("temporary_fixture_and_receiver_domain_grants=true");
                } else {
                    A022Provision.need("revoke".equals(args[1]), "unknown operation");
                    control.executeUpdate("REVOKE ALL PRIVILEGES, GRANT OPTION FROM " + fixture);
                    control.executeUpdate("ALTER USER " + fixture + " ACCOUNT LOCK");
                    for (String table : RECEIVER_READ_TABLES) {
                        control.executeUpdate("REVOKE IF EXISTS SELECT ON " + DB + "." + table + " FROM " + receiver);
                    }
                    control.executeUpdate("REVOKE IF EXISTS UPDATE (status) ON " + DB + ".search_index_generation FROM " + receiver);
                    for (String principal : List.of(fixture, receiver)) {
                        try (var rows = control.executeQuery("SHOW GRANTS FOR " + principal)) {
                            while (rows.next()) System.out.println(rows.getString(1));
                        }
                    }
                    System.out.println("temporary_domain_grants_revoked=true");
                }
            }
        } catch (java.sql.SQLException failure) {
            System.err.printf("FAIL operation=%s sqlstate=%s errno=%d%n", args[1], failure.getSQLState(), failure.getErrorCode());
            System.exit(1);
        }
    }
}
