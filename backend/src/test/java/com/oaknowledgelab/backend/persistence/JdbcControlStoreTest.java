package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JdbcControlStoreTest {
    @Test
    void commitsOnceAndClosesTheVerifiedConnection() throws Exception {
        Connection connection = idleConnection();
        String result = new JdbcControlStore(() -> connection).transaction(tx -> {
            assertSame(connection, tx.businessConnection());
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

    private static Connection idleConnection() throws SQLException {
        Connection connection = mock(Connection.class);
        when(connection.getAutoCommit()).thenReturn(true);
        return connection;
    }
}
