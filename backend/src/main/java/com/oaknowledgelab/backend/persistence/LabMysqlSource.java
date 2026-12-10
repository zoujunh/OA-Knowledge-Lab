package com.oaknowledgelab.backend.persistence;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

/** Single-endpoint Connector/J source. No DriverManager fallback or pooled delegate. */
public final class LabMysqlSource implements LabVerifiedConnections.PhysicalSource {
    @FunctionalInterface
    public interface Secret {
        /** Resolve from the approved local secret provider at connection open. */
        String read() throws SQLException;
    }

    private final Driver driver;
    private final String url;
    private final String user;
    private final Secret password;
    private final String trustStoreUrl;
    private final Secret trustStorePassword;
    private final int connectTimeoutMillis;
    private final int socketTimeoutMillis;

    public LabMysqlSource(Driver driver, int port, String schema, String user, Secret password,
                          java.net.URI trustStore, Secret trustStorePassword,
                          int connectTimeoutMillis, int socketTimeoutMillis) {
        if (port < 1 || port > 65535 || port == 3306 || port == 33060
                || schema == null || !schema.matches("[A-Za-z0-9_]{1,64}")
                || user == null || !user.matches("[A-Za-z0-9_]{1,32}")
                || user.equalsIgnoreCase("root") || user.equalsIgnoreCase("admin")
                || connectTimeoutMillis < 1 || socketTimeoutMillis < 1) {
            throw new IllegalArgumentException("Invalid explicit Lab endpoint, identity or timeout");
        }
        if (trustStore == null || !"file".equals(trustStore.getScheme())
                || trustStore.getAuthority() != null || trustStore.getQuery() != null
                || trustStore.getFragment() != null || trustStore.getPath() == null
                || !trustStore.getPath().startsWith("/")) {
            throw new IllegalArgumentException("The Lab trust store must be an explicit local file URI");
        }
        this.driver = Objects.requireNonNull(driver);
        this.url = "jdbc:mysql://127.0.0.1:" + port + "/" + schema;
        this.user = user;
        this.password = Objects.requireNonNull(password);
        this.trustStoreUrl = trustStore.toASCIIString();
        this.trustStorePassword = Objects.requireNonNull(trustStorePassword);
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.socketTimeoutMillis = socketTimeoutMillis;
    }

    @Override
    public Connection open() throws SQLException {
        String value = password.read();
        String trustPassword = trustStorePassword.read();
        if (value == null || value.isEmpty() || trustPassword == null) {
            throw new SQLException("A Lab secret is unavailable");
        }
        var properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", value);
        properties.setProperty("sslMode", "VERIFY_IDENTITY");
        properties.setProperty("fallbackToSystemTrustStore", "false");
        properties.setProperty("trustCertificateKeyStoreUrl", trustStoreUrl);
        properties.setProperty("trustCertificateKeyStoreType", "PKCS12");
        properties.setProperty("trustCertificateKeyStorePassword", trustPassword);
        properties.setProperty("autoReconnect", "false");
        properties.setProperty("allowPublicKeyRetrieval", "false");
        properties.setProperty("allowMultiQueries", "false");
        properties.setProperty("allowLoadLocalInfile", "false");
        properties.setProperty("connectionTimeZone", "+00:00");
        properties.setProperty("forceConnectionTimeZoneToSession", "true");
        properties.setProperty("characterEncoding", "UTF-8");
        properties.setProperty("characterSetResults", "UTF-8");
        properties.setProperty("connectionCollation", "utf8mb4_0900_ai_ci");
        properties.setProperty("connectTimeout", Integer.toString(connectTimeoutMillis));
        properties.setProperty("socketTimeout", Integer.toString(socketTimeoutMillis));
        Connection result;
        try {
            result = driver.connect(url, properties);
        } catch (SQLException failure) {
            throw new SQLException("The configured Lab driver could not connect to its explicit endpoint",
                    failure.getSQLState(), failure.getErrorCode());
        }
        if (result == null) throw new SQLException("The configured driver rejected the Lab endpoint");
        return result;
    }
}
