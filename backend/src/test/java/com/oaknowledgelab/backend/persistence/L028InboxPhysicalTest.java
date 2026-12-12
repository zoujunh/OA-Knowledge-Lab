package com.oaknowledgelab.backend.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "OA_L028_RUN_MYSQL", matches = "true")
public class L028InboxPhysicalTest {
    private static final String SCOPE = JdbcTransactionalInbox.SYNTHETIC_SCOPE;
    private static final String HASH = "a".repeat(64);
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 0, 0);
    private static final String INSERT = """
            INSERT INTO transactional_inbox
             (inbox_entry_id,consumer_scope,event_key,event_type,aggregate_ref,immutable_event_ref,
              aggregate_generation,payload_hash,envelope_schema,disposition,effect_ref,received_at,completed_at)
            VALUES (?,?,?,'l028-shape','l028-aggregate','l028-authority',?,?,'oa-outbox-event/v1',?,?,?,?)
            """;

    @Test
    void checksRejectIndependentPhysicalShapeMutations() throws Exception {
        checkPhysicalShapes(receiver());
    }

    public static void checkPhysicalShapes(JdbcControlStore.VerifiedConnections source) throws Exception {
        try (var c = source.open()) {
            String key = "l028-invalid-" + UUID.randomUUID();
            reject(c, "ck_64_4", "A022.synthetic_receiver", key, 1L, HASH, "stale", null, START);
            reject(c, "ck_64_4", SCOPE + " ", key, 1L, HASH, "stale", null, START);
            reject(c, "ck_64_6", SCOPE, key + " ", 1L, HASH, "stale", null, START);
            reject(c, "ck_64_5", SCOPE, key, 1L, HASH.toUpperCase(java.util.Locale.ROOT), "stale", null, START);
            reject(c, "ck_64_1", SCOPE, key, 9_007_199_254_740_992L, HASH, "stale", null, START);
            reject(c, "ck_64_3", SCOPE, key, 1L, HASH, "stale", "forbidden-effect", START);
            reject(c, "ck_64_3", SCOPE, key, 1L, HASH, "applied", null, START);
            reject(c, "ck_64_3", SCOPE, key, 1L, HASH, "Stale", null, START);
            reject(c, "ck_64_9", SCOPE, key, 1L, HASH, "stale", null, START.minusSeconds(1));
        }
    }

    @Test
    void realUniqueKeyAndPrimaryKeyConflictsAreDistinguishable() throws Exception {
        checkPhysicalKeys(receiver());
    }

    public static void checkPhysicalKeys(JdbcControlStore.VerifiedConnections source) throws Exception {
        String id = UUID.randomUUID().toString();
        String key = "l028-physical-" + id;
        try (var c = source.open()) {
            c.setAutoCommit(false);
            try {
                assertEquals(1, insert(c, id, SCOPE, key, null, HASH, "stale", null, START));
                assertEquals(1, insert(c, UUID.randomUUID().toString(), "b08.search_index_cleanup",
                        key, null, HASH, "stale", null, START));
                SQLException unique = assertThrows(SQLException.class, () ->
                        insert(c, UUID.randomUUID().toString(), SCOPE, key, null, HASH, "stale", null, START));
                assertEquals(1062, unique.getErrorCode());
                assertTrue(unique.getMessage().contains("transactional_inbox.uk_1"));
                System.out.println("INBOX-UK physical duplicate = 1062 transactional_inbox.uk_1");
                SQLException primary = assertThrows(SQLException.class, () ->
                        insert(c, id, SCOPE, key + "-other", null, HASH, "stale", null, START));
                assertEquals(1062, primary.getErrorCode());
                assertTrue(primary.getMessage().contains("transactional_inbox.PRIMARY"));
                System.out.println("INBOX-PK physical duplicate = 1062 transactional_inbox.PRIMARY");
            } finally {
                c.rollback();
            }
        }
        try (var c = source.open()) {
            assertEquals(0, JdbcControlStore.<Integer>query(c,
                    "SELECT COUNT(*) FROM transactional_inbox WHERE event_key=?", row -> row.getInt(1), key));
            System.out.println("INBOX-PHYSICAL rollback readback = 0");
        }
    }

    private static LabVerifiedConnections receiver() throws SQLException {
        return L028DictionaryTest.verified("oa_l028_receiver", "OA_L028_RECEIVER_SECRET");
    }

    private static void reject(Connection c, String constraint, String scope, String key, Long generation,
                               String hash, String disposition, String effect, LocalDateTime finished) {
        var failure = assertThrows(SQLException.class, () ->
                insert(c, UUID.randomUUID().toString(), scope, key, generation, hash, disposition, effect, finished));
        assertEquals(3819, failure.getErrorCode());
        assertTrue(failure.getMessage().contains(constraint));
        System.out.printf("INBOX-CHECK %s errno=%d sqlstate=%s%n", constraint, failure.getErrorCode(), failure.getSQLState());
    }

    private static int insert(Connection c, String id, String scope, String key, Long generation,
                              String hash, String disposition, String effect, LocalDateTime finished) throws SQLException {
        return JdbcControlStore.update(c, INSERT, id, scope, key, generation, hash, disposition, effect, START, finished);
    }
}
