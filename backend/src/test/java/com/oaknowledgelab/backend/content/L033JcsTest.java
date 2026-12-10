package com.oaknowledgelab.backend.content;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

import static com.oaknowledgelab.backend.content.StrictJsonPrevalidator.*;
import static org.junit.jupiter.api.Assertions.*;

class L033JcsTest {
    private static final StrictJsonPrevalidator JSON = new StrictJsonPrevalidator(new Profile() {
        @Override public ProfileIdentity identity() { return new ProfileIdentity("rfc-fixture", "1", "0".repeat(64)); }
        @Override public void validate(Value value) {}
    }, LAB_LIMITS);

    @Test
    void labBudgetsUseBytesDepthNumericAsciiAndDecodedScalars() {
        byte[] maximum = new byte[LAB_LIMITS.bytes()];
        Arrays.fill(maximum, (byte) ' ');
        maximum[0] = '0';
        assertEquals("0", canonical(maximum));
        rejects(Arrays.copyOf(maximum, maximum.length + 1), Category.MAX_BYTES);
        assertEquals("[".repeat(64) + "]".repeat(64), canonical(bytes("[".repeat(64) + "]".repeat(64))));
        rejects(bytes("[".repeat(65) + "]".repeat(65)), Category.DEPTH_LIMIT);
        assertEquals("1", canonical(bytes("1e+" + "0".repeat(125))));
        rejects(bytes("1e+" + "0".repeat(126)), Category.NUMBER_TOKEN_LIMIT);

        String scalar = new String(Character.toChars(0x1f600));
        String allowed = scalar.repeat(LAB_LIMITS.stringScalars());
        assertEquals("\"" + allowed + "\"", canonical(bytes("\"" + allowed + "\"")));
        assertEquals("{\"" + allowed + "\":0}", canonical(bytes("{\"" + allowed + "\": 0}")));
        rejects(bytes("\"" + allowed + "a\""), Category.STRING_LIMIT);
        rejects(bytes("{\"" + allowed + "a\":0}"), Category.STRING_LIMIT);
        assertEquals("\"" + "x".repeat(LAB_LIMITS.stringScalars()) + "\"",
                canonical(bytes("\"" + "\\u0078".repeat(LAB_LIMITS.stringScalars()) + "\"")));
    }

    @Test
    void multipleFailuresRespectByteDecodeStructureAndProfilePhases() {
        rejects(new byte[]{(byte) 0xef, (byte) 0xbb, (byte) 0xbf, (byte) 0xff}, Category.BOM);
        rejects(new byte[]{'[', 'x', (byte) 0xff}, Category.UTF8_INVALID);
        rejects(bytes("[1e999,}"), Category.JSON_GRAMMAR);
        rejects(bytes("{\"a\":1e999,\"\\u0061\":null}"), Category.DUPLICATE_KEY);
        assertEquals(Category.SCHEMA_INVALID, assertThrows(Rejected.class,
                () -> ModelRuntimeIdentity.validate(bytes("[1e999]"))).category());
    }

    @Test
    void wp05ModelRuntimeExamplesHaveIndependentFrozenDigests() throws Exception {
        byte[] exampleA = fixture("model-runtime-a.json");
        var mapper = new ObjectMapper();
        var exampleB = (ObjectNode) mapper.readTree(exampleA);
        exampleB.set("backend_normalization", mapper.readTree(fixture("model-runtime-b-normalization.json")));
        assertModel(exampleA, "ffb18d606933681af310087514b30161f569084de2236cbe909876a801132cba");
        assertModel(mapper.writeValueAsBytes(exampleB),
                "ed68c3e6014c5654bd5cf21f180b12884affdf4fae7903acb575a3d3d1e12109");
        exampleB.put("dimension", 0);
        assertEquals(Category.INTEGER_RANGE, assertThrows(Rejected.class,
                () -> ModelRuntimeIdentity.validate(mapper.writeValueAsBytes(exampleB))).category());
        exampleB.remove("quantization");
        assertEquals(Category.SCHEMA_INVALID, assertThrows(Rejected.class,
                () -> ModelRuntimeIdentity.validate(mapper.writeValueAsBytes(exampleB))).category());
    }

    @Test
    void storedAuthorityBytesMustMatchTheDigestPinnedProfileAndCanonicalForm() {
        byte[] source = bytes("{\"x\":0}");
        var token = JSON.validate(source);
        assertDoesNotThrow(() -> JcsCanonicalizer.requireCanonical(token, token.profile(), ContentSha256.digest(source)));
        assertThrows(Rejected.class, () -> JcsCanonicalizer.requireCanonical(token, token.profile(), "0".repeat(64)));
        var differentProfile = new ProfileIdentity(token.profile().id(), "2", token.profile().configurationSha256());
        assertThrows(Rejected.class, () -> JcsCanonicalizer.requireCanonical(token, differentProfile, token.inputSha256()));
        var nonCanonical = JSON.validate(bytes("{ \"x\":0}"));
        assertThrows(Rejected.class,
                () -> JcsCanonicalizer.requireCanonical(nonCanonical, nonCanonical.profile(), nonCanonical.inputSha256()));
    }

