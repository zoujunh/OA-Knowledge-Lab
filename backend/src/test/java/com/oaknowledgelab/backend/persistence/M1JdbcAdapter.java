package com.oaknowledgelab.backend.persistence;

import com.mysql.cj.jdbc.Driver;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Set;

/** Test connection admission for the M1 schema. A lease cannot fall back to a historical schema. */
public final class M1JdbcAdapter {
    public static final String SCHEMA = "oa_knowledge_lab_m1";
    private static final Set<String> ROLES = Set.of("oa_m1r2_a022_runtime", "oa_m1r2_receiver", "oa_m1r2_a031_readonly", "oa_m1r2_fixture_writer", "oa_m1r2_diagnostic");
    private final Path trust;
    private final String trustPassword;

    public M1JdbcAdapter(Path trust, String trustPassword) {
        this.trust = trust;
        this.trustPassword = trustPassword;
    }

    public LabVerifiedConnections physical(String user, String password) throws SQLException {
        if (!ROLES.contains(user)) throw new IllegalArgumentException("Unknown M1 runtime role");
        var fingerprint = new HashMap<>(A022JdbcConfiguration.fingerprint());
        String schema = user.equals("oa_m1r2_diagnostic") ? "performance_schema" : SCHEMA;
        fingerprint.put("schema_name", schema);
        fingerprint.put("effective_account", user + "@127.0.0.1");
        fingerprint.put("login_identity", user + "@localhost");
        var source = new LabMysqlSource(new Driver(), 3307, schema, user, () -> password,
                trust.toUri(), () -> trustPassword, 4000, 12000);
        return new LabVerifiedConnections(() -> {
            verifyCa();
            return source.open();
        }, fingerprint, (connection, id, login) ->
                A022JdbcConfiguration.verifyOriginAndTls(connection, id, login, user, schema));
    }

    public LabPooledConnections pool(LabVerifiedConnections verified) throws SQLException {
        return new LabPooledConnections(verified, A022JdbcConfiguration::newPool);
    }

    private void verifyCa() throws SQLException {
        var password = trustPassword.toCharArray();
        try (var in = Files.newInputStream(trust)) {
            var store = KeyStore.getInstance("PKCS12");
            store.load(in, password);
            var cert = store.getCertificate("oa-lab-ca");
            if (store.size() == 1 && cert != null && store.isCertificateEntry("oa-lab-ca")
                    && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(cert.getEncoded()))
                    .equals("e79c2cf08355c72dbfb3fa0b42925ab4bf4938890408c8ba48a04f958afce300")) return;
        } catch (Exception failure) {
            throw new SQLException("M1 trust store could not be verified");
        } finally {
            Arrays.fill(password, '\0');
        }
        throw new SQLException("M1 trust store does not contain the pinned CA");
    }
}
