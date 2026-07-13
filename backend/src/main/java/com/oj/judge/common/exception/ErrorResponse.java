package com.oj.judge.common.exception;

import java.time.Instant;
import java.util.List;

/**
 * Standard error payload returned by {@link GlobalExceptionHandler}.
 */
public record ErrorResponse(
        boolean success,
        int status,
        String error,
        String message,
        String path,
        List<FieldViolation> fieldErrors,
        Instant timestamp) {

    public record FieldViolation(String field, String message) {}

    public static ErrorResponse of(int status, String error, String message, String path,
                                   List<FieldViolation> fieldErrors) {
        return new ErrorResponse(false, status, error, message, path, fieldErrors, Instant.now());
    }
}
