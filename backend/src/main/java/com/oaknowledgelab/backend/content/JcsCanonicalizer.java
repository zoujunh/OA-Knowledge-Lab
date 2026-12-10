package com.oaknowledgelab.backend.content;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static com.oaknowledgelab.backend.content.StrictJsonPrevalidator.*;

/** Offline RFC 8785 candidate. Production use requires WP-05 D-17 approval and cross-language verification. */
public final class JcsCanonicalizer {
    private static final String HEX = "0123456789abcdef";

    private JcsCanonicalizer() {}

    /** Verify an already validated authority payload against its pinned profile and stored byte hash. */
    public static void requireCanonical(ValidatedJson json, ProfileIdentity expectedProfile, String storedHash) {
        if (json == null || !json.profile().equals(expectedProfile) || !json.inputSha256().equals(storedHash)
                || !Arrays.equals(json.inputBytes(), canonicalize(json))) {
            throw new Rejected(Category.INPUT_SOURCE_MISMATCH);
        }
    }

    public static byte[] canonicalize(ValidatedJson json) {
        if (json == null) throw new Rejected(Category.INPUT_SOURCE_MISMATCH);
        return render(json.root());
    }

    /** The frozen BuildSourceSnapshot projects each entry without its own hash. */
    static void verifyBuildSourceEntries(ValidatedJson json) {
        if (!"build-source-snapshot-jcs-v3".equals(json.profile().id())) {
            throw new Rejected(Category.INPUT_SOURCE_MISMATCH);
        }
        var root = (ObjectValue) json.root();
        var sources = (ArrayValue) root.members().get("sources");
        for (var source : sources.elements()) {
            var fields = new HashMap<>(((ObjectValue) source).members());
            var expected = (TextValue) fields.remove("snapshot_entry_hash");
            if (!ContentSha256.digest(render(new ObjectValue(fields))).equals(expected.text())) {
                throw new Rejected(Category.SCHEMA_INVALID);
            }
        }
    }

    private static byte[] render(Value root) {
        StringBuilder output = new StringBuilder();
        append(root, output, new HashMap<>());
        return output.toString().getBytes(StandardCharsets.UTF_8);
    }

    // All inputs are sealed at at most 64 container levels.
    private static void append(Value value, StringBuilder output, Map<String, String> numbers) {
        if (value instanceof ObjectValue object) {
            output.append('{');
            var keys = new ArrayList<>(object.members().keySet());
            keys.sort(String::compareTo);
            for (int i = 0; i < keys.size(); i++) {
                if (i != 0) output.append(',');
                String key = keys.get(i);
                quote(output, key);
                output.append(':');
                append(object.members().get(key), output, numbers);
            }
            output.append('}');
        } else if (value instanceof ArrayValue array) {
            output.append('[');
            var elements = array.elements();
            for (int i = 0; i < elements.size(); i++) {
                if (i != 0) output.append(',');
                append(elements.get(i), output, numbers);
            }
            output.append(']');
        } else if (value instanceof TextValue text) {
            quote(output, text.text());
        } else if (value instanceof NumberValue number) {
            String lexical = number.lexical();
            if (lexical.length() == 1) {
                output.append(lexical);
            } else {
                String canonical = numbers.get(lexical);
                if (canonical == null) {
                    canonical = format(number.binary64());
                    if (numbers.size() < 1024) numbers.put(lexical, canonical);
                }
                output.append(canonical);
            }
        } else if (value instanceof Literal literal) {
            output.append(switch (literal) {
                case TRUE -> "true";
                case FALSE -> "false";
                case NULL -> "null";
            });
        }
    }

    private static void quote(StringBuilder output, String text) {
        output.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> output.append("\\\"");
                case '\\' -> output.append("\\\\");
                case '\b' -> output.append("\\b");
                case '\t' -> output.append("\\t");
                case '\n' -> output.append("\\n");
                case '\f' -> output.append("\\f");
                case '\r' -> output.append("\\r");
                default -> {
                    if (c < 0x20) output.append("\\u00").append(HEX.charAt(c >>> 4)).append(HEX.charAt(c & 15));
                    else output.append(c);
                }
            }
        }
        output.append('"');
    }

    private static String format(double binary64) {
        if (binary64 == 0) return "0";
        boolean negative = binary64 < 0;
        double magnitude = Math.abs(binary64);
        BigDecimal exact = new BigDecimal(magnitude);
        int exponent = exact.precision() - exact.scale() - 1;

        // At each digit length, only the two decimals bracketing the exact value can be closest.
        // HALF_EVEN selects the nearest including ties. Check both sides because a binary64 rounding
        // interval can be asymmetric at powers of two.
        for (int digits = 1; digits <= 17; digits++) {
            int scale = digits - 1 - exponent;
            BigDecimal nearest = exact.setScale(scale, RoundingMode.HALF_EVEN);
            if (Double.parseDouble(nearest.toString()) == magnitude) return render(nearest, negative);
            RoundingMode otherSide = nearest.compareTo(exact) < 0 ? RoundingMode.CEILING : RoundingMode.FLOOR;
            BigDecimal other = exact.setScale(scale, otherSide);
            if (Double.parseDouble(other.toString()) == magnitude) return render(other, negative);
        }
        throw new IllegalStateException("No round-tripping binary64 decimal");
    }

    private static String render(BigDecimal candidate, boolean negative) {
        BigDecimal decimal = candidate.stripTrailingZeros();
        String sign = negative ? "-" : "";
        int exponent = decimal.precision() - decimal.scale() - 1;
        if (exponent >= -6 && exponent < 21) return sign + decimal.toPlainString();
        String digits = decimal.unscaledValue().toString();
        String mantissa = digits.length() == 1 ? digits : digits.charAt(0) + "." + digits.substring(1);
        return sign + mantissa + "e" + (exponent >= 0 ? "+" : "") + exponent;
    }
}
