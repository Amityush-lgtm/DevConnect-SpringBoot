package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.Map;

// The JSON we send back when something goes wrong (400, 404 or 409).
// Every error has the same shape, so the client always knows what to expect.
// fieldErrors is only filled in for validation errors, e.g. {"email": "Email must be a valid email address"}
public class ErrorResponseDTO {

    private final LocalDateTime timestamp = LocalDateTime.now();
    private final int status;
    private final String error;
    private final String message;
    private final Map<String, String> fieldErrors;

    public ErrorResponseDTO(int status, String error, String message, Map<String, String> fieldErrors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.fieldErrors = fieldErrors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
