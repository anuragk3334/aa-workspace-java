package com.example.demo.exception;

/**
 * Thrown when a request conflicts with the current state of a resource
 * (e.g. deleting a class section that still has students). Mapped to HTTP 409
 * by {@link GlobalExceptionHandler}.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
