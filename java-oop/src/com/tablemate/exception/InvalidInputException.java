package com.tablemate.exception;

/**
 * Thrown when request parameters or domain input fail validation (HTTP 400).
 */
public class InvalidInputException extends TablemateException {
    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(400, message);
    }
}
