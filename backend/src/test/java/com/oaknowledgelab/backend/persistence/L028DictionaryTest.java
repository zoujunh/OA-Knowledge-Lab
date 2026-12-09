package com.oaknowledgelab.backend.persistence;

import com.mysql.cj.jdbc.Driver;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "OA_L028_RUN_MYSQL", matches = "true")
class L028DictionaryTest {
    static final String SCHEMA = "oa_knowledge_lab_a022_l028";

    static LabVerifiedConnections verified(String user, String credentialVariable) throws java.sql.SQLException {
        return verified(SCHEMA, user, credentialVariable);
    }

    static LabVerifiedConnections verified(String schema, String user, String credentialVariable) throws java.sql.SQLException {
        var trust = Path.of(System.getenv("OA_A022_TRUSTSTORE"));
        var source = new LabMysqlSource(new Driver(), 3307, schema, user,
                () -> System.getenv(credentialVariable), trust.toUri(),
                () -> System.getenv("OA_A022_TRUST_SECRET"), 5000, 60000);
        var fingerprint = new LinkedHashMap<>(A022JdbcConfiguration.fingerprint());
        fingerprint.put("schema_name", schema);
        fingerprint.put("effective_account", user + "@127.0.0.1");
        fingerprint.put("login_identity", user + "@localhost");
        return new LabVerifiedConnections(() -> {
            A022JdbcConfiguration.verifyTrustStore(trust);
            return source.open();
        }, fingerprint,
                (conn, id, identity) -> A022JdbcConfiguration.verifyOriginAndTls(conn, id, identity, user, schema));
    }

    @Test
    void exportExpandedDictionary() throws Exception {
        var observer = verified("oa_l028_observer", "OA_L028_OBSERVER_SECRET");
        try (var connection = observer.open(); var statement = connection.createStatement()) {
            A022DictionaryTest.exportDictionary(statement,
                    Path.of(System.getenv("OA_L028_EVIDENCE_DIR"), "PHYSICAL_DICTIONARY.json"));
        }
    }
}
