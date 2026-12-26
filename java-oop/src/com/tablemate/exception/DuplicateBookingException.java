package com.tablemate.exception;

/**
 * Thrown when a booking or account email conflicts with an existing record (HTTP 409).
 */
public class DuplicateBookingException extends TablemateException {
    private static final long serialVersionUID = 1L;

    public DuplicateBookingException(String message) {
        super(409, message);
    }
}
