package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.persistence.LabVerifiedConnections;
import com.oaknowledgelab.backend.persistence.LockPlan;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static com.oaknowledgelab.backend.readiness.JdbcReadOnlyAuthority.*;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JdbcReadOnlyAuthorityTest {
    private static final Revision POLICY = new Revision("policy-fixture", 1, "a".repeat(64));
    private static final Revision MAPPING = new Revision("mapping-fixture", 2, "b".repeat(64));
    private static final Principal PRINCIPAL = new Principal("principal-fixture");
    private static final String DOCUMENT = "document-fixture";

    @Test
    void locksPolicyBeforeMappingAndRollsBackBeforeRetryingChangedBinding() throws Exception {
        var verified = mock(LabVerifiedConnections.class);
        var first = mock(Connection.class);
        var second = mock(Connection.class);
        when(verified.open()).thenReturn(first, second);
        var policy1 = guard(first, "policy_guard", POLICY);
        var mapping1 = guard(first, "principal_mapping_guard", MAPPING);
        var policy2 = guard(second, "policy_guard", POLICY);
        var mapping2 = guard(second, "principal_mapping_guard", MAPPING);

        var rows = mock(AuthorityRows.class);
        var before = closure("binding-before");
        var after = closure("binding-after");
        when(rows.discover(first, PRINCIPAL, DOCUMENT)).thenReturn(before);
        when(rows.current(eq(first), eq(PRINCIPAL), eq(DOCUMENT), anyMap())).thenReturn(new Current(after, null));
        when(rows.discover(second, PRINCIPAL, DOCUMENT)).thenReturn(after);
        when(rows.current(eq(second), eq(PRINCIPAL), eq(DOCUMENT), anyMap())).thenReturn(
                new Current(after, new Snapshot(PRINCIPAL.id(), false, DOCUMENT, POLICY, POLICY,
                        MAPPING, null, null, null, Map.of())));
        assertEquals(Decision.PRINCIPAL_REQUIRED,
                new JdbcReadOnlyAuthority(verified, rows).evaluate(PRINCIPAL, DOCUMENT, "fixture", false));

        var order = inOrder(verified, first, second, policy1, mapping1, policy2, mapping2, rows);
        order.verify(verified).open();
        order.verify(first).setReadOnly(true);
        order.verify(first).setAutoCommit(false);
        order.verify(rows).discover(first, PRINCIPAL, DOCUMENT);
        order.verify(policy1).executeQuery();
        order.verify(mapping1).executeQuery();
        order.verify(rows).current(eq(first), eq(PRINCIPAL), eq(DOCUMENT), anyMap());
        order.verify(first).rollback();
        order.verify(first).close();
        order.verify(verified).open();
        order.verify(policy2).executeQuery();
        order.verify(mapping2).executeQuery();
        order.verify(rows).current(eq(second), eq(PRINCIPAL), eq(DOCUMENT), anyMap());
        order.verify(second).rollback();
        order.verify(second).close();
        verify(first, never()).commit();
        verify(second, never()).commit();
    }

    @Test
    void databaseIdentityFailureCannotCallTheAuthorityReader() throws Exception {
        var verified = mock(LabVerifiedConnections.class);
        when(verified.open()).thenThrow(new SQLException("identity rejected"));
        var rows = mock(AuthorityRows.class);
        var service = new JdbcReadOnlyAuthority(verified, rows);
        assertEquals(Decision.PRINCIPAL_REQUIRED, service.evaluate(null, DOCUMENT, "fixture", false));
        assertEquals(Decision.AUTHORITY_UNAVAILABLE, service.evaluate(PRINCIPAL, DOCUMENT, "fixture", false));
        verifyNoInteractions(rows);
    }

    private static Closure closure(String identity) {
        return new Closure(List.of(new Guard(LockPlan.Entity.PRINCIPAL_MAPPING_GUARD, MAPPING),
                new Guard(LockPlan.Entity.POLICY_GUARD, POLICY)), identity);
    }

    private static PreparedStatement guard(Connection connection, String table, Revision revision) throws Exception {
        var statement = mock(PreparedStatement.class);
        var row = mock(ResultSet.class);
        when(connection.prepareStatement(argThat(sql -> sql != null
                && sql.contains("FROM " + table + " ") && sql.contains("FOR SHARE")))).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(row);
        when(row.next()).thenReturn(true, false);
        when(row.getLong(1)).thenReturn(revision.version());
        when(row.getString(2)).thenReturn(revision.hash());
        return statement;
    }
}
