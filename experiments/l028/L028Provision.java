import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;

final class L028Provision {
    static final String DB = "oa_knowledge_lab_a022_l028";
    static final String MIGRATOR = "oa_l028_migrator";
    static final String RECEIVER = "oa_l028_receiver";
    static final String OBSERVER = "oa_l028_observer";
    static final String GRANT_TARGET = "`oa\\_knowledge\\_lab\\_a022\\_l028`.*";

    public static void main(String[] args) throws Exception {
        String stage = "input";
        try (var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String admin = A022Provision.read(input);
            String password = A022Provision.read(input);
            String migrator = A022Provision.read(input);
            String receiver = A022Provision.read(input);
            String observer = A022Provision.read(input);
            String trustPassword = A022Provision.read(input);
            Path trust = Path.of(args[0]);
            Path migrations = Path.of(args[1]);
            var batches = new LinkedHashMap<String, List<String>>();
            var counts = List.of(16, 8, 12, 13, 11, 3, 102, 15, 12, 1);
            stage = "manifest";
            for (String entry : Files.readAllLines(Path.of(args[2]))) {
                var fields = entry.split(" ", 2);
                var bytes = Files.readAllBytes(migrations.resolve(fields[1]));
                int index = batches.size();
                A022Provision.need(A022Provision.sha(bytes).equals(fields[0]), "migration digest");
                batches.put(fields[1], A022Provision.statements(bytes,
                        index < 6 || index == 9 ? "CREATE TABLE " : "ALTER TABLE ", counts.get(index)));
            }
            A022Provision.need(batches.size() == 10, "migration files");
            A022Provision.need(admin.matches("[A-Za-z0-9_.-]{1,32}") && !password.isBlank(), "credential");

            stage = "verified-lab-admin";
            try (var control = A022Provision.open(trust, trustPassword, admin, password, null);
                 var sql = control.createStatement()) {
                A022Provision.need(A022Provision.count(sql, "SELECT @@GLOBAL.partial_revokes") == 0, "grant mode");
                A022Provision.need(A022Provision.count(sql,
                        "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='" + DB + "'") == 0,
                        "target exists");
                A022Provision.need(A022Provision.count(sql, """
                        SELECT COUNT(*) FROM mysql.user
                        WHERE User IN ('oa_l028_migrator','oa_l028_receiver','oa_l028_observer')
                        """) == 0, "role collision");

                stage = "create-isolated-target";
                sql.executeUpdate("CREATE DATABASE " + DB + " CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin");
                A022Provision.create(control, MIGRATOR, migrator);
                sql.executeUpdate("GRANT CREATE,ALTER,INDEX,REFERENCES,SELECT ON " + GRANT_TARGET
                        + " TO " + A022Provision.account(MIGRATOR));
                try (var connection = A022Provision.open(trust, trustPassword, MIGRATOR, migrator, DB);
                     var ddl = connection.createStatement()) {
                    stage = "restore-frozen-empty-baseline";
                    for (var batch : batches.entrySet()) {
                        if (batch.getKey().startsWith("DB-06")) {
                            stage = "db-06";
                            A022Provision.need(A022Provision.count(ddl, """
                                    SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE()
                                    """) == 63, "history table count");
                        }
                        int executed = 0;
                        for (String statement : batch.getValue()) {
                            ddl.executeUpdate(statement);
                            System.out.printf("migration=%s statement=%d PASS%n", batch.getKey(), ++executed);
                        }
                    }
                    A022Provision.need(A022Provision.count(ddl, """
                            SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE()
                            """) == 64, "expanded table count");
                } finally {
                    sql.executeUpdate("REVOKE ALL PRIVILEGES, GRANT OPTION FROM " + A022Provision.account(MIGRATOR));
                    sql.executeUpdate("ALTER USER " + A022Provision.account(MIGRATOR) + " ACCOUNT LOCK");
                    System.out.println("migration_grants_revoked=true");
                }

                stage = "receiver-and-observer";
                A022Provision.create(control, RECEIVER, receiver);
                A022Provision.create(control, OBSERVER, observer);
                sql.executeUpdate("GRANT SELECT ON " + GRANT_TARGET + " TO " + A022Provision.account(OBSERVER));
                sql.executeUpdate("GRANT SELECT,INSERT ON " + DB + ".transactional_inbox TO " + A022Provision.account(RECEIVER));
                sql.executeUpdate("GRANT SELECT ON " + DB + ".transactional_outbox TO " + A022Provision.account(RECEIVER));
                try (var connection = A022Provision.open(trust, trustPassword, RECEIVER, receiver, DB);
                     var access = connection.createStatement()) {
                    connection.setAutoCommit(false);
                    try (var rows = access.executeQuery("""
                            SELECT disposition FROM transactional_inbox
                            WHERE consumer_scope='a022.synthetic_receiver' AND event_key='l028-probe' FOR SHARE
                            """)) {
                        A022Provision.need(!rows.next(), "isolated Inbox probe");
                    }
                    A022Provision.deny(access, "UPDATE transactional_inbox SET effect_ref=NULL WHERE 1=0", 1142);
                    A022Provision.deny(access, "DELETE FROM transactional_inbox WHERE 1=0", 1142);
                    connection.rollback();
                }
                System.out.println("isolated_structure_and_inbox_grants=PASS");
            }
        } catch (SQLException failure) {
            System.err.printf("FAIL stage=%s sqlstate=%s errno=%d%n", stage, failure.getSQLState(), failure.getErrorCode());
            System.exit(1);
        } catch (Exception failure) {
            System.err.printf("FAIL stage=%s kind=%s%n", stage, failure.getClass().getSimpleName());
            System.exit(1);
        }
    }
}
