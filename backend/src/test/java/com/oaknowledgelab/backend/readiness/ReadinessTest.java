package com.oaknowledgelab.backend.readiness;

import com.oaknowledgelab.backend.content.ContentSha256;
import com.oaknowledgelab.backend.content.RawContentIdentity;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static com.oaknowledgelab.backend.content.PolicyAclSnapshotDecoder.CapabilityProfile.A031_ISOLATED_FIXTURE_4;
import static com.oaknowledgelab.backend.readiness.DependencyRevalidation.*;
import static com.oaknowledgelab.backend.readiness.ReadAuthorization.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadinessTest {
    private static final Revision POLICY = new Revision("policy-a", 1, "a".repeat(64));
    private static final Revision DOMAIN_A = new Revision("domain-a", 1, "b".repeat(64));
    private static final Revision DOMAIN_B = new Revision("domain-b", 1, "b".repeat(64));
    private static final Rule APPROVED_FIXTURE = new Rule(Set.of("fixture-reader"), false,
            Set.of("dept-a"), false);
    private static final Request BODY = new Request("p-a", "doc-a", "fixture:op:read-body", true);
    private static final RawContentIdentity.Expected EXPECTED = new RawContentIdentity.Expected(
            "doc-a", "fixture-namespace", "stable", "dv-a", "canonical-text-v1");
    private static final RawContentIdentity.Root ROOT = new RawContentIdentity.Root(
            "doc-a", "fixture-namespace", "stable", "doc-a");
    private static final byte[] RAW = "line\r\n".getBytes(StandardCharsets.UTF_8);
    private static final byte[] CANONICAL = "line\n".getBytes(StandardCharsets.UTF_8);

    @Test
    void derivedReadRequiresVisibilityOperationAndSeparateBodyRule() {
        var visible = authority("p-a", true, DOMAIN_A, "p-a", Set.of("dept-a"), false);
        assertEquals(Decision.NOT_VISIBLE, evaluate(BODY, visible));
        assertEquals(Decision.ALLOW, evaluate(new Request("p-a", "doc-a", "fixture:op:read-body", false), visible));
        assertEquals(Decision.DENIED, evaluate(new Request("p-a", "doc-a", "unapproved-operation", false), visible));
        assertEquals(Decision.ALLOW, evaluate(BODY, authority("p-a", true, DOMAIN_A, "p-a", Set.of("dept-a"), true)));
        assertEquals(Decision.NOT_VISIBLE, evaluate(BODY, authority("p-a", true, DOMAIN_A, "p-a", Set.of("dept-b"), true)));
    }

    @Test
    void disabledUnknownAndWrongDomainOrSubjectFailClosed() {
        assertEquals(Decision.PRINCIPAL_REQUIRED, evaluate(new Request(null, "doc-a", "fixture:op:read-body", true), null));
        assertEquals(Decision.PRINCIPAL_REQUIRED, evaluate(BODY, authority("p-a", false, DOMAIN_A, "p-a", Set.of("dept-a"), true)));
        assertEquals(Decision.AUTHORITY_UNAVAILABLE, evaluate(BODY, authority("p-a", true, DOMAIN_B, "p-a", Set.of("dept-a"), true)));
        assertEquals(Decision.AUTHORITY_UNAVAILABLE, evaluate(BODY, authority("p-a", true, DOMAIN_A, "p-b", Set.of("dept-a"), true)));
    }

    @Test
    void projectsFrozenErrorsAndHonorsScopeDenyEvenWhenAllDimensionsMatch() {
        assertEquals(new Failure(401, "PRINCIPAL_REQUIRED"), failure(Decision.PRINCIPAL_REQUIRED));
        assertEquals(new Failure(403, "ACCESS_DENIED"), failure(Decision.DENIED));
        assertEquals(new Failure(404, "NOT_FOUND_OR_NOT_VISIBLE"), failure(Decision.NOT_VISIBLE));
        assertEquals(new Failure(503, "DEPENDENCY_UNAVAILABLE"), failure(Decision.AUTHORITY_UNAVAILABLE));
        assertThrows(IllegalArgumentException.class, () -> failure(Decision.ALLOW));
        var member = new Membership("p-a", DOMAIN_A, Set.of("fixture-reader"), Set.of("dept-a"));
        var empty = new Rule(Set.of(), false, Set.of(), true);
        assertFalse(empty.matches(member));
        var metadata = new Request("p-a", "doc-a", "fixture:op:read-metadata", false);
        for (Visibility metadataVisibility : Visibility.values()) {
            for (Visibility bodyVisibility : Visibility.values()) {
                var snapshot = new Snapshot("p-a", true, "doc-a", POLICY, POLICY, DOMAIN_A, member,
                        visibleRule(metadataVisibility, APPROVED_FIXTURE), visibleRule(bodyVisibility, APPROVED_FIXTURE),
                        fixtureOperations(), A031_ISOLATED_FIXTURE_4);
                assertEquals(metadataVisibility == Visibility.ALLOW ? Decision.ALLOW : Decision.NOT_VISIBLE,
                        evaluate(metadata, snapshot));
                assertEquals(bodyVisibility == Visibility.ALLOW ? Decision.ALLOW : Decision.NOT_VISIBLE,
                        evaluate(BODY, snapshot));
            }
        }
        var hiddenWithoutOperation = new Snapshot("p-a", true, "doc-a", POLICY, POLICY, DOMAIN_A, member,
                APPROVED_FIXTURE, null, Map.of(), A031_ISOLATED_FIXTURE_4);
        assertEquals(Decision.NOT_VISIBLE, evaluate(BODY, hiddenWithoutOperation));
        for (String onlyCapability : List.of("fixture:op:read-body", "fixture:op:read-content")) {
            var partial = new Snapshot("p-a", true, "doc-a", POLICY, POLICY, DOMAIN_A, member,
                    APPROVED_FIXTURE, APPROVED_FIXTURE, Map.of(onlyCapability, APPROVED_FIXTURE),
                    A031_ISOLATED_FIXTURE_4);
            assertEquals(Decision.DENIED, evaluate(BODY, partial));
        }
    }

    @Test
    void rawReaderDoesNotTouchByteStoreWithoutBodyAuthorization() {
        var denied = selection(authority("p-a", true, DOMAIN_A, "p-a", Set.of("dept-a"), false));
        var reader = new AuthorizedRawReader((request, expected) -> denied,
                (kind, key) -> fail("Unauthorized byte store access"));
        assertThrows(IOException.class, () -> reader.read(BODY, EXPECTED));
    }

    @Test
    void rawReaderBindsBothAuthoritiesAndCopiesReusedObjectBuffer() throws Exception {
        var allowed = selection(authority("p-a", true, DOMAIN_A, "p-a", Set.of("dept-a"), true));
        AtomicInteger reads = new AtomicInteger();
        byte[] reusable = RAW.clone();
        var reader = new AuthorizedRawReader((request, expected) -> {
            reads.incrementAndGet();
            return allowed;
        }, (kind, key) -> {
            if (kind == AuthorizedRawReader.Kind.RAW) {
                assertEquals("raw-locator", key);
                return reusable;
            }
            assertEquals("canonical-locator", key);
            reusable[0] = 'z';
            return CANONICAL.clone();
        });
        var verified = reader.read(BODY, EXPECTED);
        assertArrayEquals(RAW, verified.rawBytes());
        assertArrayEquals(CANONICAL, verified.canonicalBytes());
        assertEquals(2, reads.get());
    }

    @Test
    void rawReaderRechecksAndRejectsRevokedOrReboundAuthorities() {
        var allowed = selection(authority("p-a", true, DOMAIN_A, "p-a", Set.of("dept-a"), true));
        var revoked = selection(authority("p-a", false, DOMAIN_A, "p-a", Set.of("dept-a"), true));
        var rebound = new AuthorizedRawReader.Selection(ROOT, allowed.version(), "new-key",
                allowed.canonicalKey(), allowed.authorization());
        for (var next : List.of(revoked, rebound)) {
            AtomicInteger reads = new AtomicInteger();
            var reader = new AuthorizedRawReader((request, expected) -> reads.incrementAndGet() == 1 ? allowed : next,
                    (kind, key) -> kind == AuthorizedRawReader.Kind.RAW ? RAW : CANONICAL);
            assertThrows(IOException.class, () -> reader.read(BODY, EXPECTED));
            assertEquals(2, reads.get());
        }
    }

    @Test
    void sharedSourceIncludesTwoTopicsAndLeavesUnrelatedTopicOut() {
        var a = binding("topic-a", "doc-a", "mapping-a");
        var b = binding("topic-b", "doc-a", "mapping-b");
        var c = binding("topic-c", "doc-c", "mapping-c");
        var forward = List.of(a, b, c);
        var reverse = List.of(c, a, b);
        var oldMembers = List.of(new TopicMembership("topic-a", "doc-a", "dv-doc-a", "mapping-a"));
        var newMembers = List.of(new TopicMembership("topic-b", "doc-a", "dv-doc-a", "mapping-b"));
        assertEquals(Set.of("topic-a", "topic-b"),
                affectedTopics(Set.of("doc-a"), forward, forward, reverse, oldMembers, newMembers));
        for (var invalid : List.of(List.of(a, b), List.of(a, a, b, c),
                List.of(a, b, c, binding("topic-d", "doc-d", "mapping-d")),
                List.of(a, b, binding("topic-c", "wrong-document", "mapping-c")))) {
            assertThrows(IllegalStateException.class,
                    () -> affectedTopics(Set.of("doc-a"), forward, forward, invalid, oldMembers, newMembers));
        }
    }

    @Test
    void staleGenerationPartialCasAndSameTopicNewMembershipAllFail() {
        var a = binding("topic-a", "doc-a", "mapping-a");
        var b = binding("topic-b", "doc-a", "mapping-b");
        var tentative = new Discovery(Set.of("topic-a", "topic-b"), Set.of(a, b), Set.of());
        var locked = new Discovery(tentative.topics(), tentative.bindings(),
                Set.of(new TopicMembership("topic-a", "doc-a", "dv-doc-a", "mapping-a")));
        var good = Map.of("topic-a", new Generation(1, 2), "topic-b", new Generation(2, 3));
        assertDoesNotThrow(() -> requireCurrent(tentative, tentative, good, good));
        assertThrows(IllegalStateException.class, () -> requireCurrent(tentative, locked, good, good));
        assertThrows(IllegalStateException.class, () -> requireCurrent(tentative, tentative, good,
                Map.of("topic-a", new Generation(1, 2), "topic-b", new Generation(2, 4))));
        assertThrows(IllegalStateException.class, () -> requireCurrent(tentative, tentative, good,
                Map.of("topic-a", new Generation(1, 2))));
    }

    private static SourceBinding binding(String topic, String doc, String mapping) {
        return new SourceBinding("build-" + topic, mapping, mapping, 1, topic, doc, "dv-" + doc);
    }

    private static Snapshot authority(String principal, boolean enabled, Revision memberDomain, String memberId,
                                      Set<String> departments, boolean body) {
        return new Snapshot(principal, enabled, "doc-a", POLICY, POLICY, DOMAIN_A,
                new Membership(memberId, memberDomain, Set.of("fixture-reader"), departments),
                APPROVED_FIXTURE, body ? APPROVED_FIXTURE : null, fixtureOperations(), A031_ISOLATED_FIXTURE_4);
    }

    private static Map<String, Rule> fixtureOperations() {
        return Map.of("fixture:op:read-body", APPROVED_FIXTURE, "fixture:op:read-content", APPROVED_FIXTURE,
                "fixture:op:read-metadata", APPROVED_FIXTURE);
    }

    private static AuthorizedRawReader.Selection selection(Snapshot authority) {
        var version = new RawContentIdentity.Version("dv-a", "doc-a", "canonical-text-v1",
                ContentSha256.digest(RAW), ContentSha256.digest(CANONICAL));
        return new AuthorizedRawReader.Selection(ROOT, version, "raw-locator", "canonical-locator", authority);
    }
}
