package com.devconnect.DevConnect.exception;

/**
 * Thrown when a create/update would violate a uniqueness rule
 * (e.g. an email or phone number that is already registered).
 * Mapped to HTTP 409 by {@link GlobalExceptionHandler}.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
