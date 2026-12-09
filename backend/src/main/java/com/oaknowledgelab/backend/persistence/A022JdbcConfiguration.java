package com.oaknowledgelab.backend.persistence;

import com.mysql.cj.jdbc.Driver;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Map;

import static java.util.Map.entry;

/** The isolated A-02.2 application path. The vendor DataSource is private to the verified connection provider. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "lab.a022.jdbc.enabled", havingValue = "true")
public class A022JdbcConfiguration {
    static final String SCHEMA = "oa_knowledge_lab_a022";
    static final String USER = "oa_a022_runtime";
    static final String MODES = "ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,"
            + "ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION";
    private static final int CONNECT_TIMEOUT_SECONDS = 5;
    private static final String CA_DER_SHA256 = "e79c2cf08355c72dbfb3fa0b42925ab4bf4938890408c8ba48a04f958afce300";

    @Bean(destroyMethod = "close")
    LabPooledConnections a022Connections() throws SQLException {
        Path trustStore = Path.of(requiredEnvironment("OA_A022_TRUSTSTORE"));
        return new LabPooledConnections(new LabVerifiedConnections(
                verifiedSource(trustStore), fingerprint(), A022JdbcConfiguration::verifyOriginAndTls),
                A022JdbcConfiguration::newPool, CONNECT_TIMEOUT_SECONDS);
    }

    @Bean
    JdbcControlStore a022ControlStore(LabPooledConnections a022Connections) {
        return new JdbcControlStore(a022Connections);
    }

    static LabVerifiedConnections.PhysicalSource verifiedSource(Path path) throws SQLException {
        var driverSource = new LabMysqlSource(new Driver(), 3307, SCHEMA, USER,
                () -> requiredEnvironment("OA_A022_RUNTIME_SECRET"), path.toUri(),
                () -> requiredEnvironment("OA_A022_TRUST_SECRET"), CONNECT_TIMEOUT_SECONDS * 1000, 60000);
        return () -> {
            verifyTrustStore(path);
            return driverSource.open();
        };
    }

    static Map<String, String> fingerprint() {
        return Map.ofEntries(
                entry("version", "8.4.13"), entry("distribution", "MySQL Community Server - GPL"),
                entry("server_uuid", "sha256:26c7505239b19f383389ab11cddd87e528352ba712da09ee8af46a31012b7e8b"),
                entry("datadir", "sha256:fe84ec1f3dd5e7474b54749f3258c067646c8bff18c94d251866fdfc7369de27"),
                entry("port", "3307"), entry("hostname", requiredEnvironment("COMPUTERNAME")),
                entry("page_size", "16384"), entry("row_format", "dynamic"), entry("schema_name", SCHEMA),
                entry("effective_account", USER + "@127.0.0.1"), entry("login_identity", USER + "@localhost"),
                entry("sql_mode", MODES), entry("time_zone", "+00:00"), entry("isolation_level", "REPEATABLE-READ"),
                entry("client_charset", "utf8mb4"), entry("connection_charset", "utf8mb4"),
                entry("results_charset", "utf8mb4"), entry("connection_collation", "utf8mb4_0900_ai_ci"),
                entry("max_packet", "67108864"), entry("fk_checks", "1"));
    }

    static boolean verifyOriginAndTls(Connection connection, long id, String login) throws SQLException {
        return verifyOriginAndTls(connection, id, login, USER);
    }

    static boolean verifyOriginAndTls(Connection connection, long id, String login, String expectedUser)
            throws SQLException {
        return verifyOriginAndTls(connection, id, login, expectedUser, SCHEMA);
    }

    static boolean verifyOriginAndTls(Connection connection, long id, String login, String expectedUser,
                                      String expectedSchema) throws SQLException {
        if (!(expectedUser + "@localhost").equals(login)) return false;
        try (var query = connection.prepareStatement("""
                SELECT HOST, USER, DB FROM information_schema.PROCESSLIST WHERE ID=?
                """)) {
            query.setLong(1, id);
            try (var result = query.executeQuery()) {
                if (!result.next() || result.getString(1) == null
                        || !result.getString(1).matches("localhost:[0-9]{1,5}")
                        || !expectedUser.equals(result.getString(2)) || !expectedSchema.equals(result.getString(3))
                        || result.next()) return false;
            }
        }
        try (var query = connection.createStatement();
             var result = query.executeQuery("SHOW SESSION STATUS LIKE 'Ssl_cipher'")) {
            return result.next() && result.getString(2) != null && !result.getString(2).isBlank() && !result.next();
        }
    }

    static LabPooledConnections.Pool newPool(DataSource source) {
        var settings = new HikariConfig();
        settings.setPoolName("OA-A022-Verified");
        settings.setDataSource(source);
        settings.setMinimumIdle(0);
        settings.setMaximumPoolSize(4);
        settings.setConnectionTimeout(CONNECT_TIMEOUT_SECONDS * 1000L);
        settings.setValidationTimeout(3000);
        settings.setInitializationFailTimeout(1);
        var hikari = new HikariDataSource(settings);
        return new LabPooledConnections.Pool() {
            @Override public Connection borrow() throws SQLException { return hikari.getConnection(); }
            @Override public void evict(Connection connection) { hikari.evictConnection(connection); }
            @Override public void close() { hikari.close(); }
        };
    }

    static void verifyTrustStore(Path path) throws SQLException {
        char[] secret = requiredEnvironment("OA_A022_TRUST_SECRET").toCharArray();
        try (var input = Files.newInputStream(path)) {
            var store = KeyStore.getInstance("PKCS12");
            store.load(input, secret);
            var certificate = store.getCertificate("oa-lab-ca");
            if (store.size() == 1 && store.isCertificateEntry("oa-lab-ca") && certificate != null
                    && CA_DER_SHA256.equals(HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded())))) return;
        } catch (Exception failure) {
            throw new SQLException("The pinned Lab trust store could not be read");
        } finally {
            Arrays.fill(secret, '\0');
        }
        throw new SQLException("The Lab trust store does not contain exactly the approved CA");
    }

    private static String requiredEnvironment(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalStateException("Missing A-02.2 setting: " + key);
        return value;
    }
}
