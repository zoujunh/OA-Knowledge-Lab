package com.oaknowledgelab.backend.content;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.StreamReadConstraints;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Offline A-04 candidate. Budgets and profiles are explicit trusted inputs, with no production defaults. */
public final class StrictJsonPrevalidator {
    /** L-033 Lab candidate limits from WP-05 §7.4. */
    public static final Limits LAB_LIMITS = new Limits(8_388_608, 64, 128, 1_048_576);

    public enum Category {
        MAX_BYTES, BOM, UTF8_INVALID, JSON_GRAMMAR, DEPTH_LIMIT, NUMBER_TOKEN_LIMIT, STRING_LIMIT,
        UNPAIRED_SURROGATE, NONCHARACTER, DUPLICATE_KEY, SCHEMA_INVALID, INTEGER_NOT_EXACT,
        INTEGER_RANGE, BINARY64_OVERFLOW, NUMBER_PROFILE_RANGE, INPUT_SOURCE_MISMATCH
    }

    public static final class Rejected extends IllegalArgumentException {
        private final Category category;

        public Rejected(Category category) {
            super(category.name());
            this.category = category;
        }

        public Category category() { return category; }
    }

    public record Limits(int bytes, int depth, int numberToken, int stringScalars) {
        public Limits {
            if (bytes < 1 || depth < 1 || numberToken < 1 || stringScalars < 1) {
                throw new IllegalArgumentException("JSON budgets must be positive");
            }
        }
    }

    public record ProfileIdentity(String id, String version, String configurationSha256) {
        public ProfileIdentity {
            if (id == null || id.isBlank() || version == null || version.isBlank()
                    || configurationSha256 == null || !configurationSha256.matches("[0-9a-f]{64}")) {
                throw new IllegalArgumentException("Missing JSON profile identity");
            }
        }
    }

    /** Installed at trusted composition time. Implement the frozen schema and its deterministic field order. */
    public interface Profile {
        ProfileIdentity identity();
        void validate(Value value);
    }

    public sealed interface Value permits ObjectValue, ArrayValue, TextValue, NumberValue, Literal {}
    public record ObjectValue(Map<String, Value> members) implements Value {
        public ObjectValue { members = Map.copyOf(members); }
    }
    public record ArrayValue(List<Value> elements) implements Value {
        public ArrayValue { elements = List.copyOf(elements); }
    }
    public record TextValue(String text) implements Value {}
    public enum Literal implements Value { NULL, TRUE, FALSE }

    public static final class NumberValue implements Value {
        private final String lexical;

        private NumberValue(String lexical) { this.lexical = lexical; }

        public String lexical() { return lexical; }

        /** Exact decimal validation before binary64 rounding. Limits the exponent without allocating zeros. */
        public long safeInteger(long min, long max) {
            if (min < -9_007_199_254_740_991L || max > 9_007_199_254_740_991L || min > max) {
                throw new IllegalArgumentException("Invalid safe-integer profile range");
            }
            int index = lexical.startsWith("-") ? 1 : 0;
            boolean negative = index == 1;
            StringBuilder coefficient = new StringBuilder();
            int fraction = 0;
            boolean fractional = false;
            while (index < lexical.length()) {
                char c = lexical.charAt(index);
                if (c == 'e' || c == 'E') break;
                if (c == '.') {
                    fractional = true;
                } else {
                    coefficient.append(c);
                    if (fractional) fraction++;
                }
                index++;
            }
            int start = 0;
            int end = coefficient.length();
            while (start < end && coefficient.charAt(start) == '0') start++;
            if (start == end) return checkRange(0, min, max);

            long exponent = 0;
            if (index < lexical.length()) {
                index++;
                boolean negativeExponent = lexical.charAt(index) == '-';
                if (negativeExponent || lexical.charAt(index) == '+') index++;
                long cap = (long) lexical.length() + 32;
                for (; index < lexical.length(); index++) {
                    exponent = Math.min(cap, exponent * 10 + lexical.charAt(index) - '0');
                }
                if (negativeExponent) exponent = -exponent;
            }
            while (coefficient.charAt(end - 1) == '0') end--;
            long scale = exponent - fraction + coefficient.length() - end;
            if (scale < 0) throw new Rejected(Category.INTEGER_NOT_EXACT);
            if (end - start + scale > 16) throw new Rejected(Category.INTEGER_RANGE);
            long value = Long.parseLong(coefficient.substring(start, end));
            for (int i = 0; i < scale; i++) value *= 10;
            return checkRange(negative ? -value : value, min, max);
        }

        double binary64() {
            double parsed = Double.parseDouble(lexical);
            if (!Double.isFinite(parsed)) throw new Rejected(Category.BINARY64_OVERFLOW);
            return parsed;
        }

        private static long checkRange(long value, long min, long max) {
            if (value < min || value > max) throw new Rejected(Category.INTEGER_RANGE);
            return value;
        }
    }

    public static final class ValidatedJson {
        private final byte[] input;
        private final String inputSha256;
        private final ProfileIdentity profile;
        private final Value root;

        private ValidatedJson(byte[] owned, ProfileIdentity profile, Value root) {
            this.input = owned;
            this.inputSha256 = ContentSha256.digest(owned);
            this.profile = profile;
            this.root = root;
        }

