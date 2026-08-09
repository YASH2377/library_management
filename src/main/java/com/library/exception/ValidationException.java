package com.library.exception;

import java.util.Collections;
import java.util.Map;

/**
 * Custom exception thrown when incoming request data fails validation rules.
 * Holds optional field-level validation error messages.
 * Mapped to HTTP Status 400 Bad Request by the controller.
 */
public class ValidationException extends RuntimeException {
    private final Map<String, String> errors;

    public ValidationException(String message) {
        super(message);
        this.errors = Collections.emptyMap();
    }

    public ValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors != null ? errors : Collections.emptyMap();
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
