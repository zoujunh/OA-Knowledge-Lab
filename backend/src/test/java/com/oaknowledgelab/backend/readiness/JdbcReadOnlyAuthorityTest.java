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
import java.util.Set;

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
        var first = session();
        var second = session();
        var firstDiscovery = session();
        var secondDiscovery = session();
        when(verified.open()).thenReturn(firstDiscovery, first, secondDiscovery, second);
        var policy1 = guard(first, "policy_guard", POLICY);
        var mapping1 = guard(first, "principal_mapping_guard", MAPPING);
        var policy2 = guard(second, "policy_guard", POLICY);
        var mapping2 = guard(second, "principal_mapping_guard", MAPPING);

        var rows = mock(AuthorityRows.class);
        var before = closure("binding-before");
        var after = closure("binding-after");
        when(rows.discover(firstDiscovery, PRINCIPAL, DOCUMENT)).thenReturn(before);
        when(rows.current(eq(first), eq(PRINCIPAL), eq(DOCUMENT), anyMap(), any())).thenReturn(new Current(after, null, null, null));
        when(rows.discover(secondDiscovery, PRINCIPAL, DOCUMENT)).thenReturn(after);
        when(rows.current(eq(second), eq(PRINCIPAL), eq(DOCUMENT), anyMap(), any())).thenReturn(
                new Current(after, new Snapshot(PRINCIPAL.id(), false, DOCUMENT, POLICY, POLICY,
                        MAPPING, null, null, null, Map.of()), null, null));
        assertEquals(Decision.PRINCIPAL_REQUIRED,
                new JdbcReadOnlyAuthority(verified, rows).evaluate(PRINCIPAL, DOCUMENT, "fixture", false));

        var order = inOrder(verified, firstDiscovery, first, secondDiscovery, second, policy1, mapping1, policy2, mapping2, rows);
        order.verify(verified).open();
        order.verify(firstDiscovery).setReadOnly(true);
        order.verify(firstDiscovery).setAutoCommit(false);
        order.verify(rows).discover(firstDiscovery, PRINCIPAL, DOCUMENT);
        order.verify(firstDiscovery).rollback();
        order.verify(firstDiscovery).close();
        order.verify(verified).open();
        order.verify(first).setReadOnly(false);
        order.verify(first).setAutoCommit(false);
        order.verify(policy1).executeQuery();
        order.verify(mapping1).executeQuery();
        order.verify(rows).current(eq(first), eq(PRINCIPAL), eq(DOCUMENT), anyMap(), any());
        order.verify(first).rollback();
        order.verify(first).close();
        order.verify(verified).open();
        order.verify(rows).discover(secondDiscovery, PRINCIPAL, DOCUMENT);
        order.verify(secondDiscovery).rollback();
        order.verify(secondDiscovery).close();
        order.verify(verified).open();
        order.verify(policy2).executeQuery();
        order.verify(mapping2).executeQuery();
        order.verify(rows).current(eq(second), eq(PRINCIPAL), eq(DOCUMENT), anyMap(), any());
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

    @Test
    void reauthorizationRejectsAclDriftAfterInitialAllow() throws Exception {
        var verified = mock(LabVerifiedConnections.class);
        var exploration = session();
        var current = session();
        when(verified.open()).thenReturn(exploration, current, exploration, current);
        guard(current, "policy_guard", POLICY);
        guard(current, "principal_mapping_guard", MAPPING);
        var rows = mock(AuthorityRows.class);
        var plan = closure("binding");
        var capable = new Rule(Set.of(), true, Set.of(), true);
        var member = new Membership(PRINCIPAL.id(), MAPPING, Set.of(), Set.of());
        String capability = "lab:document:read-metadata";
        var snapshot = new Snapshot(PRINCIPAL.id(), true, DOCUMENT, POLICY, POLICY, MAPPING, member,
                capable, null, Map.of(capability, capable));
        when(rows.discover(exploration, PRINCIPAL, DOCUMENT)).thenReturn(plan);
        when(rows.current(eq(current), eq(PRINCIPAL), eq(DOCUMENT), anyMap(), any())).thenReturn(
                new Current(plan, snapshot, "acl-a", "c".repeat(64)),
                new Current(plan, snapshot, "acl-b", "d".repeat(64)));
        var service = new JdbcReadOnlyAuthority(verified, rows);
        var initial = service.evaluateWithReceipt(PRINCIPAL, DOCUMENT, capability, false);
        assertEquals(Decision.ALLOW, initial.decision());
        assertEquals(new CapabilityDecisionReceipt(PRINCIPAL.id(), DOCUMENT, capability, POLICY.domain(),
                POLICY.version(), POLICY.hash(), MAPPING.domain(), MAPPING.version(), MAPPING.hash(),
                Decision.ALLOW, "acl-a", "c".repeat(64), false), initial.receipt());
        assertEquals(Decision.AUTHORITY_UNAVAILABLE,
                service.revalidateBeforeOutput(PRINCIPAL, DOCUMENT, capability, false, initial));
    }

    private static Connection session() throws SQLException {
        var c = mock(Connection.class);
        when(c.createStatement()).thenReturn(mock(java.sql.Statement.class));
        return c;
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
        when(row.next()).thenReturn(true, false, true, false);
        when(row.getLong(1)).thenReturn(revision.version());
        when(row.getString(2)).thenReturn(revision.hash());
        return statement;
    }
}
