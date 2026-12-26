package com.tablemate.exception;

/**
 * Thrown when a requested restaurant, table, menu item, user, or booking is missing (HTTP 404).
 */
public class ResourceNotFoundException extends TablemateException {
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(404, message);
    }
}
