import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

final class L028Restore {
    static final String TARGET = "oa_knowledge_lab_a022_l028_restore";
    static final String WRITER = "oa_l028_restore_writer";
    static final String READER = "oa_l028_restore_reader";
    private static final List<String> TABLES = List.of(
            "experiment_principal", "policy_version", "policy_definition", "policy_guard", "access_scope",
            "topic_generation", "wiki_page", "wiki_build", "search_index_generation", "publication_event",
            "transactional_outbox", "transactional_inbox");
    private record Table(String name, List<String> columns, boolean[] binary, List<byte[][]> rows) {}

    public static void main(String[] args) throws Exception {
        String stage = "input";
        try (var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String admin = A022Provision.read(input);
            String adminSecret = A022Provision.read(input);
            String trustSecret = A022Provision.read(input);
            String writerSecret = A022Provision.read(input);
            String observerSecret = A022Provision.read(input);
            String readerSecret = A022Provision.read(input);
            A022Provision.need(admin.matches("[A-Za-z0-9_.-]{1,32}"), "admin format");
            Path trust = Path.of(args[0]);
            Path dir = Path.of(args[1]);
            Path manifest = Path.of(args[2]);
            Path archive = Path.of(args[3]);
            Path verification = Path.of(args[4]);
            var batches = new LinkedHashMap<String, List<String>>();
            var counts = List.of(16, 8, 12, 13, 11, 3, 102, 15, 12, 1);
            for (String row : Files.readAllLines(manifest)) {
                String[] fields = row.split(" ", 2);
                var bytes = Files.readAllBytes(dir.resolve(fields[1]));
                A022Provision.need(A022Provision.sha(bytes).equals(fields[0]), "migration digest");
                int i = batches.size();
                batches.put(fields[1], A022Provision.statements(bytes, i < 6 || i == 9 ? "CREATE TABLE " : "ALTER TABLE ", counts.get(i)));
            }
            A022Provision.need(batches.size() == 10, "migration baseline");
            stage = "consistent-source-export";
            try (var source = A022Provision.open(trust, trustSecret, L028Provision.OBSERVER, observerSecret, L028Provision.DB)) {
                export(source, archive);
            }
            byte[] frozen = Files.readAllBytes(archive);
            String digest = A022Provision.sha(frozen);
            System.out.println("backup_sha256=" + digest + " bytes=" + frozen.length);
            var data = decode(archive);
            A022Provision.need(A022Provision.sha(Files.readAllBytes(archive)).equals(digest), "backup changed");

            stage = "fresh-restore-target";
            try (var control = A022Provision.open(trust, trustSecret, admin, adminSecret, null);
                 var sql = control.createStatement()) {
                A022Provision.need(A022Provision.count(sql, "SELECT @@GLOBAL.partial_revokes") == 0, "grant mode");
                A022Provision.need(A022Provision.count(sql, "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='"
                        + TARGET + "'") == 0, "restore target already exists");
                A022Provision.need(A022Provision.count(sql, """
                        SELECT COUNT(*) FROM mysql.user WHERE User IN ('oa_l028_restore_writer','oa_l028_restore_reader')
                        """) == 0, "restore users already exist");
                sql.executeUpdate("CREATE DATABASE " + TARGET + " CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin");
                A022Provision.create(control, WRITER, writerSecret);
                String grant = "`" + TARGET.replace("_", "\\_") + "`.*";
                sql.executeUpdate("GRANT SELECT,CREATE,ALTER,INDEX,REFERENCES,INSERT,UPDATE ON "
                        + grant + " TO " + A022Provision.account(WRITER));
                try (var target = A022Provision.open(trust, trustSecret, WRITER, writerSecret, TARGET);
                     var ddl = target.createStatement()) {
                    stage = "restore-structure";
                    for (var batch : batches.entrySet()) {
                        for (String statement : batch.getValue()) ddl.executeUpdate(statement);
                        System.out.printf("restore_migration=%s statements=%d%n", batch.getKey(), batch.getValue().size());
                    }
                    stage = "restore-data-fk-enabled";
                    restore(target, data);
                } finally {
                    sql.executeUpdate("REVOKE ALL PRIVILEGES, GRANT OPTION FROM " + A022Provision.account(WRITER));
                    sql.executeUpdate("ALTER USER " + A022Provision.account(WRITER) + " ACCOUNT LOCK");
                    System.out.println("restore_writer_revoked=true");
                }
                A022Provision.create(control, READER, readerSecret);
                sql.executeUpdate("GRANT SELECT ON " + grant + " TO " + A022Provision.account(READER));
                stage = "restore-readback";
                try (var reader = A022Provision.open(trust, trustSecret, READER, readerSecret, TARGET)) {
                    export(reader, verification);
                }
                A022Provision.need(Arrays.equals(frozen, Files.readAllBytes(verification)), "restored data differs");
                System.out.println("restore_byte_equal=true sha256=" + digest);
            }
        } catch (SQLException failure) {
            System.err.printf("FAIL stage=%s errno=%d sqlstate=%s%n", stage, failure.getErrorCode(), failure.getSQLState());
            System.exit(1);
        } catch (Exception failure) {
            System.err.printf("FAIL stage=%s kind=%s%n", stage, failure.getClass().getSimpleName());
            System.exit(1);
        }
    }

