package com.tablemate.exception;

/**
 * Thrown when authentication fails or role permissions are insufficient (HTTP 401/403).
 */
public class UnauthorizedAccessException extends TablemateException {
    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(int statusCode, String message) {
        super(statusCode, message);
    }
}
