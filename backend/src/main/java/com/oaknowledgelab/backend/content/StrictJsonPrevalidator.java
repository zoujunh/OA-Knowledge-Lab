package com.oaknowledgelab.backend.content;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
            if (bytes < 1 || depth < 1 || depth > 64 || numberToken < 1 || stringScalars < 1) {
                throw new IllegalArgumentException("JSON budgets must be positive, with at most 64 container levels");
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
        private static final NumberValue[] DIGITS = "0123456789".chars()
                .mapToObj(c -> new NumberValue(Character.toString(c))).toArray(NumberValue[]::new);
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
            if (lexical.length() == 1) return lexical.charAt(0) - '0';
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

    StrictJsonPrevalidator(Profile profile, Limits limits) {
        this.profile = Objects.requireNonNull(profile);
        this.identity = Objects.requireNonNull(profile.identity());
        this.limits = Objects.requireNonNull(limits);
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

        Value root = new Scanner(decoded).document();
        profile.validate(root);
        verifyProfileSource();
        checkFinite(root);
        return new ValidatedJson(owned, identity, root);
    }

    private void verifyProfileSource() {
        if (!identity.equals(profile.identity())) throw new Rejected(Category.INPUT_SOURCE_MISMATCH);
    }

    private static void checkFinite(Value value) {
        if (value instanceof NumberValue number) {
            number.binary64();
        } else if (value instanceof ArrayValue array) {
            array.elements().forEach(StrictJsonPrevalidator::checkFinite);
        } else if (value instanceof ObjectValue object) {
            object.members().values().forEach(StrictJsonPrevalidator::checkFinite);
        }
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

    /** Reads each key before its colon or value. A token's grammar precedes its semantic checks. */
    private final class Scanner {
        private final String source;
        private int at;

        Scanner(String source) { this.source = source; }

        Value document() {
            Value root = value(0);
            whitespace();
            if (at != source.length()) throw grammar();
            return root;
        }

        Value value(int depth) {
            whitespace();
            return switch (peek()) {
                case '{' -> object(depth + 1);
                case '[' -> array(depth + 1);
                case '"' -> new TextValue(string());
                case 't' -> literal("true", Literal.TRUE);
                case 'f' -> literal("false", Literal.FALSE);
                case 'n' -> literal("null", Literal.NULL);
                default -> number();
            };
        }

        Value object(int depth) {
            open(depth);
            if (take('}')) return new ObjectValue(Map.of());
            var members = new LinkedHashMap<String, Value>();
            do {
                whitespace();
                String key = string();
                if (members.containsKey(key)) throw new Rejected(Category.DUPLICATE_KEY);
                whitespace();
                expect(':');
                members.put(key, value(depth));
                whitespace();
            } while (take(','));
            expect('}');
            return new ObjectValue(members);
        }

        Value array(int depth) {
            open(depth);
            if (take(']')) return new ArrayValue(List.of());
            var elements = new ArrayList<Value>();
            do {
                elements.add(value(depth));
                whitespace();
            } while (take(','));
            expect(']');
            return new ArrayValue(elements);
        }

        void open(int depth) {
            if (depth > limits.depth()) throw new Rejected(Category.DEPTH_LIMIT);
            at++;
            whitespace();
        }

        Value literal(String token, Literal value) {
            if (!source.startsWith(token, at)) throw grammar();
            at += token.length();
            return value;
        }

        Value number() {
            int start = at;
            take('-');
            if (take('0')) {
                if (digit(peek())) throw grammar();
            } else {
                digits();
            }
            if (take('.')) digits();
            if (take('e') || take('E')) {
                if (!take('-')) take('+');
                digits();
            }
            if (at - start > limits.numberToken()) throw new Rejected(Category.NUMBER_TOKEN_LIMIT);
            if (at - start == 1) return NumberValue.DIGITS[source.charAt(start) - '0'];
            return new NumberValue(source.substring(start, at));
        }

        void digits() {
            if (!digit(peek())) throw grammar();
            do { at++; } while (digit(peek()));
        }

        String string() {
            expect('"');
            int start = at;
            StringBuilder escaped = null;
            while (at < source.length()) {
                char ch = source.charAt(at++);
                if (ch == '"') {
                    String token = escaped == null ? source.substring(start, at - 1)
                            : escaped.append(source, start, at - 1).toString();
                    return checkedText(token);
                }
                if (ch < 0x20) throw grammar();
                if (ch == '\\') {
                    if (escaped == null) escaped = new StringBuilder();
                    escaped.append(source, start, at - 1);
                    escaped.append(escape());
                    start = at;
                }
            }
            throw grammar();
        }

        char escape() {
            if (at == source.length()) throw grammar();
            return switch (source.charAt(at++)) {
                case '"', '\\', '/' -> source.charAt(at - 1);
                case 'b' -> '\b';
                case 'f' -> '\f';
                case 'n' -> '\n';
                case 'r' -> '\r';
                case 't' -> '\t';
                case 'u' -> hex();
                default -> throw grammar();
            };
        }

        char hex() {
            int value = 0;
            for (int i = 0; i < 4; i++) {
                char ch = peek();
                int digit = ch <= 0x7f ? Character.digit(ch, 16) : -1;
                if (digit < 0) throw grammar();
                value = value * 16 + digit;
                at++;
            }
            return (char) value;
        }

        void whitespace() {
            while (" \r\n\t".indexOf(peek()) >= 0) at++;
        }

        char peek() { return at == source.length() ? '\0' : source.charAt(at); }

        boolean take(char ch) {
            if (peek() != ch) return false;
            at++;
            return true;
        }

        void expect(char ch) {
            if (!take(ch)) throw grammar();
        }
    }

    private static boolean digit(char ch) { return ch >= '0' && ch <= '9'; }

    private static Rejected grammar() { return new Rejected(Category.JSON_GRAMMAR); }
}
