package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import com.oaknowledgelab.backend.persistence.OutboxDelivery.DeliveryState;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JdbcControlStoreTest {
    @Test
    void commitsOnceAndClosesTheVerifiedConnection() throws Exception {
        Connection connection = idleConnection();
        String result = new JdbcControlStore(() -> connection).transaction(tx -> {
            assertNotSame(connection, tx.businessConnection());
            assertThrows(SQLFeatureNotSupportedException.class, () -> tx.businessConnection().commit());
            assertThrows(SQLFeatureNotSupportedException.class, () -> tx.businessConnection().rollback());
            assertThrows(SQLFeatureNotSupportedException.class, () -> tx.businessConnection().close());
            assertThrows(SQLFeatureNotSupportedException.class, () -> tx.businessConnection().setAutoCommit(true));
            assertThrows(java.sql.SQLClientInfoException.class,
                    () -> tx.businessConnection().setClientInfo("applicationName", "forbidden"));
            assertThrows(SQLFeatureNotSupportedException.class,
                    () -> tx.businessConnection().unwrap(Connection.class));
            verify(connection, never()).close();
            verify(connection, never()).rollback();
            return "result";
        });
        assertEquals("result", result);
        var steps = inOrder(connection);
        steps.verify(connection).setAutoCommit(false);
        steps.verify(connection).commit();
        steps.verify(connection).close();
        verify(connection, never()).rollback();
    }

    @Test
    void statementAndResultSetCannotLeakThePhysicalConnection() throws Exception {
        Connection physical = idleConnection();
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet rows = mock(ResultSet.class);
        when(physical.prepareStatement("SELECT 1")).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(rows);
        when(rows.getStatement()).thenReturn(statement);

        new JdbcControlStore(() -> physical).transaction(tx -> {
            Connection business = tx.businessConnection();
            PreparedStatement guardedStatement = business.prepareStatement("SELECT 1");
            assertNotSame(statement, guardedStatement);
            assertSame(business, guardedStatement.getConnection());
            ResultSet guardedRows = guardedStatement.executeQuery();
            assertNotSame(rows, guardedRows);
            assertSame(guardedStatement, guardedRows.getStatement());
            assertSame(business, guardedRows.getStatement().getConnection());
            assertThrows(SQLFeatureNotSupportedException.class,
                    () -> guardedRows.getStatement().getConnection().close());
            return null;
        });

        verify(physical).commit();
        verify(physical).close();
        verify(physical, never()).rollback();
    }

    @Test
    void closeFailureAfterCommitIsClassifiedAndRollbackCloseFailureIsSuppressed() throws Exception {
        Connection committed = idleConnection();
        SQLException closeAfterCommit = new SQLException("connection close failed after commit");
        doThrow(closeAfterCommit).when(committed).close();

        JdbcControlStore.TransactionCommittedCloseFailure committedFailure = assertThrows(
                JdbcControlStore.TransactionCommittedCloseFailure.class,
                () -> new JdbcControlStore(() -> committed).transaction(tx -> "committed"));
        assertSame(closeAfterCommit, committedFailure.getCause());
        assertTrue(committedFailure.committed());
        verify(committed).commit();
        verify(committed, never()).rollback();

        Connection rolledBack = idleConnection();
        SQLException workFailure = new SQLException("business transaction failed");
        SQLException closeAfterRollback = new SQLException("connection close failed after rollback");
        doThrow(closeAfterRollback).when(rolledBack).close();

        SQLException caught = assertThrows(SQLException.class,
                () -> new JdbcControlStore(() -> rolledBack).transaction(tx -> { throw workFailure; }));
        assertSame(workFailure, caught);
        assertArrayEquals(new Throwable[]{closeAfterRollback}, caught.getSuppressed());
        verify(rolledBack).rollback();
        verify(rolledBack, never()).commit();
    }

    @Test
    void deadlockAndTimeoutRollBackRatherThanBeingClassifiedAsDomainFailure() throws Exception {
        for (int error : new int[]{1205, 1213}) {
            Connection connection = idleConnection();
            SQLException failure = new SQLException("simulated", "40001", error);
            SQLException caught = assertThrows(SQLException.class,
                    () -> new JdbcControlStore(() -> connection).transaction(tx -> { throw failure; }));
            assertSame(failure, caught);
            verify(connection).rollback();
            verify(connection, never()).commit();
        }
    }

    @Test
    void failedCommitAndUnconfirmedRollbackRequireReadback() throws Exception {
        Connection commit = idleConnection();
        doThrow(new SQLException("lost acknowledgement")).when(commit).commit();
        assertThrows(JdbcControlStore.TransactionOutcomeUnknown.class,
                () -> new JdbcControlStore(() -> commit).transaction(tx -> "unconfirmed"));
        verify(commit, never()).rollback();
        verify(commit).close();

        Connection rollback = idleConnection();
        doThrow(new SQLException("lost rollback response")).when(rollback).rollback();
        assertThrows(JdbcControlStore.TransactionOutcomeUnknown.class,
                () -> new JdbcControlStore(() -> rollback).transaction(tx -> { throw new SQLException("failed"); }));
        verify(rollback, never()).commit();
    }

    @Test
    void enqueueAndExpiredClaimUseTheSamePersistedIdentityProjection() throws Exception {
        var event = OutboxDeliveryTest.event("row-a", "ref-a");
        var identity = event.identity();
        var now = Instant.parse("2026-12-08T00:00:00Z");
        var initiallyLeased = LocalDateTime.ofInstant(now, ZoneOffset.UTC);
        Connection connection = idleConnection();
        PreparedStatement insert = mock(PreparedStatement.class);
        PreparedStatement select = mock(PreparedStatement.class);
        PreparedStatement update = mock(PreparedStatement.class);
        ResultSet row = mock(ResultSet.class);
        when(connection.prepareStatement(startsWith("INSERT INTO transactional_outbox"))).thenReturn(insert);
        when(connection.prepareStatement(startsWith("SELECT event_key"))).thenReturn(select);
        when(connection.prepareStatement(startsWith("UPDATE transactional_outbox SET delivery_status='leased'")))
                .thenReturn(update);
        when(insert.executeUpdate()).thenReturn(1);
        when(update.executeUpdate()).thenReturn(1);
        when(select.executeQuery()).thenReturn(row);
        when(row.next()).thenReturn(true, false);
        when(row.getString(1)).thenReturn(event.key());
        when(row.getString(2)).thenReturn(identity.type());
        when(row.getString(3)).thenReturn(identity.aggregateRef());
        when(row.getObject(4, Long.class)).thenReturn(identity.generation());
        when(row.getBytes(5)).thenReturn(event.payload());
        when(row.getString(6)).thenReturn(event.payloadHash());
        when(row.getString(7)).thenReturn("leased");
        when(row.getLong(8)).thenReturn(1L);
        when(row.getLong(9)).thenReturn(1L);
        when(row.getObject("lease_expires_at", LocalDateTime.class)).thenReturn(initiallyLeased);

        var store = new JdbcControlStore(() -> connection);
        store.transaction(tx -> {
            tx.enqueue(event, now);
            return null;
        });
        var reclaimed = store.claim(event.id(), now, now.plusSeconds(5), 3);

        verify(insert).setObject(1, event.id());
        verify(insert).setObject(2, event.key());
        verify(insert).setObject(3, identity.type());
        verify(insert).setObject(4, identity.aggregateRef());
        verify(insert).setObject(5, identity.generation());
        verify(insert).setBytes(6, event.payload());
        verify(insert).setObject(7, event.payloadHash());
        verify(select).setObject(1, event.id());
        verify(update).setObject(1, 2L);
        verify(update).setObject(2, 2L);
        verify(update).setObject(4, event.id());
        assertNotNull(reclaimed);
        assertEquals(event.id(), reclaimed.id());
        assertEquals(event.key(), reclaimed.key());
        assertEquals(identity.type(), reclaimed.type());
        assertEquals(identity.aggregateRef(), reclaimed.aggregateRef());
        assertEquals(identity.generation(), reclaimed.generation());
        assertEquals(event.payloadHash(), reclaimed.payloadHash());
        assertArrayEquals(event.payload(), reclaimed.payload());
        assertEquals(2L, reclaimed.fence());
    }

    @Test
    void jdbcOutboxRejectsInvalidClaimAndFinishArgumentsBeforeOpeningConnections() {
        var store = new JdbcControlStore(() -> {
            fail("Invalid arguments must be rejected before acquiring a physical connection");
            return null;
        });
        var now = Instant.parse("2026-12-08T00:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> store.claim("", now, now.plusSeconds(1), 1));
        assertThrows(IllegalArgumentException.class, () -> store.claim("row", now, now, 1));
        assertThrows(IllegalArgumentException.class, () -> store.claim("row", now, now.plusNanos(1), 1));
        assertThrows(IllegalArgumentException.class, () -> store.claim("row", now, now.plusSeconds(1), 0));

        var lease = new OutboxDelivery.Lease("row", "key", "sample", "aggregate", null,
                new byte[]{1}, "a".repeat(64), 1, 1, now.plusSeconds(5));
        assertThrows(IllegalArgumentException.class,
                () -> store.finish(lease, now, DeliveryState.PENDING, now.minusSeconds(1), "RETRY"));
        assertThrows(IllegalArgumentException.class,
                () -> store.finish(lease, now, DeliveryState.DEAD_LETTER, null, null));
    }

    @Test
    void recoveryEvidenceUsesAuthoritativeRecordAndAttemptCurrentReads() throws Exception {
        var scope = new ControlPlane.Scope("principal", "operation", "idempotency-key");
        var request = new ControlPlane.Request(scope, "b".repeat(64));
        var claim = new ControlPlane.Claim(request, "record-1", "attempt-1");
        var now = Instant.parse("2026-12-08T00:00:00Z");
        Connection connection = idleConnection();
        PreparedStatement recordSelect = mock(PreparedStatement.class);
        PreparedStatement attemptSelect = mock(PreparedStatement.class);
        ResultSet record = mock(ResultSet.class);
        ResultSet attempt = mock(ResultSet.class);
        when(connection.prepareStatement(startsWith("SELECT idempotency_record_id,request_hash,status"))).thenReturn(recordSelect);
        when(connection.prepareStatement(startsWith("SELECT attempt_id,idempotency_record_id,attempt_status"))).thenReturn(attemptSelect);
        when(recordSelect.executeQuery()).thenReturn(record);
        when(attemptSelect.executeQuery()).thenReturn(attempt);
        when(record.next()).thenReturn(true, false);
        when(record.getString(1)).thenReturn("record-1");
        when(record.getString(2)).thenReturn("b".repeat(64));
        when(record.getString(3)).thenReturn("processing");
        when(record.getString(4)).thenReturn("attempt-1");
        when(record.getLong(5)).thenReturn(1L);
        when(record.getObject("lease_expires_at", LocalDateTime.class))
                .thenReturn(LocalDateTime.ofInstant(now, ZoneOffset.UTC));
        when(attempt.next()).thenReturn(true, false);
        when(attempt.getString(1)).thenReturn("attempt-1");
        when(attempt.getString(2)).thenReturn("record-1");
        when(attempt.getString(3)).thenReturn("processing");
        when(attempt.getBoolean(4)).thenReturn(true);

        var evidence = new JdbcControlStore(() -> connection);
        assertEquals(ControlPlane.PriorTransaction.ENDED_WITHOUT_COMMIT, evidence.observe(claim));

        verify(recordSelect).setObject(1, "principal");
        verify(recordSelect).setObject(2, "operation");
        verify(recordSelect).setObject(3, "idempotency-key");
        verify(attemptSelect).setObject(1, "record-1");
        verify(attemptSelect).setObject(2, "attempt-1");
        var steps = inOrder(connection);
        steps.verify(connection).setAutoCommit(false);
        steps.verify(connection).commit();
        steps.verify(connection).close();
    }

    @Test
    void recoveryEvidenceDoesNotClassifyCommittedOrSupersededRecordAsUncommitted() throws Exception {
        var scope = new ControlPlane.Scope("principal", "operation", "idempotency-key");
        var claim = new ControlPlane.Claim(new ControlPlane.Request(scope, "b".repeat(64)),
                "record-1", "attempt-1");
        Connection connection = idleConnection();
        PreparedStatement recordSelect = mock(PreparedStatement.class);
        ResultSet record = mock(ResultSet.class);
        when(connection.prepareStatement(startsWith("SELECT idempotency_record_id,request_hash,status"))).thenReturn(recordSelect);
        when(recordSelect.executeQuery()).thenReturn(record);
        when(record.next()).thenReturn(true, false);
        when(record.getString(1)).thenReturn("record-1");
        when(record.getString(2)).thenReturn("b".repeat(64));
        when(record.getString(3)).thenReturn("succeeded");
        when(record.getString(4)).thenReturn("attempt-1");
        when(record.getLong(5)).thenReturn(1L);
        when(record.getObject("lease_expires_at", LocalDateTime.class)).thenReturn(null);

        assertEquals(ControlPlane.PriorTransaction.UNCONFIRMED,
                new JdbcControlStore(() -> connection).observe(claim));
        verify(connection, never()).prepareStatement(startsWith("SELECT attempt_id"));
        verify(connection).commit();
        verify(connection).close();
    }

    @Test
    void finishBindsPersistedIdentityAndUsesNoMatchAsAStaleOrMismatchedReceipt() throws Exception {
        var now = Instant.parse("2026-12-08T00:00:00Z");
        var lease = new OutboxDelivery.Lease("row-a", "key-a", "sample", "aggregate", null,
                new byte[]{1}, "a".repeat(64), 2, 3, now.plusSeconds(5));
        Connection connection = idleConnection();
        PreparedStatement stmt = mock(PreparedStatement.class);
        when(connection.prepareStatement(startsWith("UPDATE transactional_outbox"))).thenReturn(stmt);
        when(stmt.executeUpdate()).thenReturn(0);
        var store = new JdbcControlStore(() -> connection);

        assertFalse(store.finish(lease, now, DeliveryState.DELIVERED, null, null));

        verify(connection).prepareStatement(contains(
                "AND event_key=? AND event_type=? AND aggregate_ref=? AND aggregate_generation <=> ? AND payload_hash=?"));
        verify(stmt).setObject(5, lease.id());
        verify(stmt).setObject(6, lease.fence());
        verify(stmt).setObject(7, LocalDateTime.ofInstant(now, ZoneOffset.UTC));
        verify(stmt).setObject(8, lease.key());
        verify(stmt).setObject(9, lease.type());
        verify(stmt).setObject(10, lease.aggregateRef());
        verify(stmt).setObject(11, null);
        verify(stmt).setObject(12, lease.payloadHash());
    }

    @Test
    void retainedBusinessHandlesCannotExecuteAfterTransactionCallback() throws Exception {
        Connection physical = idleConnection();
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet result = mock(ResultSet.class);
        when(physical.prepareStatement("SELECT 1")).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(result);
        record BusinessHandles(ControlPlane.Transaction tx, Connection connection,
                               PreparedStatement statement, ResultSet result) {}
        var handles = new JdbcControlStore(() -> physical).transaction(tx -> {
            var view = tx.businessConnection();
            var prepared = view.prepareStatement("SELECT 1");
            return new BusinessHandles(tx, view, prepared, prepared.executeQuery());
        });

        assertThrows(SQLException.class, () -> handles.connection().prepareStatement("SELECT 2"));
        assertThrows(SQLException.class, () -> handles.statement().executeQuery());
        assertThrows(SQLException.class, () -> handles.result().next());
        assertThrows(SQLException.class, () -> handles.tx().lockRecord(new ControlPlane.Scope("p", "op", "key")));
        verify(physical, never()).prepareStatement("SELECT 2");
        verify(statement, times(1)).executeQuery();
        verifyNoInteractions(result);
    }

    @Test
    void businessJdbcCannotSendTransactionControlThroughStatementMethods() throws Exception {
        Connection physical = idleConnection();
        PreparedStatement statement = mock(PreparedStatement.class);
        when(physical.prepareStatement("SELECT 1")).thenReturn(statement);

        new JdbcControlStore(() -> physical).transaction(tx -> {
            Connection view = tx.businessConnection();
            assertThrows(SQLFeatureNotSupportedException.class, view::createStatement);
            assertThrows(SQLFeatureNotSupportedException.class, () -> view.prepareStatement("COMMIT"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> view.prepareStatement("SELECT 1; COMMIT"));
            try (var prepared = view.prepareStatement("SELECT 1")) {
                assertThrows(SQLFeatureNotSupportedException.class, () -> prepared.execute("COMMIT"));
                assertThrows(SQLFeatureNotSupportedException.class, () -> prepared.addBatch("ROLLBACK"));
            }
            return null;
        });

        verify(physical, never()).createStatement();
        verify(physical, never()).prepareStatement("COMMIT");
        verify(physical, never()).prepareStatement("SELECT 1; COMMIT");
        verify(statement, never()).execute(anyString());
        verify(statement, never()).addBatch(anyString());
        verify(physical).commit();
    }

    @Test
    void corruptHashIsDeadLetteredByTheClaimWithoutLeasing() throws Exception {
        var now = Instant.parse("2026-12-08T00:00:00Z");
        Connection physical = idleConnection();
        PreparedStatement select = mock(PreparedStatement.class);
        PreparedStatement mark = mock(PreparedStatement.class);
        ResultSet row = mock(ResultSet.class);
        when(physical.prepareStatement(startsWith("SELECT event_key"))).thenReturn(select);
        when(physical.prepareStatement(startsWith("UPDATE transactional_outbox SET delivery_status='dead_letter'")))
                .thenReturn(mark);
        when(select.executeQuery()).thenReturn(row);
        when(mark.executeUpdate()).thenReturn(1);
        when(row.next()).thenReturn(true, false);
        when(row.getString(1)).thenReturn("key");
        when(row.getString(2)).thenReturn("type");
        when(row.getString(3)).thenReturn("aggregate");
        when(row.getBytes(5)).thenReturn(new byte[]{1});
        when(row.getString(6)).thenReturn("not-a-digest");
        when(row.getString(7)).thenReturn("pending");
        when(row.getObject("next_attempt_at", LocalDateTime.class))
                .thenReturn(LocalDateTime.ofInstant(now, ZoneOffset.UTC));

        assertNull(new JdbcControlStore(() -> physical).claim("outbox-row", now, now.plusSeconds(1), 3));

        verify(mark).setObject(1, "PAYLOAD_INTEGRITY");
        verify(mark).setObject(2, "outbox-row");
        verify(physical, never()).prepareStatement(startsWith("UPDATE transactional_outbox SET delivery_status='leased'"));
        verify(physical).commit();
    }

    private static Connection idleConnection() throws SQLException {
        Connection connection = mock(Connection.class);
        when(connection.getAutoCommit()).thenReturn(true);
        return connection;
    }
}
