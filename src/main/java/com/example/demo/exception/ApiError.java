package com.example.demo.exception;

import java.time.OffsetDateTime;

/**
 * Consistent error payload returned by {@link GlobalExceptionHandler} for every
 * failed request: {@code { timestamp, status, error, message, path }}.
 */
public record ApiError(
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
    public static ApiError of(org.springframework.http.HttpStatus status, String message, String path) {
        return new ApiError(OffsetDateTime.now(), status.value(), status.getReasonPhrase(), message, path);
    }
}
