package com.library.exception;

/**
 * Domain Exception representing HTTP 403 Forbidden (authenticated user lacking role permissions).
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
