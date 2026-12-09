package com.oaknowledgelab.backend.persistence;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.oaknowledgelab.backend.persistence.OutboxDelivery.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OutboxDeliveryTest {
    private static final Instant NOW = Instant.parse("2026-12-08T00:00:00Z");
    private static final Policy POLICY = new Policy(Duration.ofSeconds(5), Duration.ofSeconds(1), 3);

    @Test
    void conflictUsesTheLeaseThatReceivedIt() throws Exception {
        var event = event("conflict-row", "conflict-ref");
        var expiredFence = lease(event, 1);
        var currentFence = lease(event, 2);
        var store = mock(Store.class);
        when(store.claim(event.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(expiredFence, currentFence);
        when(store.finish(currentFence, NOW, DeliveryState.DEAD_LETTER, null, "INBOX_CONFLICT")).thenReturn(true);
        var delivery = new OutboxDelivery(store, ignored -> Acknowledgement.CONFLICT,
                POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertFalse(delivery.deliver(event.id()));
        assertTrue(delivery.deliver(event.id()));
        verify(store).finish(expiredFence, NOW, DeliveryState.DEAD_LETTER, null, "INBOX_CONFLICT");
        verify(store).finish(currentFence, NOW, DeliveryState.DEAD_LETTER, null, "INBOX_CONFLICT");
    }

    @Test
    void receiverAdmissionFailureUsesThePayloadIntegrityReason() throws Exception {
        var event = event("bad-admission", "admission-ref");
        var lease = lease(event, 1);
        var store = mock(Store.class);
        when(store.claim(event.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(lease);
        when(store.finish(lease, NOW, DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY")).thenReturn(true);
        var delivery = new OutboxDelivery(store, ignored -> {
            throw new PayloadIntegrityFailure(new IllegalArgumentException("Invalid stable key"));
        }, POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertTrue(delivery.deliver(event.id()));
        verify(store).finish(lease, NOW, DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY");
    }

    @Test
    void retryKeepsThePersistedProjectionAndUsesTheNewFence() throws Exception {
        var event = event("row-a", "ref-a");
        var first = lease(event, 1);
        var second = lease(event, 2);
        Store storage = mock(Store.class);
        when(storage.claim(event.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(first, second);
        when(storage.finish(first, NOW, DeliveryState.PENDING, NOW.plusSeconds(1), "RETRY")).thenReturn(true);
        when(storage.finish(second, NOW, DeliveryState.DELIVERED, null, null)).thenReturn(true);
        AtomicReceiver receiver = mock(AtomicReceiver.class);
        when(receiver.receiveOnce(first)).thenReturn(Acknowledgement.RETRY);
        when(receiver.receiveOnce(second)).thenReturn(Acknowledgement.DUPLICATE);
        var pump = new OutboxDelivery(storage, receiver, POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertTrue(pump.deliver(event.id()));
        assertTrue(pump.deliver(event.id()));

        // The receiver acknowledgement is a script. This checks the sender, not receiver deduplication.
        var calls = inOrder(receiver, storage);
        calls.verify(receiver).receiveOnce(first);
        calls.verify(storage).finish(first, NOW, DeliveryState.PENDING, NOW.plusSeconds(1), "RETRY");
        calls.verify(receiver).receiveOnce(second);
        calls.verify(storage).finish(second, NOW, DeliveryState.DELIVERED, null, null);
        assertEquals(first.key(), second.key());
        assertEquals(first.payloadHash(), second.payloadHash());
        assertArrayEquals(first.payload(), second.payload());
        assertNotEquals(first.fence(), second.fence());
    }

    @Test
    void persistedEnvelopeCarriesImmutableIdentityAndRejectsProjectionMismatch() throws Exception {
        var event = event("row-a", "immutable-ref-a");
        var persisted = OutboxEvent.decodePayload(event.payload());
        assertEquals(event.key(), persisted.eventKey());
        assertEquals(event.identity(), persisted.identity());
        assertEquals(event.identity().immutableEventRef(), lease(event, 1).immutableEventRef());
        assertArrayEquals(new byte[]{1, 2, 3}, persisted.metadataBytes());

        String normalizedJson = """
                {
                  "metadataBase64": "AQID",
                  "immutableEventRef": "immutable-ref-a",
                  "aggregateGeneration": 1,
                  "aggregateRef": "aggregate",
                  "eventType": "sample",
                  "eventKey": "key-for-immutable-ref-a",
                  "schema": "oa-outbox-event/v1"
                }
                """;
        byte[] normalizedBytes = normalizedJson.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        var normalized = OutboxEvent.decodePayload(normalizedBytes);
        assertEquals(persisted.identity(), normalized.identity());
        assertNotEquals(event.payloadHash(), OutboxEvent.payloadHash(normalizedBytes),
                "The persisted MEDIUMBLOB hash covers exact bytes, including JSON formatting");
        byte[] changedMetadata = normalizedJson.replace("AQID", "AQIE")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertNotEquals(event.payloadHash(), OutboxEvent.payloadHash(changedMetadata));
        assertThrows(IllegalArgumentException.class,
                () -> OutboxEvent.decodePayload((new String(event.payload(), java.nio.charset.StandardCharsets.UTF_8)
                        + " {}").getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        assertThrows(IllegalArgumentException.class, () -> OutboxEvent.decodePayload("""
                {"schema":"oa-outbox-event/v1","schema":"duplicate"}
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

        var now = NOW;
        var mismatched = new Lease(event.id(), "different-key", event.identity().type(),
                event.identity().aggregateRef(), event.identity().generation(), event.payload(),
                event.payloadHash(), 1, 1, NOW.plusSeconds(5));
        Store storage = mock(Store.class);
        when(storage.claim(event.id(), now, now.plusSeconds(5), 3)).thenReturn(mismatched);
        when(storage.finish(mismatched, now, DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY"))
                .thenReturn(true);
        AtomicReceiver receiver = mock(AtomicReceiver.class);
        var pump = new OutboxDelivery(storage, receiver, POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertTrue(pump.deliver(event.id()));
        verify(receiver, never()).receiveOnce(any());
        verify(storage).finish(mismatched, now, DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY");
    }

    @Test
    void leaseAndPolicyRejectInvalidBoundaryValues() {
        var now = NOW;
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("row", "key", "type", "aggregate", null, new byte[]{1},
                        "not-a-sha256", 1, 1, now.plusSeconds(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("row", "key", "type", "aggregate", null, new byte[]{1},
                        "a".repeat(64), 0, 1, now.plusSeconds(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("row", "key", "type", "aggregate", null, new byte[]{1},
                        "a".repeat(64), 1, 0, now.plusSeconds(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("x".repeat(129), "key", "type", "aggregate", null, new byte[]{1},
                        "a".repeat(64), 1, 1, now.plusSeconds(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("row", "key", "类型", "aggregate", null, new byte[]{1},
                        "a".repeat(64), 1, 1, now.plusSeconds(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("row", "bad" + (char) 0xd800, "type", "aggregate", null, new byte[]{1},
                        "a".repeat(64), 1, 1, now.plusSeconds(5)));
        assertThrows(IllegalArgumentException.class,
                () -> new Lease("row", "key", "type", "aggregate", 9_007_199_254_740_992L,
                        new byte[]{1}, "a".repeat(64), 1, 1, now.plusSeconds(5)));
        assertThrows(NullPointerException.class, () -> new Policy(null, Duration.ZERO, 1));
        assertThrows(NullPointerException.class, () -> new Policy(Duration.ofSeconds(1), null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Policy(Duration.ZERO, Duration.ZERO, 1));
    }

    @Test
    void outboxEnvelopeRejectsPhysicalColumnOverflowMalformedUtf8AndNonCanonicalBase64() {
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxEvent.Identity("类型", "aggregate", 1L, "immutable-ref"));
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxEvent.Identity("x".repeat(65), "aggregate", 1L, "immutable-ref"));
        assertThrows(IllegalArgumentException.class,
                () -> new OutboxEvent.Identity("sample", "😀".repeat(129), 1L, "immutable-ref"));
        assertThrows(IllegalArgumentException.class,
                () -> OutboxEvent.prepare("x".repeat(129),
                        new OutboxEvent.Identity("sample", "aggregate", 1L, "immutable-ref"),
                        Map.of(), admission("event-key")));
        assertThrows(IllegalArgumentException.class,
                () -> OutboxEvent.prepare("row", new OutboxEvent.Identity("sample", "aggregate", 1L, "immutable-ref"),
                        Map.of(), admission("k".repeat(129))));

        assertThrows(IllegalArgumentException.class,
                () -> OutboxEvent.decodePayload(new byte[]{(byte) 0xc3, 0x28}));
        byte[] nonCanonicalBase64 = """
                {"schema":"oa-outbox-event/v1","eventKey":"key","eventType":"sample",
                 "aggregateRef":"aggregate","aggregateGeneration":1,"immutableEventRef":"ref","metadataBase64":"AQ"}
                """.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> OutboxEvent.decodePayload(nonCanonicalBase64));
    }

    @Test
    void alteredPersistedPayloadBytesAreRejectedBeforeReceiverInvocation() throws Exception {
        var event = event("row-a", "immutable-ref-a");
        byte[] altered = new String(event.payload(), java.nio.charset.StandardCharsets.UTF_8)
                .replace("AQID", "AQIE").getBytes(java.nio.charset.StandardCharsets.UTF_8);
        var identity = event.identity();
        var tampered = new Lease(event.id(), event.key(), identity.type(), identity.aggregateRef(),
                identity.generation(), altered, event.payloadHash(), 1, 1, NOW.plusSeconds(5));
        Store storage = mock(Store.class);
        when(storage.claim(event.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(tampered);
        when(storage.finish(tampered, NOW, DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY"))
                .thenReturn(true);
        AtomicReceiver receiver = mock(AtomicReceiver.class);
        var pump = new OutboxDelivery(storage, receiver, POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertTrue(pump.deliver(event.id()));
        verify(receiver, never()).receiveOnce(any());
        verify(storage).finish(tampered, NOW, DeliveryState.DEAD_LETTER, null, "PAYLOAD_INTEGRITY");
    }

    @Test
    void expiredLeaseRecoveryRedeliversTheSameProjectionAndKeepsOtherEventsSeparate() throws Exception {
        var a = event("row-a", "ref-a");
        var b = event("row-b", "ref-b");
        var expired = lease(a, 1, NOW);
        var recovered = lease(a, 2);
        var other = lease(b, 1);
        Store storage = mock(Store.class);
        when(storage.claim(a.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(expired, recovered);
        when(storage.claim(b.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(other);
        when(storage.finish(recovered, NOW, DeliveryState.DELIVERED, null, null)).thenReturn(true);
        when(storage.finish(other, NOW, DeliveryState.DELIVERED, null, null)).thenReturn(true);
        List<Lease> delivered = new ArrayList<>();
        var pump = new OutboxDelivery(storage, item -> {
            delivered.add(item);
            return Acknowledgement.APPLIED;
        }, POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertFalse(pump.deliver(a.id()));
        assertTrue(pump.deliver(b.id()));
        assertTrue(pump.deliver(a.id()));

        assertEquals(List.of(other, recovered), delivered);
        assertEquals(expired.key(), recovered.key());
        assertEquals(expired.payloadHash(), recovered.payloadHash());
        assertNotEquals(expired.fence(), recovered.fence());
        assertNotEquals(other.key(), recovered.key());
    }

    @Test
    void uncertainReceiverFailureKeepsTheLeaseForRecovery() throws Exception {
        var event = event("row-a", "ref-a");
        Store storage = mock(Store.class);
        when(storage.claim(event.id(), NOW, NOW.plusSeconds(5), 3)).thenReturn(lease(event, 1));
        var pump = new OutboxDelivery(storage, item -> { throw new SQLException("fixture disconnect"); },
                POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThrows(SQLException.class, () -> pump.deliver(event.id()));

        verify(storage).claim(event.id(), NOW, NOW.plusSeconds(5), 3);
        verifyNoMoreInteractions(storage);
    }

    static OutboxEvent event(String id, String immutableRef) {
        return OutboxEvent.prepare(id, new OutboxEvent.Identity("sample", "aggregate", 1L, immutableRef),
                Map.of(), admission("key-for-" + immutableRef));
    }

    private static OutboxEvent.Admission admission(String key) {
        return new OutboxEvent.Admission() {
            @Override public String stableKey(OutboxEvent.Identity i) { return key; }
            @Override public byte[] validateAndEncode(OutboxEvent.Identity i, Map<String, ?> m) {
                return new byte[]{1, 2, 3};
            }
        };
    }

    @Test
    void envelopeMustUseUtf8EvenWhenJacksonCouldDetectAnotherEncoding() {
        var event = event("row-a", "ref-a");
        var valid = new String(event.payload(), java.nio.charset.StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> OutboxEvent.decodePayload(
                valid.getBytes(java.nio.charset.StandardCharsets.UTF_16LE)));
    }

    @Test
    void pumpDoesNotDeliverOrAcknowledgeAMismatchedClaim() throws Exception {
        var other = event("row-b", "ref-b");
        Store storage = mock(Store.class);
        AtomicReceiver receiver = mock(AtomicReceiver.class);
        when(storage.claim("row-a", NOW, NOW.plusSeconds(5), 3)).thenReturn(lease(other, 1));
        var pump = new OutboxDelivery(storage, receiver, POLICY, Clock.fixed(NOW, ZoneOffset.UTC));

        assertFalse(pump.deliver("row-a"));

        verify(storage).claim("row-a", NOW, NOW.plusSeconds(5), 3);
        verifyNoMoreInteractions(storage);
        verifyNoInteractions(receiver);
    }

    @Test
    void identityAccessorRejectsPayloadWithAnOtherwiseWellFormedWrongDigest() {
        var event = event("row-a", "ref-a");
        var identity = event.identity();
        var invalid = new Lease(event.id(), event.key(), identity.type(), identity.aggregateRef(), identity.generation(),
                event.payload(), "0".repeat(64), 1, 1, NOW.plusSeconds(5));
        assertThrows(IllegalArgumentException.class, invalid::immutableEventRef);
    }

    private static Lease lease(OutboxEvent event, long fence) {
        return lease(event, fence, NOW.plusSeconds(5));
    }

    private static Lease lease(OutboxEvent event, long fence, Instant expiresAt) {
        var identity = event.identity();
        return new Lease(event.id(), event.key(), identity.type(), identity.aggregateRef(), identity.generation(),
                event.payload(), event.payloadHash(), fence, fence, expiresAt);
    }
}