    @Test
    void fixtureNonzeroProfileRejectsBinary64UnderflowWithoutChangingGenericPolicy() {
        var nonzero = new StrictJsonPrevalidator(new Profile() {
            @Override public ProfileIdentity identity() { return new ProfileIdentity("nonzero-fixture", "1", "0".repeat(64)); }
            @Override public void validate(Value value) {
                if (!(value instanceof NumberValue number)) throw new Rejected(Category.SCHEMA_INVALID);
                if (number.binary64() == 0) throw new Rejected(Category.NUMBER_PROFILE_RANGE);
            }
        }, LAB_LIMITS);
        assertEquals("0", canonical(bytes("1e-400")));
        assertEquals(Category.NUMBER_PROFILE_RANGE,
                assertThrows(Rejected.class, () -> nonzero.validate(bytes("1e-400"))).category());
        assertEquals(Category.BINARY64_OVERFLOW,
                assertThrows(Rejected.class, () -> nonzero.validate(bytes("1e400"))).category());
    }

    @Test
    void allRfc8785AppendixBNumbersUseShortestEcmascriptRepresentation() {
        String samples = """
                0000000000000000 0
                8000000000000000 0
                0000000000000001 5e-324
                8000000000000001 -5e-324
                7fefffffffffffff 1.7976931348623157e+308
                ffefffffffffffff -1.7976931348623157e+308
                4340000000000000 9007199254740992
                c340000000000000 -9007199254740992
                4430000000000000 295147905179352830000
                7fffffffffffffff REJECT
                7ff0000000000000 REJECT
                44b52d02c7e14af5 9.999999999999997e+22
                44b52d02c7e14af6 1e+23
                44b52d02c7e14af7 1.0000000000000001e+23
                444b1ae4d6e2ef4e 999999999999999700000
                444b1ae4d6e2ef4f 999999999999999900000
                444b1ae4d6e2ef50 1e+21
                3eb0c6f7a0b5ed8c 9.999999999999997e-7
                3eb0c6f7a0b5ed8d 0.000001
                41b3de4355555553 333333333.3333332
                41b3de4355555554 333333333.33333325
                41b3de4355555555 333333333.3333333
                41b3de4355555556 333333333.3333334
                41b3de4355555557 333333333.33333343
                becbf647612f3696 -0.0000033333333333333333
                43143ff3c1cb0959 1424953923781206.2
                """;
        samples.lines().forEach(L033JcsTest::assertNumber);
        rejects(bytes("-1e999"), Category.BINARY64_OVERFLOW);
    }

    @Test
    void comparesRecordedIndependentBinary64VectorsWhenSupplied() throws Exception {
        String path = System.getProperty("l033.numericVectors");
        org.junit.jupiter.api.Assumptions.assumeTrue(path != null, "External L-033 reference TSV was not supplied");
        try (var vectors = Files.lines(Path.of(path))) {
            assertTrue(vectors.peek(L033JcsTest::assertNumber).filter(line -> !line.isEmpty()).count() >= 10_000);
        }
    }

    @Test
    void exercisesRepeatedAndConcurrentNormalizationOnDifferentInputShapes() throws Exception {
        StringBuilder properties = new StringBuilder("{");
        for (int i = 0; i < 40_000; i++) properties.append('"').append(i).append("\":0,");
        properties.setCharAt(properties.length() - 1, '}');
        var shapes = List.of("[" + "2,".repeat(160_000) + "0]",
                properties.toString(), "[" + "{\"x\":null},".repeat(30_000) + "null]",
                "\"" + "\\u0001".repeat(262_144) + "\"",
                "[".repeat(64) + "0" + "]".repeat(64),
                "[1e-99999999999999999999999]", "[1e20,1e20,1e20]");
        var pool = Executors.newFixedThreadPool(2);
        try {
            for (String shape : shapes) {
                byte[] input = bytes(shape);
                long start = System.nanoTime();
                String first = canonical(input);
                var second = pool.submit(() -> canonical(input));
                var third = pool.submit(() -> canonical(input));
                assertEquals(first, second.get());
                assertEquals(first, third.get());
                System.out.printf("L033 pressure in=%d out=%d elapsed_ms=%d max_heap=%d%n",
                        input.length, bytes(first).length, (System.nanoTime() - start) / 1_000_000,
                        Runtime.getRuntime().maxMemory());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    private static void assertNumber(String line) {
        String[] fields = line.split(" ", 2);
        double value = Double.longBitsToDouble(Long.parseUnsignedLong(fields[0], 16));
        String lexical = Double.toString(value);
        if (!Double.isFinite(value)) {
            assertEquals("REJECT", fields[1]);
            rejects(bytes(lexical), Category.JSON_GRAMMAR);
            return;
        }
        assertEquals(fields[1], canonical(bytes(lexical)), () -> fields[0] + " lexical=" + lexical);
    }

    private static byte[] fixture(String name) throws Exception {
        try (var input = L033JcsTest.class.getResourceAsStream("/a04/" + name)) {
            return input.readAllBytes();
        }
    }

    private static void assertModel(byte[] input, String expectedDigest) {
        var validated = ModelRuntimeIdentity.validate(input);
        assertEquals("model-runtime-identity-jcs-v2", validated.profile().id());
        assertEquals(ContentSha256.digest(input), validated.inputSha256());
        byte[] canonical = JcsCanonicalizer.canonicalize(validated);
        assertEquals(expectedDigest, ContentSha256.digest(canonical));
        assertArrayEquals(canonical, JcsCanonicalizer.canonicalize(ModelRuntimeIdentity.validate(canonical)));
    }

    private static void rejects(byte[] input, Category category) {
        assertEquals(category, assertThrows(Rejected.class, () -> JSON.validate(input)).category());
    }

    private static String canonical(byte[] input) {
        return new String(JcsCanonicalizer.canonicalize(JSON.validate(input)), StandardCharsets.UTF_8);
    }

    private static byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
