package com.library.exception;

/**
 * Custom exception thrown when a Member with a given ID is not found in the database.
 * Mapped to HTTP Status 404 Not Found by the controller.
 */
public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(String message) {
        super(message);
    }
}
