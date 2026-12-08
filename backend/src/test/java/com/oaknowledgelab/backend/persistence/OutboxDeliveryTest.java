package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.oaknowledgelab.backend.persistence.OutboxDelivery.*;
import static org.junit.jupiter.api.Assertions.*;

class OutboxDeliveryTest {
    @Test
    void repeatedSendUsesSameKeyAndReceiverAppliesOnce() throws Exception {
        var storage = new FakeStore();
        // In-memory HashSet test double verifies sender retry & event_key reuse only; not persistent deduplication.
        Set<String> receiverKeys = new HashSet<>();
        var clock = Clock.fixed(Instant.parse("2026-12-08T00:00:00Z"), ZoneOffset.UTC);
        var pump = new OutboxDelivery(storage, event ->
                receiverKeys.add(event.key()) ? Acknowledgement.APPLIED : Acknowledgement.DUPLICATE,
                new Policy(Duration.ofSeconds(5), Duration.ofSeconds(1), 3), clock);
        assertFalse(pump.deliver("event"));
        assertTrue(pump.deliver("event"));
        assertEquals(Set.of("stable"), receiverKeys);
        assertEquals(DeliveryState.DELIVERED, storage.state);
        assertEquals(2, storage.attempts);
    }

    @Test
    void uncertainReceiverFailureDoesNotMarkDelivered() {
        var storage = new FakeStore();
        var pump = new OutboxDelivery(storage, event -> { throw new SQLException("fixture disconnect"); },
                new Policy(Duration.ofSeconds(5), Duration.ZERO, 2), Clock.systemUTC());
        assertThrows(SQLException.class, () -> pump.deliver("event"));
        assertNull(storage.state);
    }

    private static final class FakeStore implements Store {
        final OutboxEvent event = OutboxEvent.prepare("event", new OutboxEvent.Identity("sample", "ref", 1L, "stable"),
                Map.of(), new OutboxEvent.Admission() {
                    @Override public String stableKey(OutboxEvent.Identity i) { return i.immutableEventRef(); }
                    @Override public byte[] validateAndEncode(OutboxEvent.Identity i, Map<String, ?> m) {
                        return new byte[]{1, 2, 3};
                    }
                });
        DeliveryState state;
        long attempts;

        @Override public Lease claim(String id, Instant now, Instant expiresAt, long maxAttempts) {
            return new Lease(id, event.key(), "sample", "ref", 1L, event.payload(),
                    event.payloadHash(), ++attempts, attempts, expiresAt);
        }
        @Override public boolean finish(Lease lease, Instant now, DeliveryState next, Instant retryAt, String reason) {
            if (lease.fence() == 1) return false; // acknowledgement lost before updating sender state
            state = next;
            return true;
        }
    }
}
