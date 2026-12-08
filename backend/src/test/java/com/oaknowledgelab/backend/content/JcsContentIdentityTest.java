package com.oaknowledgelab.backend.content;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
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
        var validator = validator(vector.profile(), TEST_LIMITS);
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
        return new StrictJsonPrevalidator(new Profile() {
            @Override
            public ProfileIdentity identity() {
                return new ProfileIdentity(kind, "fixture-v1", ContentSha256.digest(bytes(kind)));
            }

            @Override
            public void validate(Value value) {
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

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    static Stream<Vector> vectors() throws Exception {
        try (var input = Objects.requireNonNull(JcsContentIdentityTest.class.getResourceAsStream(
                "/a04/jcs-golden-vectors.json"))) {
            JsonNode fixture = new ObjectMapper().readTree(input).get("vectors");
            return StreamSupport.stream(fixture.spliterator(), false)
                    .map(data -> new Vector(data.get("id").asText(), data.get("profile").asText(), data));
        }
    }

    record Vector(String id, String profile, JsonNode data) {
        @Override public String toString() { return id; }
    }
}
