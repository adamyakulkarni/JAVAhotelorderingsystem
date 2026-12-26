package com.tablemate.exception;

/**
 * Base user-defined exception for Tablemate domain and API errors (Unit 3).
 */
public class TablemateException extends Exception {
    private static final long serialVersionUID = 1L;
    private final int statusCode;

    public TablemateException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
