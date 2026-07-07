package com.example.demo.exception;

/**
 * Thrown when creating/updating an entity would violate a uniqueness constraint
 * (e.g. duplicate roll number). A {@link ConflictException}, so it maps to HTTP 409.
 */
public class DuplicateResourceException extends ConflictException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