    private static void export(Connection connection, Path archive) throws Exception {
        connection.setAutoCommit(false);
        try (var sql = connection.createStatement();
             var out = new DataOutputStream(Files.newOutputStream(archive, StandardOpenOption.CREATE_NEW))) {
            var all = new ArrayList<String>();
            try (var rows = sql.executeQuery("SELECT TABLE_NAME FROM information_schema.tables WHERE table_schema=DATABASE()")) {
                while (rows.next()) all.add(identifier(rows.getString(1)));
            }
            A022Provision.need(all.size() == 64 && all.containsAll(TABLES), "schema table membership");
            for (String table : all) {
                if (!TABLES.contains(table)) {
                    A022Provision.need(A022Provision.count(sql, "SELECT COUNT(*) FROM " + table) == 0,
                            "backup has rows outside approved fixture topology");
                }
            }
            out.writeUTF("OA-L028-FIXTURE-BACKUP-v1");
            for (String table : TABLES) {
                var order = new ArrayList<String>();
                try (var keys = sql.executeQuery("SHOW KEYS FROM " + table + " WHERE Key_name='PRIMARY'")) {
                    while (keys.next()) order.add(identifier(keys.getString("Column_name")));
                }
                A022Provision.need(!order.isEmpty(), "stable backup row order");
                var rowCount = A022Provision.count(sql, "SELECT COUNT(*) FROM " + table);
                A022Provision.need(rowCount <= 10000, "fixture export row limit");
                try (var rows = sql.executeQuery("SELECT * FROM " + table + " ORDER BY " + String.join(",", order))) {
                    var metadata = rows.getMetaData();
                    out.writeUTF(table);
                    out.writeInt(metadata.getColumnCount());
                    boolean[] binary = new boolean[metadata.getColumnCount()];
                    for (int i = 1; i <= binary.length; i++) {
                        out.writeUTF(identifier(metadata.getColumnName(i)));
                        binary[i - 1] = metadata.getColumnTypeName(i).endsWith("BLOB");
                        out.writeBoolean(binary[i - 1]);
                    }
                    out.writeInt((int) rowCount);
                    int seen = 0;
                    while (rows.next()) {
                        seen++;
                        for (int i = 1; i <= binary.length; i++) {
                            byte[] value = binary[i - 1] ? rows.getBytes(i) : utf8(rows.getString(i));
                            out.writeInt(value == null ? -1 : value.length);
                            if (value != null) out.write(value);
                        }
                    }
                    A022Provision.need(seen == rowCount, "inconsistent source readback");
                    System.out.printf("archive_table=%s rows=%d%n", table, seen);
                }
            }
        } finally {
            connection.rollback();
        }
    }

