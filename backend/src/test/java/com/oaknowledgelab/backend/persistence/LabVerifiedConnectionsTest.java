package com.oaknowledgelab.backend.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LabVerifiedConnectionsTest {
    @Test
    void eachOpenedSessionMustMatchExpectedFingerprintAndIndependentOrigin() throws Exception {
        var expected = fingerprint();
        var first = session(expected);
        var wrong = fingerprint();
        wrong.put("schema_name", "different_schema");
        var replacement = session(wrong);
        var source = mock(LabVerifiedConnections.PhysicalSource.class);
        var origin = mock(LabVerifiedConnections.OriginEvidence.class);
        when(source.open()).thenReturn(first, replacement);
        when(origin.matches(any(Connection.class), eq(10L), eq(expected.get("login_identity")))).thenReturn(true);
        var provider = new LabVerifiedConnections(source, expected, origin);

        assertSame(first, provider.open());
        assertThrows(SQLException.class, provider::open);

        verify(first, never()).close();
        verify(replacement).close();
        verify(origin, times(1)).matches(any(Connection.class), eq(10L), eq(expected.get("login_identity")));
        verify(source, times(2)).open();
    }

    @Test
    void unknownOriginClosesTheSessionAndIncompleteApprovalFailsBeforeOpen() throws Exception {
        var expected = fingerprint();
        var connection = session(expected);
        var source = mock(LabVerifiedConnections.PhysicalSource.class);
        when(source.open()).thenReturn(connection);

        assertThrows(SQLException.class, () -> new LabVerifiedConnections(source, expected,
                (physical, id, identity) -> false).open());
        verify(connection).close();
        assertThrows(IllegalArgumentException.class, () -> new LabVerifiedConnections(source, Map.of(),
                (physical, id, identity) -> true));
        verify(source, times(1)).open();
    }

    private static Connection session(Map<String, String> fields) throws SQLException {
        return session(fields, () -> 10L);
    }

    static Connection session(Map<String, String> fields, java.util.function.LongSupplier sessionId)
            throws SQLException {
        Connection connection = mock(Connection.class);
        PreparedStatement query = mock(PreparedStatement.class);
        when(connection.getAutoCommit()).thenReturn(true);
        when(connection.prepareStatement(startsWith("SELECT @@version"))).thenReturn(query);
        when(query.executeQuery()).thenAnswer(call -> {
            ResultSet result = mock(ResultSet.class);
            when(result.next()).thenReturn(true, false);
            int index = 0;
            for (String value : fields.values()) {
                when(result.getString(++index)).thenReturn(value);
            }
            when(result.getLong(index + 1)).thenReturn(sessionId.getAsLong());
            return result;
        });
        return connection;
    }

    static Map<String, String> fingerprint() {
        var fields = new LinkedHashMap<String, String>();
        fields.put("version", "8.4.0");
        fields.put("distribution", "fixture-distribution");
        fields.put("server_uuid", "fixture-uuid");
        fields.put("port", "13306");
        fields.put("hostname", "fixture-host");
        fields.put("datadir", "fixture-dir");
        fields.put("page_size", "16384");
        fields.put("row_format", "dynamic");
        fields.put("schema_name", "fixture_lab");
        fields.put("effective_account", "fixture@localhost");
        fields.put("login_identity", "fixture@localhost");
        fields.put("sql_mode", "STRICT_TRANS_TABLES");
        fields.put("time_zone", "+00:00");
        fields.put("isolation_level", "READ-COMMITTED");
        fields.put("client_charset", "utf8mb4");
        fields.put("connection_charset", "utf8mb4");
        fields.put("results_charset", "utf8mb4");
        fields.put("connection_collation", "utf8mb4_0900_bin");
        fields.put("max_packet", "67108864");
        fields.put("fk_checks", "1");
        return fields;
    }
}
