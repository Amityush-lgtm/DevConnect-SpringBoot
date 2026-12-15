package com.devconnect.DevConnect.exception;

// We throw this when something we look for doesn't exist,
// e.g. GET /developers/999 when there is no developer 999.
// GlobalExceptionHandler turns it into a 404 Not Found.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id " + id);
    }
}
