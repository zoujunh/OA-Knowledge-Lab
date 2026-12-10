package com.oaknowledgelab.backend.content;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static com.oaknowledgelab.backend.content.StrictJsonPrevalidator.*;
import static org.junit.jupiter.api.Assertions.*;

class JcsContentIdentityTest {
    private static final HexFormat HEX = HexFormat.of();
    private static final Limits TEST_LIMITS = new Limits(4096, 32, 128, 1024);

    @ParameterizedTest(name = "{0}")
    @MethodSource("vectors")
    void appliesByteLevelPositiveAndNegativeVectors(Vector vector) {
        var validator = validator(vector.profile(), TEST_LIMITS, vector.schema());
        byte[] input = HEX.parseHex(vector.data().get("inputHex").asText());
        if (!vector.data().get("accept").asBoolean()) {
            var failure = assertThrows(Rejected.class, () -> validator.validate(input));
            assertEquals(Category.valueOf(vector.data().get("reject").asText()), failure.category());
            return;
        }
        var validated = validator.validate(input);
        byte[] canonical = JcsCanonicalizer.canonicalize(validated);
        assertEquals(vector.data().get("canonical").asText(), new String(canonical, StandardCharsets.UTF_8));
        assertEquals(vector.data().get("canonicalHex").asText(), HEX.formatHex(canonical));
        assertEquals(vector.data().get("sha256").asText(), ContentSha256.digest(canonical));
        assertArrayEquals(canonical, JcsCanonicalizer.canonicalize(validator.validate(canonical)));
        assertLinks(vector, canonical);
    }

    @ParameterizedTest(name = "closed Manifest {0}")
    @MethodSource("positiveManifestVectors")
    void controlledManifestProfilesMatchHistoricalByteAndHashVectors(Vector vector) throws Exception {
        var kind = switch (vector.profile()) {
            case "claim-inventory-jcs-v2" -> ManifestIdentity.Kind.CLAIM_INVENTORY;
            case "amendment-scope-manifest-jcs-v2" -> ManifestIdentity.Kind.AMENDMENT_SCOPE;
            case "source-mapping-manifest-jcs-v3" -> ManifestIdentity.Kind.SOURCE_MAPPING;
            case "topic-mapping-manifest-jcs-v1" -> ManifestIdentity.Kind.TOPIC_MAPPING;
            case "build-source-snapshot-jcs-v3" -> ManifestIdentity.Kind.BUILD_SOURCE;
            default -> throw new AssertionError(vector.profile());
        };
        byte[] input = HEX.parseHex(vector.data().get("inputHex").asText());
        if ("MAN-SOURCE".equals(vector.id())) {
            // The historical fixture asserts byte shape only. Its validated relation lacks the scope reference.
            assertEquals(Category.SCHEMA_INVALID,
                    assertThrows(Rejected.class, () -> ManifestIdentity.validate(kind, input)).category());
            return;
        }
        var token = ManifestIdentity.validate(kind, input);
        byte[] canonical = JcsCanonicalizer.canonicalize(token);
        assertEquals(vector.profile(), token.profile().id());
        assertEquals(vector.data().get("canonicalHex").asText(), HEX.formatHex(canonical));
        assertEquals(vector.data().get("sha256").asText(), ContentSha256.digest(canonical));
        assertLinks(vector, canonical);
        var mapper = new ObjectMapper();
        var altered = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(input);
        altered.put("schema_version", "fixture-generic");
        var rejected = assertThrows(Rejected.class, () -> ManifestIdentity.validate(kind, mapper.writeValueAsBytes(altered)));
        assertEquals(Category.SCHEMA_INVALID, rejected.category());
    }

