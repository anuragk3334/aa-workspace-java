package com.example.demo.exception;

/**
 * Thrown when a request is well-formed but violates a domain rule (e.g. marking
 * attendance for a non-current date, or for a student outside the section).
 * Mapped to HTTP 422 by {@link GlobalExceptionHandler}.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