        public byte[] inputBytes() { return input.clone(); }
        public String inputSha256() { return inputSha256; }
        public ProfileIdentity profile() { return profile; }
        Value root() { return root; }
    }

    private final Profile profile;
    private final ProfileIdentity identity;
    private final Limits limits;
    private final JsonFactory factory;

    StrictJsonPrevalidator(Profile profile, Limits limits) {
        this.profile = Objects.requireNonNull(profile);
        this.identity = Objects.requireNonNull(profile.identity());
        this.limits = Objects.requireNonNull(limits);
        // Token buffers remain bounded by the input snapshot. Apply profile budgets to logical tokens below.
        this.factory = JsonFactory.builder()
                .disable(JsonFactory.Feature.INTERN_FIELD_NAMES)
                .disable(JsonFactory.Feature.CANONICALIZE_FIELD_NAMES)
                .streamReadConstraints(StreamReadConstraints.builder()
                .maxNestingDepth(Integer.MAX_VALUE)
                .maxNumberLength(limits.bytes()).maxStringLength(limits.bytes()).build()).build();
    }

    public ValidatedJson validate(byte[] bytes) {
        Objects.requireNonNull(bytes);
        verifyProfileSource();
        if (bytes.length > limits.bytes()) throw new Rejected(Category.MAX_BYTES);
        byte[] owned = bytes.clone();
        if (owned.length >= 3 && owned[0] == (byte) 0xef && owned[1] == (byte) 0xbb && owned[2] == (byte) 0xbf) {
            throw new Rejected(Category.BOM);
        }
        String decoded;
        try {
            decoded = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(owned)).toString();
        } catch (CharacterCodingException invalid) {
            throw new Rejected(Category.UTF8_INVALID);
        }

        Value root;
        var numbers = new ArrayList<NumberValue>();
        try (JsonParser parser = factory.createParser(decoded)) {
            root = read(parser, numbers);
        } catch (IOException invalid) {
            throw new Rejected(Category.JSON_GRAMMAR);
        }
        profile.validate(root);
        verifyProfileSource();
        for (NumberValue number : numbers) number.binary64();
        return new ValidatedJson(owned, identity, root);
    }

    private void verifyProfileSource() {
        if (!identity.equals(profile.identity())) throw new Rejected(Category.INPUT_SOURCE_MISMATCH);
    }

    private Value read(JsonParser parser, List<NumberValue> numbers) throws IOException {
        Deque<Frame> frames = new ArrayDeque<>();
        for (JsonToken token = parser.nextToken(); token != null; token = parser.nextToken()) {
            Value value;
            switch (token) {
                case START_OBJECT, START_ARRAY -> {
                    if (frames.size() >= limits.depth()) throw new Rejected(Category.DEPTH_LIMIT);
                    frames.push(new Frame(token == JsonToken.START_OBJECT));
                    continue;
                }
                case FIELD_NAME -> {
                    Frame frame = frames.element();
                    String name = checkedText(parser.getText());
                    if (frame.members.containsKey(name)) throw new Rejected(Category.DUPLICATE_KEY);
                    frame.name = name;
                    continue;
                }
                case END_OBJECT, END_ARRAY -> value = frames.pop().seal();
                case VALUE_STRING -> value = new TextValue(checkedText(parser.getText()));
                case VALUE_NUMBER_INT, VALUE_NUMBER_FLOAT -> {
                    String lexical = parser.getText();
                    if (lexical.length() > limits.numberToken()) throw new Rejected(Category.NUMBER_TOKEN_LIMIT);
                    NumberValue number = new NumberValue(lexical);
                    numbers.add(number);
                    value = number;
                }
                case VALUE_TRUE -> value = Literal.TRUE;
                case VALUE_FALSE -> value = Literal.FALSE;
                case VALUE_NULL -> value = Literal.NULL;
                default -> throw new Rejected(Category.JSON_GRAMMAR);
            }
            if (frames.isEmpty()) {
                if (parser.nextToken() != null) throw new Rejected(Category.JSON_GRAMMAR);
                return value;
            }
            frames.element().add(value);
        }
        throw new Rejected(Category.JSON_GRAMMAR);
    }

    private String checkedText(String text) {
        if (text.codePointCount(0, text.length()) > limits.stringScalars()) {
            throw new Rejected(Category.STRING_LIMIT);
        }
        for (int i = 0; i < text.length();) {
            int scalar = text.codePointAt(i);
            if (scalar >= 0xd800 && scalar <= 0xdfff) throw new Rejected(Category.UNPAIRED_SURROGATE);
            if ((scalar >= 0xfdd0 && scalar <= 0xfdef) || (scalar & 0xffff) >= 0xfffe) {
                throw new Rejected(Category.NONCHARACTER);
            }
            i += Character.charCount(scalar);
        }
        return text;
    }

    private static final class Frame {
        private final Map<String, Value> members;
        private final List<Value> elements;
        private String name;

        private Frame(boolean object) {
            members = object ? new LinkedHashMap<>() : null;
            elements = object ? null : new ArrayList<>();
        }

        private void add(Value value) {
            if (members == null) elements.add(value);
            else members.put(name, value);
        }

        private Value seal() {
            return members == null ? new ArrayValue(elements) : new ObjectValue(members);
        }
    }
}
