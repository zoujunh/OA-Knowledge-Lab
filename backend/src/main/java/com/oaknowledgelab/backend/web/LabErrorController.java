package com.oaknowledgelab.backend.web;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LabErrorController implements ErrorController {

    @RequestMapping("/error")
    ResponseEntity<ApiResponse.Failure> error(HttpServletRequest request, HttpServletResponse response) {
        var failure = classify(request);
        String traceId = TraceIdFilter.forRequest(request);
        response.setHeader(TraceIdFilter.HEADER, traceId);
        return ResponseEntity.status(failure.status())
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ApiResponse.Failure(failure.error(), traceId));
    }

    private static Failure classify(HttpServletRequest request) {
        if (request.getDispatcherType() != DispatcherType.ERROR) {
            return notFound();
        }
        if (request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE) instanceof Integer status) {
            return switch (status) {
                case 400 -> new Failure(HttpStatus.BAD_REQUEST,
                        new ApiResponse.ApiError("VALIDATION_ERROR", "Invalid request"));
                case 405 -> new Failure(HttpStatus.METHOD_NOT_ALLOWED,
                        new ApiResponse.ApiError("VALIDATION_ERROR", "Method not allowed"));
                case 406 -> new Failure(HttpStatus.NOT_ACCEPTABLE,
                        new ApiResponse.ApiError("VALIDATION_ERROR", "Not acceptable"));
                case 413 -> new Failure(HttpStatus.PAYLOAD_TOO_LARGE,
                        new ApiResponse.ApiError("VALIDATION_ERROR", "Payload too large"));
                case 415 -> new Failure(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        new ApiResponse.ApiError("VALIDATION_ERROR", "Unsupported media type"));
                case 404 -> notFound();
                default -> internalError();
            };
        }
        return internalError();
    }

    private static Failure notFound() {
        return new Failure(HttpStatus.NOT_FOUND,
                new ApiResponse.ApiError("NOT_FOUND_OR_NOT_VISIBLE", "Resource not found"));
    }

    private static Failure internalError() {
        return new Failure(HttpStatus.INTERNAL_SERVER_ERROR,
                new ApiResponse.ApiError("INTERNAL_ERROR", "Request could not be completed"));
    }

    private record Failure(HttpStatus status, ApiResponse.ApiError error) {}
}
