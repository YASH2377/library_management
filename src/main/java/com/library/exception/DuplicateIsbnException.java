package com.library.exception;

/**
 * Custom exception thrown when trying to save or update a book with an ISBN that already exists.
 * Mapped to HTTP Status 409 Conflict.
 */
public class DuplicateIsbnException extends RuntimeException {
    public DuplicateIsbnException(String message) {
        super(message);
    }
}
