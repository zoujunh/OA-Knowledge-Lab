package com.oaknowledgelab.backend.content;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

import static com.oaknowledgelab.backend.content.StrictJsonPrevalidator.*;

/** WP-05 §6.1 identity bytes. Loading a model and verifying its external artifacts are separate gates. */
public final class ModelRuntimeIdentity {
    private static final String ID = "model-runtime-identity-jcs-v2";
    private static final String SPEC = "73684ebb3f42ad41f61a7e831f8c85b3cbfedfaa";
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;
    private static final StrictJsonPrevalidator VALIDATOR = new StrictJsonPrevalidator(new Profile() {
        @Override
        public ProfileIdentity identity() {
            String configuration = "WP-05 §6.1;blob=" + SPEC + ";limits=" + LAB_LIMITS;
            return new ProfileIdentity(ID, "2", ContentSha256.digest(configuration.getBytes(StandardCharsets.UTF_8)));
        }

        @Override
        public void validate(Value value) {
            validateIdentity(value);
        }
    }, LAB_LIMITS);

    private ModelRuntimeIdentity() {}

    public static ValidatedJson validate(byte[] bytes) {
        return VALIDATOR.validate(bytes);
    }

    private static void validateIdentity(Value value) {
        var fields = object(value, "schema_version", "provider", "runtime_name", "runtime_version",
                "model_repository", "model_revision", "artifact_kind", "artifact_digest", "weights_digest",
                "quantization", "tokenizer_identity", "input_templates", "runtime_input_transform", "dimension",
                "query_prefix", "document_prefix", "pooling", "backend_normalization", "normalization");
        require(ID.equals(text(fields.get("schema_version"))));
        require(within(text(fields.get("provider")), 191));
        nonempty(fields.get("runtime_name"));
        nonempty(fields.get("runtime_version"));
        String repository = nonempty(fields.get("model_repository"));
        String revision = nonempty(fields.get("model_revision"));
        require(!repository.contains("@") && !revision.contains("@") && within(repository + "@" + revision, 191));
        require(Set.of("single-file", "file-set-jcs-v1").contains(text(fields.get("artifact_kind"))));
        hash(fields.get("artifact_digest"));
        if (fields.get("weights_digest") != Literal.NULL) hash(fields.get("weights_digest"));
        if (fields.get("quantization") != Literal.NULL) boundedAscii(fields.get("quantization"));
        tokenizer(fields.get("tokenizer_identity"));
        var templates = object(fields.get("input_templates"), "query", "document");
        template(templates.get("query"));
        template(templates.get("document"));
        var transform = object(fields.get("runtime_input_transform"), "text_wrapper_sha256", "token_wrapper_sha256",
                "mask_and_position_rules_sha256", "max_input_tokens");
        hash(transform.get("text_wrapper_sha256"));
        hash(transform.get("token_wrapper_sha256"));
        hash(transform.get("mask_and_position_rules_sha256"));
        integer(transform.get("max_input_tokens"));
        integer(fields.get("dimension"));
        text(fields.get("query_prefix"));
        text(fields.get("document_prefix"));
        boundedAscii(fields.get("pooling"));
        normalization(fields.get("backend_normalization"));
        require("l2-f32-java-v2".equals(text(fields.get("normalization"))));
    }

    private static void tokenizer(Value value) {
        var fields = object(value, "name", "revision", "files_sha256", "implementation", "implementation_version",
                "normalizer", "special_tokens", "padding", "truncation");
        nonempty(fields.get("name"));
        nonempty(fields.get("revision"));
        hash(fields.get("files_sha256"));
        for (String key : new String[]{"implementation", "implementation_version", "normalizer", "special_tokens",
                "padding", "truncation"}) {
            nonempty(fields.get(key));
        }
    }

    private static void template(Value value) {
        var fields = object(value, "id", "version", "content_sha256");
        nonempty(fields.get("id"));
        nonempty(fields.get("version"));
        hash(fields.get("content_sha256"));
    }

    private static void normalization(Value value) {
        var fields = object(value, "mode", "algorithm", "precision", "implementation", "implementation_version");
        String mode = text(fields.get("mode"));
        if ("none".equals(mode)) {
            require(fields.get("algorithm") == Literal.NULL && fields.get("precision") == Literal.NULL
                    && fields.get("implementation") == Literal.NULL && fields.get("implementation_version") == Literal.NULL);
            return;
        }
        require("l2".equals(mode));
        nonempty(fields.get("algorithm"));
        var precision = object(fields.get("precision"), "input", "accumulation", "output");
        nonempty(precision.get("input"));
        nonempty(precision.get("accumulation"));
        nonempty(precision.get("output"));
        nonempty(fields.get("implementation"));
        nonempty(fields.get("implementation_version"));
    }

    private static Map<String, Value> object(Value value, String... keys) {
        if (value instanceof ObjectValue object && object.members().keySet().equals(Set.of(keys))) {
            return object.members();
        }
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static String text(Value value) {
        if (value instanceof TextValue text) return text.text();
        throw new Rejected(Category.SCHEMA_INVALID);
    }

    private static String nonempty(Value value) {
        String text = text(value);
        require(!text.isEmpty());
        return text;
    }

    private static boolean within(String text, int length) {
        return !text.isEmpty() && text.codePointCount(0, text.length()) <= length;
    }

    private static void boundedAscii(Value value) {
        String text = nonempty(value);
        require(text.length() <= 64 && text.chars().allMatch(c -> c <= 0x7f));
    }

    private static void hash(Value value) {
        require(text(value).matches("[0-9a-f]{64}"));
    }

    private static void integer(Value value) {
        if (!(value instanceof NumberValue number)) throw new Rejected(Category.SCHEMA_INVALID);
        number.safeInteger(1, MAX_SAFE_INTEGER);
    }

    private static void require(boolean condition) {
        if (!condition) throw new Rejected(Category.SCHEMA_INVALID);
    }
}
