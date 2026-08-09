package com.library.exception;

/**
 * Domain Exception representing HTTP 401 Unauthorized (missing or invalid Bearer token).
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
