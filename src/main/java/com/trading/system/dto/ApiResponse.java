package com.trading.system.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

/**
 * Unified API response wrapper for both success and error responses.
 * Error field is excluded when null (i.e., when success is true).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
    boolean success,
    T data,
    ErrorDetails error,
    String timestamp
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, Instant.now().toString());
    }

    public static ApiResponse<Void> error(String message) {
        return new ApiResponse<>(false, null, new ErrorDetails(message, null), Instant.now().toString());
    }

    public static ApiResponse<Void> error(String message, String code) {
        return new ApiResponse<>(false, null, new ErrorDetails(message, code), Instant.now().toString());
    }

    // For validation errors with field details
    public static <T> ApiResponse<T> validationError(String message, String code, T fieldErrors) {
        return new ApiResponse<>(false, fieldErrors, new ErrorDetails(message, code), Instant.now().toString());
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ErrorDetails(
        String message,
        String code
    ) {}
}