    @Test
    void linkedSourceAndBuildCarryTheCompleteAmendmentReference() throws Exception {
        try (var input = Objects.requireNonNull(JcsContentIdentityTest.class.getResourceAsStream(
                "/a04/l033-manifest-vectors.json"))) {
            var mapper = new ObjectMapper();
            var fixture = mapper.readTree(input);
            var source = fixture.get(0);
            var build = fixture.get(1);
            byte[] sourceBytes = JcsCanonicalizer.canonicalize(ManifestIdentity.validate(ManifestIdentity.Kind.SOURCE_MAPPING,
                    HEX.parseHex(source.get("inputHex").asText())));
            assertEquals(source.get("canonicalHex").asText(), HEX.formatHex(sourceBytes));
            assertEquals(source.get("sha256").asText(), ContentSha256.digest(sourceBytes));
            byte[] buildBytes = JcsCanonicalizer.canonicalize(ManifestIdentity.validate(ManifestIdentity.Kind.BUILD_SOURCE,
                    HEX.parseHex(build.get("inputHex").asText())));
            assertEquals(build.get("canonicalHex").asText(), HEX.formatHex(buildBytes));
            assertEquals(build.get("sha256").asText(), ContentSha256.digest(buildBytes));
            var parsed = mapper.readTree(buildBytes);
            assertEquals(ContentSha256.digest(sourceBytes),
                    parsed.get("source_mapping_snapshots").get(0).get("source_mapping_hash").asText());
            ((com.fasterxml.jackson.databind.node.ObjectNode) parsed.get("sources").get(0))
                    .put("snapshot_entry_hash", "0".repeat(64));
            assertEquals(Category.SCHEMA_INVALID, assertThrows(Rejected.class,
                    () -> ManifestIdentity.validate(ManifestIdentity.Kind.BUILD_SOURCE, mapper.writeValueAsBytes(parsed)))
                    .category());
        }
    }

