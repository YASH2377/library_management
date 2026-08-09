package com.library.exception;

/**
 * Custom exception thrown when query parameters (page, size, sort, order) fail validation rules.
 * Mapped to HTTP Status 400 Bad Request.
 */
public class InvalidQueryParamException extends RuntimeException {
    public InvalidQueryParamException(String message) {
        super(message);
    }
}
