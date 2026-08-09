package com.library.exception;

/**
 * Custom exception thrown when a Book with a given ID is not found in the database.
 *
 * Educational Notes:
 * - Extends RuntimeException (unchecked) so callers don't need try/catch at every call site.
 * - The controller layer catches this and converts it to a 404 HTTP response.
 * - Custom exceptions make error handling explicit — instead of checking for null,
 *   the code throws a descriptive exception that the controller translates to HTTP.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String message) {
        super(message);
    }
}