    private static void assertLinks(Vector vector, byte[] canonical) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode root = mapper.readTree(canonical);
            for (JsonNode link : vector.data().path("links")) {
                JsonNode value = root;
                for (JsonNode part : link.get("path")) {
                    value = part.isInt() ? value.path(part.intValue()) : value.path(part.textValue());
                }
                String id = link.get("vector").asText();
                JsonNode dependency = StreamSupport.stream(vector.catalog().spliterator(), false)
                        .filter(v -> id.equals(v.get("id").asText())).findFirst().orElseThrow();
                assertEquals(dependency.get("sha256").asText(), value.textValue(), id);
            }
            if ("build-source-snapshot-jcs-v3".equals(vector.profile())) {
                for (JsonNode source : root.get("sources")) {
                    var projection = ((com.fasterxml.jackson.databind.node.ObjectNode) source).deepCopy();
                    String expected = projection.remove("snapshot_entry_hash").textValue();
                    byte[] bytes = JcsCanonicalizer.canonicalize(validator("generic", TEST_LIMITS)
                            .validate(mapper.writeValueAsBytes(projection)));
                    assertEquals(expected, ContentSha256.digest(bytes));
                }
            }
        } catch (java.io.IOException malformedFixture) {
            throw new AssertionError(malformedFixture);
        }
    }

    @Test
    void rejectsMissingValidationTokenAndDriftingProfileIdentity() {
        assertEquals(Category.INPUT_SOURCE_MISMATCH,
                assertThrows(Rejected.class, () -> JcsCanonicalizer.canonicalize(null)).category());
        var calls = new java.util.concurrent.atomic.AtomicInteger();
        var validator = new StrictJsonPrevalidator(new Profile() {
            @Override public ProfileIdentity identity() {
                return new ProfileIdentity("fixture", Integer.toString(calls.getAndIncrement()), "a".repeat(64));
            }

            @Override public void validate(Value value) { fail("Changed profile must be rejected before validation"); }
        }, TEST_LIMITS);
        assertEquals(Category.INPUT_SOURCE_MISMATCH,
                assertThrows(Rejected.class, () -> validator.validate(bytes("null"))).category());
    }

    @Test
    void bindsCanonicalizationToTheOwnedBytesAndProfile() {
        byte[] source = bytes("{ \"b\":1, \"a\":null }");
        String inputHash = ContentSha256.digest(source);
        var validated = validator("generic", TEST_LIMITS).validate(source);
        source[0] = '[';
        byte[] copy = validated.inputBytes();
        copy[1] = 'x';

        assertEquals(inputHash, validated.inputSha256());
        assertEquals(inputHash, ContentSha256.digest(validated.inputBytes()));
        assertEquals("generic", validated.profile().id());
        assertEquals("{\"a\":null,\"b\":1}", new String(
                JcsCanonicalizer.canonicalize(validated), StandardCharsets.UTF_8));
    }

    @Test
    void boundsBytesDepthNumberAndDecodedScalarsIndependently() {
        assertRejected("{}", new Limits(1, 3, 6, 4), Category.MAX_BYTES);
        assertRejected("[[]]", new Limits(40, 1, 6, 4), Category.DEPTH_LIMIT);
        assertRejected("-1e+00", new Limits(40, 3, 5, 4), Category.NUMBER_TOKEN_LIMIT);
        assertRejected("\"😀x\"", new Limits(40, 3, 6, 1), Category.STRING_LIMIT);
        assertDoesNotThrow(() -> validator("generic", new Limits(40, 3, 6, 1)).validate(bytes("\"😀\"")));
    }

    private static void assertRejected(String json, Limits limits, Category category) {
        var error = assertThrows(Rejected.class, () -> validator("generic", limits).validate(bytes(json)));
        assertEquals(category, error.category());
    }

    private static StrictJsonPrevalidator validator(String kind, Limits limits) {
        return validator(kind, limits, null);
    }

    private static StrictJsonPrevalidator validator(String kind, Limits limits, JsonNode schema) {
        return new StrictJsonPrevalidator(new Profile() {
            @Override
            public ProfileIdentity identity() {
                return new ProfileIdentity(kind, "fixture-v1",
                        ContentSha256.digest(bytes(schema == null ? kind : schema.toString())));
            }

            @Override
            public void validate(Value value) {
                if (schema != null) checkShape(value, schema);
                if ("integer".equals(kind)) {
                    if (!(value instanceof ObjectValue object)
                            || object.members().size() != 1
                            || !(object.members().get("n") instanceof NumberValue number)) {
                        throw new Rejected(Category.SCHEMA_INVALID);
                    }
                    number.safeInteger(0, 9_007_199_254_740_991L);
                }
            }
        }, limits);
    }

    // The shared fixture describes test shapes only. No Manifest production profile is installed.
    private static void checkShape(Value value, JsonNode spec) {
        if (spec.isObject() && value instanceof ObjectValue object) {
            var keys = new HashSet<String>();
            spec.fieldNames().forEachRemaining(keys::add);
            if (!keys.equals(object.members().keySet())) invalid();
            spec.fields().forEachRemaining(field -> checkShape(object.members().get(field.getKey()), field.getValue()));
        } else if (spec.isArray() && value instanceof ArrayValue array) {
            if (array.elements().size() < spec.path(2).asInt(0)) invalid();
            ObjectValue previous = null;
            for (Value element : array.elements()) {
                checkShape(element, spec.get(0));
                var current = (ObjectValue) element;
                if (previous != null && compareKeys(previous, current, spec.get(1)) >= 0) invalid();
                previous = current;
            }
        } else if (spec.isTextual()) {
            String type = spec.textValue();
            if (type.startsWith("?")) {
                if (value == Literal.NULL) return;
                type = type.substring(1);
            }
            if ("null".equals(type) && value == Literal.NULL) return;
            if ("i".equals(type) || "n".equals(type)) {
                if (value instanceof NumberValue number) {
                    number.safeInteger("i".equals(type) ? 1 : 0, 9_007_199_254_740_991L);
                    return;
                }
                invalid();
            }
            if (value instanceof TextValue text && !text.text().isBlank()) {
                if ("s".equals(type) || (type.startsWith("=") && type.substring(1).equals(text.text()))
                        || ("h".equals(type) && text.text().matches("[0-9a-f]{64}"))
                        || ("t".equals(type) && text.text().matches(
                                "[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\\.[0-9]{6}Z"))) return;
            }
            invalid();
        } else {
            invalid();
        }
    }

    private static int compareKeys(ObjectValue left, ObjectValue right, JsonNode keys) {
        for (JsonNode key : keys) {
            var a = (TextValue) left.members().get(key.textValue());
            var b = (TextValue) right.members().get(key.textValue());
            int result = Arrays.compareUnsigned(bytes(a.text()), bytes(b.text()));
            if (result != 0) return result;
        }
        return 0;
    }

    private static void invalid() {
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    static Stream<Vector> vectors() throws Exception {
        try (var input = Objects.requireNonNull(JcsContentIdentityTest.class.getResourceAsStream(
                "/a04/jcs-golden-vectors.json"))) {
            JsonNode root = new ObjectMapper().readTree(input);
            JsonNode fixture = root.get("vectors");
            return StreamSupport.stream(fixture.spliterator(), false).map(data -> {
                String profile = data.get("profile").asText();
                return new Vector(data.get("id").asText(), profile, data, fixture,
                        root.get("fixtureProfiles").get(profile));
            });
        }
    }

    static Stream<Vector> positiveManifestVectors() throws Exception {
        return vectors().filter(vector -> vector.schema() != null && vector.data().get("accept").asBoolean());
    }

    record Vector(String id, String profile, JsonNode data, JsonNode catalog, JsonNode schema) {
        @Override public String toString() { return id; }
    }
}
