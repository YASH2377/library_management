package com.library.exception;

/**
 * Custom exception thrown when incoming request data fails validation rules (e.g. missing name, invalid email).
 * Mapped to HTTP Status 400 Bad Request by the controller.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
