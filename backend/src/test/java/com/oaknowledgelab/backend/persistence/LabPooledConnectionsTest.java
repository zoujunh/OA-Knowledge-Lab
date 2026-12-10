package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import java.net.URI;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static com.oaknowledgelab.backend.persistence.LabVerifiedConnectionsTest.fingerprint;
import static com.oaknowledgelab.backend.persistence.LabVerifiedConnectionsTest.session;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LabPooledConnectionsTest {
    @Test
    void replacementGoesThroughNewPhysicalAdmissionAndEveryBorrowChecksSession() throws Exception {
        var expected = fingerprint();
        var physicalA = session(expected, () -> 10L);
        var physicalB = session(expected, () -> 11L);
        var source = mock(LabVerifiedConnections.PhysicalSource.class);
        when(source.open()).thenReturn(physicalA, physicalB);
        var origin = mock(LabVerifiedConnections.OriginEvidence.class);
        when(origin.matches(any(Connection.class), anyLong(), anyString())).thenReturn(true);
        var vendor = mock(LabPooledConnections.Pool.class);
        var dataSource = new AtomicReference<DataSource>();
        try (var candidate = new LabPooledConnections(new LabVerifiedConnections(source, expected, origin),
                ds -> { dataSource.set(ds); return vendor; })) {
            Connection first = dataSource.get().getConnection();
            when(vendor.borrow()).thenReturn(first);
            assertSame(first, candidate.open());
            assertSame(first, candidate.open());

            Connection replacement = dataSource.get().getConnection();
            when(vendor.borrow()).thenReturn(replacement);
            assertSame(replacement, candidate.open());
            verify(source, times(2)).open();
            verify(origin, times(3)).matches(any(Connection.class), eq(10L), eq(expected.get("login_identity")));
            verify(origin, times(2)).matches(any(Connection.class), eq(11L), eq(expected.get("login_identity")));
            verify(vendor, never()).evict(any());
        }
        verify(vendor).close();
    }

    @Test
    void driftEvictsTheLeaseAndNeverReturnsIt() throws Exception {
        var expected = fingerprint();
        var id = new AtomicLong(10L);
        var physical = session(expected, id::get);
        var vendor = mock(LabPooledConnections.Pool.class);
        var dataSource = new AtomicReference<DataSource>();
        try (var candidate = new LabPooledConnections(
                new LabVerifiedConnections(() -> physical, expected, (connection, session, user) -> true),
                ds -> { dataSource.set(ds); return vendor; })) {
            Connection tagged = dataSource.get().getConnection();
            when(vendor.borrow()).thenReturn(tagged);
            id.incrementAndGet();
            assertThrows(SQLException.class, candidate::open);
            verify(vendor).evict(tagged);
        }
    }

    @Test
    void ordinaryProxyIsRejectedAndFailedEvictionClosesPool() throws Exception {
        var vendor = mock(LabPooledConnections.Pool.class);
        Connection unverified = mock(Connection.class);
        when(vendor.borrow()).thenReturn(unverified);
        doThrow(new SQLException("fixture eviction failure")).when(vendor).evict(unverified);

        var candidate = new LabPooledConnections(new LabVerifiedConnections(
                () -> fail("Borrowing a foreign proxy must not open a replacement"),
                fingerprint(), (connection, session, user) -> fail("No verified physical token")), ds -> vendor);

        var rejected = assertThrows(SQLException.class, candidate::open);
        assertEquals(1, rejected.getSuppressed().length);
        assertThrows(SQLException.class, candidate::open);
        verify(vendor, times(1)).borrow();
        verify(vendor).close();
        verify(unverified, never()).prepareStatement(anyString());
    }

    @Test
    void invalidPhysicalFingerprintStopsAdmissionBeforeThePoolCanBorrowIt() throws Exception {
        var expected = fingerprint();
        var wrong = fingerprint();
        wrong.put("schema_name", "fixture_mismatch");
        Connection physical = session(wrong, () -> 10L);
        var dataSource = new AtomicReference<DataSource>();
        var vendor = mock(LabPooledConnections.Pool.class);
        try (var candidate = new LabPooledConnections(
                new LabVerifiedConnections(() -> physical, expected, (connection, session, user) -> true),
                ds -> { dataSource.set(ds); return vendor; })) {
            assertThrows(SQLException.class, () -> dataSource.get().getConnection());
            verify(physical).close();
            verify(vendor, never()).borrow();
        }
    }

    @Test
    void sourceRejectsLegacyPortsAndCallsOnlyTheExplicitDriver() throws Exception {
        var driver = mock(Driver.class);
        var trust = URI.create("file:///fixture/lab-trust.p12");
        assertThrows(IllegalArgumentException.class, () -> new LabMysqlSource(driver, 3306, "lab_fixture",
                "lab_user", () -> "fixture-value", trust, () -> "", 1500, 2500));
        verifyNoInteractions(driver);

        Connection physical = mock(Connection.class);
        when(driver.connect(eq("jdbc:mysql://127.0.0.1:3307/lab_fixture"), any(Properties.class)))
                .thenAnswer(args -> {
                    Properties props = args.getArgument(1);
                    assertEquals("VERIFY_IDENTITY", props.getProperty("sslMode"));
                    assertEquals("false", props.getProperty("autoReconnect"));
                    assertEquals("false", props.getProperty("fallbackToSystemTrustStore"));
                    assertEquals("false", props.getProperty("allowMultiQueries"));
                    assertEquals("1500", props.getProperty("connectTimeout"));
                    assertEquals("2500", props.getProperty("socketTimeout"));
                    assertEquals("lab_user", props.getProperty("user"));
                    return physical;
                });
        var source = new LabMysqlSource(driver, 3307, "lab_fixture", "lab_user",
                () -> "fixture-value", trust, () -> "", 1500, 2500);

        assertSame(physical, source.open());
        verify(driver, times(1)).connect(anyString(), any(Properties.class));
    }
}
