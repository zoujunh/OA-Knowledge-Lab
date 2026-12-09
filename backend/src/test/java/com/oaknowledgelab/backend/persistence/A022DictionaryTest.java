package com.oaknowledgelab.backend.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.nio.file.Path;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "OA_A022_RUN_MYSQL", matches = "true")
class A022DictionaryTest {
    private static final String OBSERVER = "oa_a022_observer";

    @Test
    void exportFrozenDictionaryAndObserverBoundaries() throws Exception {
        var path = Path.of(System.getenv("OA_A022_TRUSTSTORE"));
        var source = new LabMysqlSource(new com.mysql.cj.jdbc.Driver(), 3307, A022JdbcConfiguration.SCHEMA,
                OBSERVER, () -> System.getenv("OA_A022_OBSERVER_SECRET"), path.toUri(),
                () -> System.getenv("OA_A022_TRUST_SECRET"), 5000, 60000);
        var expected = new LinkedHashMap<>(A022JdbcConfiguration.fingerprint());
        expected.put("login_identity", OBSERVER + "@localhost");
        expected.put("effective_account", OBSERVER + "@127.0.0.1");
        var verifier = new LabVerifiedConnections(() -> {
            A022JdbcConfiguration.verifyTrustStore(path);
            return source.open();
        }, expected, (c, id, login) -> A022JdbcConfiguration.verifyOriginAndTls(c, id, login, OBSERVER));
        try (var c = verifier.open(); var st = c.createStatement()) {
            var fp = query(st, """
                    SELECT @@version AS version, @@version_comment AS version_comment, @@port AS port,
                        @@innodb_page_size AS innodb_page_size, DATABASE() AS db, CURRENT_USER() AS current_user_val,
                        @@sql_mode AS sql_mode, @@time_zone AS time_zone, @@transaction_isolation AS transaction_isolation,
                        @@max_allowed_packet AS max_allowed_packet, @@character_set_server AS charset_server,
                        @@collation_server AS collation_server, @@character_set_connection AS charset_connection,
                        @@collation_connection AS collation_connection, @@GLOBAL.foreign_key_checks AS fk_global,
                        @@SESSION.foreign_key_checks AS fk_session
                    """);
            assertEquals(1142, assertThrows(SQLException.class,
                    () -> st.executeUpdate("DELETE FROM logical_document WHERE 1=0")).getErrorCode());
            assertEquals(List.of(
                    "GRANT USAGE ON *.* TO `oa_a022_observer`@`127.0.0.1`",
                    "GRANT SELECT ON `oa\\_knowledge\\_lab\\_a022`.* TO `oa_a022_observer`@`127.0.0.1`"),
                    query(st, "SHOW GRANTS").stream().map(row -> row.values().iterator().next()).toList());
            for (String table : List.of("logical_document", "experiment_principal", "idempotency_record",
                    "idempotency_attempt", "audit_event", "transactional_outbox")) {
                var count = query(st, "SELECT COUNT(*) AS rows_present FROM " + table);
                System.out.printf("observer table=%s rows_present=%s%n", table, count.get(0).get("rows_present"));
            }
            var tables = query(st, "SELECT TABLE_NAME, ENGINE, ROW_FORMAT, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME");
            var columns = query(st, "SELECT TABLE_NAME, ORDINAL_POSITION, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, CHARACTER_SET_NAME, COLLATION_NAME, EXTRA, GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME, ORDINAL_POSITION");
            var indexes = query(st, "SELECT TABLE_NAME, INDEX_NAME, NON_UNIQUE, SEQ_IN_INDEX, COLUMN_NAME, SUB_PART, INDEX_TYPE FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX");
            var fks = query(st,
                "SELECT rc.CONSTRAINT_NAME, rc.CONSTRAINT_SCHEMA, rc.TABLE_NAME, kcu.COLUMN_NAME, kcu.ORDINAL_POSITION, kcu.REFERENCED_TABLE_SCHEMA, rc.REFERENCED_TABLE_NAME, kcu.REFERENCED_COLUMN_NAME, rc.UPDATE_RULE, rc.DELETE_RULE, rc.UNIQUE_CONSTRAINT_SCHEMA, rc.UNIQUE_CONSTRAINT_NAME " +
                "FROM information_schema.REFERENTIAL_CONSTRAINTS rc " +
                "JOIN information_schema.KEY_COLUMN_USAGE kcu ON rc.CONSTRAINT_SCHEMA = kcu.CONSTRAINT_SCHEMA AND rc.TABLE_NAME = kcu.TABLE_NAME AND rc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME " +
                "WHERE rc.CONSTRAINT_SCHEMA = DATABASE() ORDER BY rc.TABLE_NAME, rc.CONSTRAINT_NAME, kcu.ORDINAL_POSITION");
            var checks = query(st,
                "SELECT tc.TABLE_NAME, tc.CONSTRAINT_NAME, tc.ENFORCED, cc.CHECK_CLAUSE " +
                "FROM information_schema.TABLE_CONSTRAINTS tc " +
                "JOIN information_schema.CHECK_CONSTRAINTS cc ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME " +
                "WHERE tc.TABLE_SCHEMA = DATABASE() AND tc.CONSTRAINT_TYPE = 'CHECK' ORDER BY tc.TABLE_NAME, tc.CONSTRAINT_NAME");
            var keywords = query(st, "SELECT WORD FROM information_schema.KEYWORDS WHERE RESERVED = 1 ORDER BY WORD");
            var data = new LinkedHashMap<String,Object>();
            data.put("fingerprint", fp);
            data.put("tables", tables);
            data.put("columns", columns);
            data.put("indexes", indexes);
            data.put("foreignKeys", fks);
            data.put("checks", checks);
            data.put("reservedKeywords", keywords);
            new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(
                    Path.of(System.getenv("OA_A022_EVIDENCE_DIR"), "PHYSICAL_DICTIONARY.json").toFile(), data);
            System.out.printf("observer tables=%d columns=%d enforceable_checks=%d%n",
                    tables.size(), columns.size(), checks.size());
        }
    }

    private static List<Map<String,String>> query(Statement statement, String sql) throws SQLException {
        var rows = new ArrayList<Map<String,String>>();
        try (var result = statement.executeQuery(sql)) {
            var metadata = result.getMetaData();
            while (result.next()) {
                var row = new LinkedHashMap<String,String>();
                for (int index = 1; index <= metadata.getColumnCount(); index++) {
                    row.put(metadata.getColumnLabel(index), result.getString(index));
                }
                rows.add(row);
            }
        }
        return rows;
    }
}
