package com.tablemate.util;

/**
 * Simple Generic wrapper class with a single type parameter <T> (Unit 5).
 */
public class ApiResult<T> {
    private final boolean success;
    private final T data;
    private final String message;

    public ApiResult(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }
}
