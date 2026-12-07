package com.oaknowledgelab.backend.web;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {

    @GetMapping(path = "/api/lab/v1/health", produces = MediaType.APPLICATION_JSON_VALUE)
    ApiResponse.Success<HealthData> health(HttpServletRequest request) {
        return new ApiResponse.Success<>(new HealthData("UP", "bootstrap"), TraceIdFilter.forRequest(request));
    }

    record HealthData(String status, String scope) {}
}
