package com.oaknowledgelab.backend.content;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.lang.management.ManagementFactory;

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
        if (Boolean.getBoolean("l033.acceptance")) assertNotNull(path, "Acceptance requires the pinned TSV");
        org.junit.jupiter.api.Assumptions.assumeTrue(path != null, "L-033 numeric acceptance was not requested");
        byte[] original = Files.readAllBytes(Path.of(path));
        assertEquals("755e7a7ee3e921e5a31569d4d4836d45e57fa00a478a01d645f220bfbef4da41",
                ContentSha256.digest(original), "Unrecognized original TSV");
        var unique = new HashSet<String>();
        var rows = new String(original, StandardCharsets.US_ASCII).lines().toList();
        assertEquals(41_058, rows.size());
        for (String row : rows) {
            assertTrue(unique.add(row.substring(0, 16)));
            assertNumber(row);
        }
        assertEquals(41_058, unique.size());
        System.out.println("L033 Java compared 41058 distinct pinned finite bit patterns");
    }

    @Test
    void acceptanceMatrixReturnsBytesOrFirstRejection() throws Exception {
        var mapper = new ObjectMapper();
        var results = mapper.createArrayNode();
        var cases = mapper.createArrayNode().addAll((com.fasterxml.jackson.databind.node.ArrayNode)
                mapper.readTree(fixture("l033-pval-vectors.json")));
        String full = System.getProperty("l033.formalCases");
        if (Boolean.getBoolean("l033.acceptance")) assertNotNull(full, "Acceptance requires formal cases");
        var historical = mapper.readTree(fixture("jcs-golden-vectors.json"));
        if (full != null) {
            cases.addAll((com.fasterxml.jackson.databind.node.ArrayNode) mapper.readTree(Files.readAllBytes(Path.of(full))));
            for (var catalog : List.of(historical.get("vectors"), mapper.readTree(fixture("l033-manifest-vectors.json")))) {
                for (var vector : catalog) cases.add(((ObjectNode) vector).deepCopy().put("legacy", true));
            }
        }
        for (var test : cases) {
            String id = test.get("id").asText();
            String profile = test.get("profile").asText();
            byte[] raw = caseBytes(test);
            var actual = results.addObject().put("id", id);
            try {
                var token = test.path("legacy").asBoolean()
                        ? JcsContentIdentityTest.validator(profile, LAB_LIMITS, historical.get("fixtureProfiles").get(profile))
                                .validate(raw)
                        : validate(profile, raw);
                String action = test.path("action").asText();
                if ("mutate".equals(action)) raw[raw.length - 2] = '2';
                if ("override-profile".equals(action)) {
                    JcsCanonicalizer.requireCanonical(token, JSON.validate(bytes("null")).profile(), token.inputSha256());
                }
                if ("override-bytes".equals(action)) {
                    JcsCanonicalizer.requireCanonical(token, token.profile(), ContentSha256.digest(bytes("{\"n\":2}")));
                }
                var canonical = JcsCanonicalizer.canonicalize(token);
                actual.put("inputSha256", token.inputSha256()).put("canonicalHex", HexFormat.of().formatHex(canonical))
                        .put("sha256", ContentSha256.digest(canonical));
            } catch (Rejected rejected) {
                actual.put("reject", rejected.category().name());
            }
        }
        String output = System.getProperty("l033.javaCases");
        if (Boolean.getBoolean("l033.acceptance")) assertNotNull(output, "Acceptance requires a Java results path");
        if (output != null) mapper.writeValue(Path.of(output).toFile(), results);
        for (int index = 0; index < cases.size(); index++) {
            var test = cases.get(index);
            var actual = results.get(index);
            String id = test.get("id").asText();
            if (test.has("reject")) {
                assertEquals(test.get("reject").asText(), actual.path("reject").asText(), id);
                assertEquals(2, actual.size(), id);
            } else {
                String expectedHex = test.has("canonical") ? HexFormat.of().formatHex(bytes(test.get("canonical").asText()))
                        : test.path("canonicalHex").asText();
                if (!expectedHex.isEmpty()) assertEquals(expectedHex, actual.path("canonicalHex").asText(), id);
                if (test.has("sha256")) assertEquals(test.get("sha256").asText(), actual.path("sha256").asText(), id);
            }
        }
        System.out.printf("L033 Java Profile and first-error matrix executed %d rows%n", results.size());
    }

    private static byte[] caseBytes(JsonNode test) {
        if (test.has("inputHex")) return HexFormat.of().parseHex(test.get("inputHex").asText());
        if (test.has("input")) return bytes(test.get("input").asText());
        var fill = test.get("fill");
        return bytes(fill.get("before").asText() + fill.get("unit").asText().repeat(fill.get("count").asInt())
                + fill.get("after").asText());
    }

    private static ValidatedJson validate(String profile, byte[] bytes) {
        return switch (profile) {
            case "claim-inventory-jcs-v2" -> ManifestIdentity.validate(ManifestIdentity.Kind.CLAIM_INVENTORY, bytes);
            case "amendment-scope-manifest-jcs-v2" -> ManifestIdentity.validate(ManifestIdentity.Kind.AMENDMENT_SCOPE, bytes);
            case "source-mapping-manifest-jcs-v3" -> ManifestIdentity.validate(ManifestIdentity.Kind.SOURCE_MAPPING, bytes);
            case "topic-mapping-manifest-jcs-v1" -> ManifestIdentity.validate(ManifestIdentity.Kind.TOPIC_MAPPING, bytes);
            case "build-source-snapshot-jcs-v3" -> ManifestIdentity.validate(ManifestIdentity.Kind.BUILD_SOURCE, bytes);
            case "model-runtime-identity-jcs-v2" -> ModelRuntimeIdentity.validate(bytes);
            case "generic" -> JSON.validate(bytes);
            default -> new StrictJsonPrevalidator(new Profile() {
                @Override public ProfileIdentity identity() { return new ProfileIdentity(profile, "1", "0".repeat(64)); }
                @Override public void validate(Value value) {
                    if ("nonzero".equals(profile) && value instanceof NumberValue number) {
                        if (number.binary64() == 0) throw new Rejected(Category.NUMBER_PROFILE_RANGE);
                    } else if (value instanceof ObjectValue object && object.members().size() == 1) {
                        if ("integer".equals(profile) && object.members().get("n") instanceof NumberValue number) {
                            number.safeInteger(0, 9_007_199_254_740_991L);
                        } else if ("pval-t".equals(profile) && (object.members().get("t") instanceof TextValue
                                || object.members().get("t") instanceof ArrayValue
                                || object.members().get("t") instanceof ObjectValue
                                || object.members().get("t") == Literal.NULL)) {
                            return;
                        } else throw new Rejected(Category.SCHEMA_INVALID);
                    } else throw new Rejected(Category.SCHEMA_INVALID);
                }
            }, LAB_LIMITS).validate(bytes);
        };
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

    @Test
    void acceptancePressureMeasuresHeapDuringConcurrentLegalInputs() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(Boolean.getBoolean("l033.acceptance"),
                "Run the L-033 acceptance entry to execute near-budget pressure");
        int concurrent = 3;
        StringBuilder wide = new StringBuilder("{");
        for (int index = 0; index < 350_000; index++) {
            if (index > 0) wide.append(',');
            wide.append('"').append(index).append("\":0");
        }
        wide.append('}');
        var shapes = List.of(
                new Pressure("dense-array", '[' + "0,".repeat((LAB_LIMITS.bytes() - 2) / 2) + ']'),
                new Pressure("wide-object", wide.toString()),
                new Pressure("repeat-subnormal", '[' + "4.9406564584124654e-324,".repeat(200_000) + "0]"),
                new Pressure("long-key", "{\"" + "a".repeat(LAB_LIMITS.stringScalars()) + "\":0}"),
                new Pressure("expanded-output", '[' + "1e20,".repeat(500_000) + "0]"));
        // Match the first array to the exact byte limit by replacing its last comma with whitespace.
        for (var shape : shapes) {
            String input = shape.json();
            if ("dense-array".equals(shape.name())) input = input.substring(0, input.length() - 2) + " ]";
            measure(shape.name(), bytes(input), concurrent);
        }
    }

    private record Pressure(String name, String json) {}
    private record Output(int bytes, String hash) {}

    private static void measure(String name, byte[] input, int concurrent) throws Exception {
        assertTrue(input.length <= LAB_LIMITS.bytes());
        var heap = ManagementFactory.getMemoryMXBean();
        long before = heap.getHeapMemoryUsage().getUsed();
        var peak = new AtomicLong(before);
        var samples = new AtomicLong();
        var monitor = Executors.newSingleThreadScheduledExecutor();
        var executor = Executors.newFixedThreadPool(concurrent);
        var ready = new CountDownLatch(concurrent);
        var start = new CountDownLatch(1);
        var results = new java.util.ArrayList<java.util.concurrent.Future<Output>>();
        monitor.scheduleAtFixedRate(() -> {
            peak.accumulateAndGet(heap.getHeapMemoryUsage().getUsed(), Math::max);
            samples.incrementAndGet();
        }, 0, 1, TimeUnit.MILLISECONDS);
        try {
            for (int i = 0; i < concurrent; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    byte[] canonical = JcsCanonicalizer.canonicalize(JSON.validate(input));
                    return new Output(canonical.length, ContentSha256.digest(canonical));
                }));
            }
            assertTrue(ready.await(20, TimeUnit.SECONDS));
            long began = System.nanoTime();
            start.countDown();
            Output first = results.get(0).get(90, TimeUnit.SECONDS);
            for (var result : results) assertEquals(first, result.get(90, TimeUnit.SECONDS));
            assertTrue(samples.get() > 0, "Heap monitor did not sample");
            System.out.printf("L033 acceptance pressure %s in=%d out=%d parallel=%d ms=%d heap_before=%d"
                            + " sampled_heap_peak=%d samples=%d status=PASS sha256=%s%n", name, input.length,
                    first.bytes(), concurrent, (System.nanoTime() - began) / 1_000_000, before, peak.get(),
                    samples.get(), first.hash());
        } catch (Exception | AssertionError failure) {
            System.out.printf("L033 acceptance pressure %s in=%d parallel=%d sampled_heap_peak=%d status=FAIL%n",
                    name, input.length, concurrent, peak.get());
            throw failure;
        } finally {
            start.countDown();
            monitor.shutdownNow();
            executor.shutdownNow();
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