    private static byte[] utf8(String value) {
        return value == null ? null : value.getBytes(StandardCharsets.UTF_8);
    }

    private static String string(byte[] value) {
        return value == null ? null : new String(value, StandardCharsets.UTF_8);
    }

    private static String identifier(String value) {
        A022Provision.need(value.matches("[a-z][a-z0-9_]{0,63}"), "unexpected identifier");
        return value;
    }

    private static List<Table> decode(Path archive) throws Exception {
        try (var input = new DataInputStream(Files.newInputStream(archive))) {
            A022Provision.need("OA-L028-FIXTURE-BACKUP-v1".equals(input.readUTF()), "backup format");
            List<Table> result = new ArrayList<>();
            for (String table : TABLES) {
                A022Provision.need(table.equals(input.readUTF()), "backup table order");
                int count = input.readInt();
                A022Provision.need(count > 0 && count <= 64, "backup column count");
                var columns = new ArrayList<String>();
                boolean[] binary = new boolean[count];
                for (int i = 0; i < count; i++) {
                    columns.add(identifier(input.readUTF()));
                    binary[i] = input.readBoolean();
                }
                int rowCount = input.readInt();
                A022Provision.need(rowCount >= 0 && rowCount <= 10000, "backup row count");
                List<byte[][]> rows = new ArrayList<>();
                for (int i = 0; i < rowCount; i++) {
                    byte[][] row = new byte[count][];
                    for (int j = 0; j < count; j++) {
                        int length = input.readInt();
                        A022Provision.need(length >= -1 && length <= 16_777_215, "invalid backup field length");
                        if (length >= 0) {
                            row[j] = input.readNBytes(length);
                            A022Provision.need(row[j].length == length, "truncated backup");
                        }
                    }
                    rows.add(row);
                }
                result.add(new Table(table, columns, binary, rows));
            }
            A022Provision.need(input.read() == -1, "unexpected backup trailing data");
            return result;
        }
    }

    private static void restore(Connection connection, List<Table> data) throws Exception {
        connection.setAutoCommit(false);
        try {
            for (Table table : data) {
                var quoted = table.columns().stream().map(name -> "`" + name + "`").toList();
                var placeholders = java.util.Collections.nCopies(quoted.size(), "?");
                try (var insert = connection.prepareStatement("INSERT INTO " + table.name() + " ("
                        + String.join(",", quoted) + ") VALUES (" + String.join(",", placeholders) + ")")) {
                    for (byte[][] row : table.rows()) {
                        for (int i = 0; i < table.columns().size(); i++) {
                            byte[] value = row[i];
                            if ("topic_generation".equals(table.name())) {
                                value = switch (table.columns().get(i)) {
                                    case "availability_state" -> utf8("unavailable");
                                    case "active_build_id", "active_index_generation_id" -> null;
                                    default -> value;
                                };
                            }
                            if (table.binary()[i]) insert.setBytes(i + 1, value);
                            else insert.setString(i + 1, string(value));
                        }
                        A022Provision.need(insert.executeUpdate() == 1, "restore row count");
                    }
                }
            }
            Table topics = data.stream().filter(table -> table.name().equals("topic_generation")).findFirst().orElseThrow();
            try (var pointers = connection.prepareStatement("""
                    UPDATE topic_generation SET availability_state=?,active_build_id=?,active_index_generation_id=?
                    WHERE topic_key=?
                    """)) {
                for (byte[][] row : topics.rows()) {
                    for (int i = 0; i < 4; i++) {
                        String column = List.of("availability_state","active_build_id","active_index_generation_id","topic_key").get(i);
                        pointers.setString(i + 1, string(row[topics.columns().indexOf(column)]));
                    }
                    A022Provision.need(pointers.executeUpdate() == 1, "restore topic pointers");
                }
            }
            connection.commit();
        } finally {
            connection.rollback();
        }
    }
}
