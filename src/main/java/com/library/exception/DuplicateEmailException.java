package com.library.exception;

/**
 * Custom exception thrown when attempting to create or update a Member with an email
 * that is already assigned to another member.
 * Mapped to HTTP Status 409 Conflict by the controller.
 */
public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
