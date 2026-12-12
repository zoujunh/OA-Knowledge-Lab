package com.oaknowledgelab.backend.readiness;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;

/** Checks the complete staged classpath without credentials or a database connection. */
final class M1StagedPreflight {
    private M1StagedPreflight() {}

    static Path verify(Path stage) throws Exception {
        stage = stage.toRealPath();
        Path classes = stage.resolve("classes");
        Path libs = stage.resolve("lib");
        Set<Path> expected = new HashSet<>();
        expected.add(classes);
        try (var files = Files.list(libs)) {
            for (var jar : files.toList()) {
                if (!jar.getFileName().toString().endsWith(".jar")) throw new IOException("Unexpected library");
                try (var zip = new ZipFile(jar.toFile())) {
                    if (zip.size() == 0) throw new IOException("Empty JAR");
                }
                expected.add(jar);
            }
        }
        var actual = new HashSet<Path>();
        for (var entry : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) {
            Path value = Path.of(entry).toAbsolutePath().normalize();
            if (!value.equals(value.toRealPath()) || !actual.add(value)) throw new IOException("Aliased classpath");
        }
        if (!actual.equals(expected) || expected.size() != 11) throw new IOException("Staged classpath differs");
        var manifest = new HashMap<Path, String>();
        for (var line : Files.readAllLines(stage.resolve("classpath.sha256"))) {
            String[] parts = line.split("  ", 2);
            if (parts.length != 2 || !parts[0].matches("[0-9a-f]{64}")) throw new IOException("Invalid manifest");
            Path file = stage.resolve(parts[1]).normalize();
            if ((!file.startsWith(classes) && !file.startsWith(libs)) || manifest.put(file, parts[0]) != null) {
                throw new IOException("Invalid manifest entry");
            }
        }
        var present = new HashSet<Path>();
        for (var dir : List.of(classes, libs)) {
            try (var tree = Files.walk(dir)) {
                for (var file : tree.filter(Files::isRegularFile).toList()) {
                    if (!file.equals(file.toRealPath())) throw new IOException("Aliased staged file");
                    present.add(file);
                    var digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
                    if (!digest.equals(manifest.get(file))) throw new IOException("Staged hash differs: " + file.getFileName());
                }
            }
        }
        if (!present.equals(manifest.keySet())) throw new IOException("Staged file missing");
        String root = "com.oaknowledgelab.backend.";
        for (String name : List.of(root+"persistence.JdbcTransactionalInbox$Domain", root+"persistence.M1JdbcAdapter",
                root+"persistence.OutboxEvent", root+"persistence.L028ReceiverMysqlTest$Fixture", root+"readiness.M1JointMysqlRuntimeTest",
                root+"readiness.M1AuthorityCases", root+"readiness.JdbcReadOnlyAuthority",
                "com.fasterxml.jackson.databind.ObjectMapper", "com.mysql.cj.jdbc.Driver", "com.zaxxer.hikari.HikariDataSource", "org.slf4j.LoggerFactory",
                "org.junit.jupiter.api.Assertions", "org.opentest4j.AssertionFailedError",
                "org.apiguardian.api.API", "org.junit.platform.commons.JUnitException")) {
            Class<?> type = Class.forName(name, name.equals(root+"persistence.OutboxEvent"), M1StagedPreflight.class.getClassLoader());
            Path source = Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath();
            if (!expected.contains(source) || name.startsWith(root) && !source.equals(classes)) {
                throw new IOException("Unexpected class origin: " + name);
            }
            type.getDeclaredMethods();
            type.getDeclaredConstructors();
        }
        return stage;
    }
}
