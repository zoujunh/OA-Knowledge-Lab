package com.oaknowledgelab.backend.web;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public sealed interface ApiResponse permits ApiResponse.Success, ApiResponse.Failure {

    String traceId();

    record Success<T>(T data, String traceId) implements ApiResponse {

        @JsonProperty("success")
        public boolean success() {
            return true;
        }
    }

    record Failure(ApiError error, String traceId) implements ApiResponse {

        @JsonProperty("success")
        public boolean success() {
            return false;
        }
    }

    record ApiError(String code, String message, Map<String, Object> details) {

        ApiError(String code, String message) {
            this(code, message, Map.of());
        }
    }
}
