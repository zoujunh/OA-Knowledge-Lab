package com.oaknowledgelab.backend.persistence;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** WP-06 runtime-connection verifier. Opens only through the explicitly supplied Lab source. */
public final class LabVerifiedConnections implements JdbcControlStore.VerifiedConnections {
    private static final List<String> FIELDS = List.of(
            "version", "distribution", "server_uuid", "port", "hostname", "datadir", "page_size", "row_format",
            "schema_name", "effective_account", "login_identity", "sql_mode", "time_zone", "isolation_level",
            "client_charset", "connection_charset", "results_charset", "connection_collation", "max_packet", "fk_checks");
    private static final String IDENTITY_SQL = """
            SELECT @@version, @@version_comment, @@server_uuid, @@port, @@hostname, @@datadir,
                   @@innodb_page_size, @@GLOBAL.innodb_default_row_format,
                   DATABASE(), CURRENT_USER(), USER(), @@SESSION.sql_mode, @@SESSION.time_zone,
                   @@SESSION.transaction_isolation, @@SESSION.character_set_client,
                   @@SESSION.character_set_connection, @@SESSION.character_set_results,
                   @@SESSION.collation_connection, @@SESSION.max_allowed_packet,
                   @@SESSION.foreign_key_checks, CONNECTION_ID()
            """;

    @FunctionalInterface
    public interface PhysicalSource {
        /** Supplies a new, owned, idle physical Lab connection, never a fallback or a pooled proxy. */
        Connection open() throws SQLException;
    }

    @FunctionalInterface
    public interface OriginEvidence {
        /** Checks independently approved endpoint/source evidence for this actual session; unknown is false. */
        boolean matches(Connection connection, long connectionId, String loginIdentity) throws SQLException;
    }

    private final PhysicalSource source;
    private final Map<String, String> approvedFingerprint;
    private final OriginEvidence origin;

    public LabVerifiedConnections(PhysicalSource source, Map<String, String> approvedFingerprint, OriginEvidence origin) {
        this.source = Objects.requireNonNull(source);
        this.origin = Objects.requireNonNull(origin);
        this.approvedFingerprint = Map.copyOf(approvedFingerprint);
        if (this.approvedFingerprint.size() != FIELDS.size()
                || !this.approvedFingerprint.keySet().containsAll(FIELDS)
                || this.approvedFingerprint.values().stream().anyMatch(String::isBlank)
                || !this.approvedFingerprint.get("version").startsWith("8.4.")
                || !"16384".equals(this.approvedFingerprint.get("page_size"))
                || !"DYNAMIC".equalsIgnoreCase(this.approvedFingerprint.get("row_format"))
                || !"1".equals(this.approvedFingerprint.get("fk_checks"))) {
            throw new IllegalArgumentException("Incomplete or incompatible approved Lab connection fingerprint");
        }
    }

    record VerifiedConnection(Connection connection, long id) {}

    @Override
    public Connection open() throws SQLException {
        return openVerified().connection();
    }

    VerifiedConnection openVerified() throws SQLException {
        Connection connection = source.open();
        if (connection == null) {
            throw new SQLException("Approved Lab connection source did not return a connection");
        }
        try {
            return new VerifiedConnection(connection, verifySession(connection));
        } catch (SQLException | RuntimeException | Error failure) {
            try {
                connection.close();
            } catch (SQLException | RuntimeException closeFailure) {
                if (failure != closeFailure) {
                    failure.addSuppressed(closeFailure);
                }
            }
            throw failure;
        }
    }

    long verifySession(Connection connection) throws SQLException {
        if (!connection.getAutoCommit() || connection.isReadOnly()) {
            throw new SQLException("Lab control plane requires an idle writable session");
        }
        long connectionId;
        try (var statement = connection.prepareStatement(IDENTITY_SQL); var result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("Lab identity query returned no row");
            }
            for (int i = 0; i < FIELDS.size(); i++) {
                String field = FIELDS.get(i);
                if (!matches(field, approvedFingerprint.get(field), result.getString(i + 1))) {
                    throw new SQLException("Lab fingerprint mismatch: " + field);
                }
            }
            connectionId = result.getLong(FIELDS.size() + 1);
            if (connectionId <= 0 || result.next()) {
                throw new SQLException("Lab identity query returned an invalid session");
            }
        }
        if (!origin.matches(connection, connectionId, approvedFingerprint.get("login_identity"))) {
            throw new SQLException("Lab session origin was not verified");
        }
        return connectionId;
    }

    private static boolean matches(String field, String expected, String actual) {
        if (actual == null) return false;
        if ("sql_mode".equals(field)) {
            var parts = List.of(actual.split(",", -1));
            var values = new HashSet<>(parts);
            return parts.size() == values.size() && values.equals(new HashSet<>(List.of(expected.split(","))));
        }
        if (expected.startsWith("sha256:") && ("server_uuid".equals(field) || "datadir".equals(field))) {
            String normalized = "datadir".equals(field) ? Path.of(actual).normalize().toString() : actual;
            try {
                var digest = MessageDigest.getInstance("SHA-256").digest(normalized.getBytes(StandardCharsets.UTF_8));
                return expected.substring(7).equals(HexFormat.of().formatHex(digest));
            } catch (NoSuchAlgorithmException impossible) {
                throw new IllegalStateException(impossible);
            }
        }
        return expected.equals(actual);
    }
}
