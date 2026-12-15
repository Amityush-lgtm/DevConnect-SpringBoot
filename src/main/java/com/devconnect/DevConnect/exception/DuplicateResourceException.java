package com.devconnect.DevConnect.exception;

// We throw this when saving would create a duplicate,
// e.g. an email or phone number that another developer already uses.
// GlobalExceptionHandler turns it into a 409 Conflict.
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
