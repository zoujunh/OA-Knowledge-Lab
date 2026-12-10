package com.oaknowledgelab.backend.persistence;

import javax.sql.DataSource;

import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/** Admits and rechecks each pool lease against its tagged physical session. */
public final class LabPooledConnections implements JdbcControlStore.VerifiedConnections, AutoCloseable {
    public interface Pool extends AutoCloseable {
        Connection borrow() throws SQLException;

        /** Permanently evicts this checked-out handle. Must not return it to the shared idle queue. */
        void evict(Connection connection) throws SQLException;

        @Override
        void close() throws SQLException;
    }

    @FunctionalInterface
    public interface PoolFactory {
        /** The only data source the pool may use, including for replacements and reconnects. */
        Pool create(DataSource verifiedPhysicalDataSource) throws SQLException;
    }

    private interface PhysicalToken {
        Object owner();
        long sessionId();
    }

    private final Object owner = new Object();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final Pool pool;
    private final LabVerifiedConnections verifier;
    private final int loginTimeoutSeconds;

    public LabPooledConnections(LabVerifiedConnections verifier, PoolFactory factory) throws SQLException {
        this(verifier, factory, 0);
    }

    LabPooledConnections(LabVerifiedConnections verifier, PoolFactory factory, int loginTimeoutSeconds)
            throws SQLException {
        this.verifier = Objects.requireNonNull(verifier);
        this.loginTimeoutSeconds = loginTimeoutSeconds;
        this.pool = Objects.requireNonNull(factory.create(new PhysicalDataSource()));
    }

    @Override
    public Connection open() throws SQLException {
        if (closed.get()) throw new SQLException("Lab pool is closed");
        Connection lease = pool.borrow();
        if (lease == null) throw new SQLException("Lab pool returned no lease");
        try {
            // An arbitrary pool proxy is insufficient. It must expose the marker created at
            // physical connection admission, and the borrowed session must still match it.
            PhysicalToken token = lease.unwrap(PhysicalToken.class);
            if (token == null || token.owner() != owner || verifier.verifySession(lease) != token.sessionId()
                    || closed.get()) {
                throw new SQLException("Lab pooled handle is not bound to the verified physical session");
            }
            return lease;
        } catch (SQLException | RuntimeException | Error failure) {
            try {
                pool.evict(lease);
            } catch (SQLException | RuntimeException evictionFailure) {
                if (failure != evictionFailure) failure.addSuppressed(evictionFailure);
                // Do not return the suspect lease to the pool. Stop all further borrows if
                // the vendor adapter could not prove eviction.
                try {
                    close();
                } catch (SQLException | RuntimeException closeFailure) {
                    if (failure != closeFailure) failure.addSuppressed(closeFailure);
                }
            }
            throw failure;
        }
    }

    @Override
    public void close() throws SQLException {
        if (closed.compareAndSet(false, true)) pool.close();
    }

    private Connection tagged() throws SQLException {
        var verified = verifier.openVerified();
        Connection delegate = verified.connection();
        try {
            return (Connection) Proxy.newProxyInstance(LabPooledConnections.class.getClassLoader(),
                    new Class<?>[]{Connection.class, PhysicalToken.class}, (proxy, method, args) -> {
                        if (method.getDeclaringClass() == PhysicalToken.class) {
                            return method.getName().equals("owner") ? owner : verified.id();
                        }
                        if (method.getDeclaringClass() == Object.class) {
                            return switch (method.getName()) {
                                case "toString" -> "LabVerifiedPhysicalConnection";
                                case "hashCode" -> System.identityHashCode(proxy);
                                case "equals" -> proxy == args[0];
                                default -> throw new AssertionError(method.getName());
                            };
                        }
                        if ("unwrap".equals(method.getName()) && ((Class<?>) args[0]).isInstance(proxy)) {
                            return proxy;
                        }
                        if ("isWrapperFor".equals(method.getName()) && ((Class<?>) args[0]).isInstance(proxy)) {
                            return true;
                        }
                        try {
                            return method.invoke(delegate, args);
                        } catch (InvocationTargetException failure) {
                            throw failure.getCause();
                        }
                    });
        } catch (RuntimeException | Error failure) {
            try {
                delegate.close();
            } catch (SQLException | RuntimeException closeFailure) {
                if (failure != closeFailure) failure.addSuppressed(closeFailure);
            }
            throw failure;
        }
    }

    private final class PhysicalDataSource implements DataSource {
        @Override public Connection getConnection() throws SQLException {
            if (closed.get()) throw new SQLException("Lab pool is closed");
            return tagged();
        }

        @Override public Connection getConnection(String username, String password) throws SQLException {
            throw new SQLFeatureNotSupportedException("Lab pool uses a single externally injected identity");
        }

        @Override public PrintWriter getLogWriter() { return null; }
        @Override public void setLogWriter(PrintWriter out) throws SQLException {
            if (out != null) throw new SQLFeatureNotSupportedException("Lab connection logging is managed externally");
        }
        @Override public int getLoginTimeout() { return loginTimeoutSeconds; }
        @Override public void setLoginTimeout(int seconds) throws SQLException {
            if (seconds != loginTimeoutSeconds) {
                throw new SQLFeatureNotSupportedException("Set the timeout on the Lab driver source");
            }
        }
        @Override public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            throw new SQLFeatureNotSupportedException();
        }
        @Override public boolean isWrapperFor(Class<?> type) { return type.isInstance(this); }
        @Override public <T> T unwrap(Class<T> type) throws SQLException {
            if (isWrapperFor(type)) return type.cast(this);
            throw new SQLFeatureNotSupportedException("Unwrapping the Lab data source is prohibited");
        }
    }
}
