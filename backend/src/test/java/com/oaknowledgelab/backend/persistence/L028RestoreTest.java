package com.oaknowledgelab.backend.persistence;

import java.nio.file.Path;
import java.sql.Connection;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "OA_L028_RUN_RESTORE", matches = "true")
class L028RestoreTest {
    @Test
    void restoredReceiverReopensInIndependentJvm() throws Exception {
        String executable = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        var worker = new ProcessBuilder(executable, "-cp", classpath, L028RestoreTest.class.getName())
                .redirectErrorStream(true).start();
        try {
            assertTrue(worker.waitFor(20, java.util.concurrent.TimeUnit.SECONDS), "Receiver JVM timed out");
            String output = new String(worker.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertEquals(0, worker.exitValue(), output);
            assertTrue(output.contains("RESTORE receipt=applied"), output);
            assertTrue(output.contains("RESTORE receipt=stale"), output);
            System.out.printf("INBOX-15 independent JVM pid=%d parent=%d%n%s", worker.pid(),
                    ProcessHandle.current().pid(), output);
        } finally {
            if (worker.isAlive()) worker.destroyForcibly();
        }
    }

    public static void main(String[] args) throws Exception {
        verifyRecoveredEffects();
    }

    @Test
    void restoredReceiptsAndEffectsRemainAuthoritative() throws Exception {
        verifyRecoveredEffects();
        var read = restoreReader();
        try (var connection = read.open(); var sql = connection.createStatement()) {
            A022DictionaryTest.exportDictionary(sql,
                    Path.of(System.getenv("OA_L028_EVIDENCE_DIR"), "RESTORE_PHYSICAL_DICTIONARY.json"));
        }
    }

    private static LabVerifiedConnections restoreReader() throws java.sql.SQLException {
        return L028DictionaryTest.verified("oa_knowledge_lab_a022_l028_restore",
                "oa_l028_restore_reader", "OA_L028_RESTORE_SECRET");
    }

    private static void verifyRecoveredEffects() throws Exception {
        var read = restoreReader();
        var receiver = new JdbcTransactionalInbox(read, read, JdbcTransactionalInbox.SYNTHETIC_SCOPE,
                L028ReceiverMysqlTest.TYPE, L028ReceiverMysqlTest.ADMISSION, new JdbcTransactionalInbox.Domain() {
            @Override public long lockAuthority(Connection tx, OutboxEvent.PersistedPayload event) {
                throw new AssertionError("Restored terminal receipt must precede the domain lock");
            }

            @Override public String apply(Connection tx, OutboxEvent.PersistedPayload event) {
                throw new AssertionError("Restored terminal receipt must not reapply the effect");
            }
        }, 1);
        for (String disposition : new String[]{"applied", "stale"}) {
            OutboxDelivery.Lease event;
            try (var connection = read.open()) {
                event = JdbcControlStore.query(connection, """
                        SELECT o.outbox_event_id,o.event_key,o.event_type,o.aggregate_ref,o.aggregate_generation,
                               o.payload_bytes,o.payload_hash
                        FROM transactional_inbox i INNER JOIN transactional_outbox o ON o.event_key=i.event_key
                        WHERE i.consumer_scope=? AND i.disposition=? ORDER BY i.event_key LIMIT 1
                        """, row -> new OutboxDelivery.Lease(row.getString(1), row.getString(2), row.getString(3),
                        row.getString(4), row.getObject(5, Long.class), row.getBytes(6), row.getString(7),
                        1, 1, Instant.now().plusSeconds(15)),
                        JdbcTransactionalInbox.SYNTHETIC_SCOPE, disposition);
                assertNotNull(event);
                String status = JdbcControlStore.query(connection, """
                        SELECT g.status FROM search_index_generation g
                        INNER JOIN transactional_inbox i ON g.index_generation_id=i.effect_ref
                        WHERE i.event_key=? AND i.consumer_scope=?
                        """, row -> row.getString(1), event.key(), JdbcTransactionalInbox.SYNTHETIC_SCOPE);
                assertEquals(disposition.equals("applied") ? "stale" : null, status);
            }
            assertEquals(disposition.equals("applied") ? OutboxDelivery.Acknowledgement.DUPLICATE
                    : OutboxDelivery.Acknowledgement.STALE, receiver.receiveOnce(event));
            System.out.printf("RESTORE receipt=%s same_resource_effect_readback=PASS%n", disposition);
        }
    }
}
