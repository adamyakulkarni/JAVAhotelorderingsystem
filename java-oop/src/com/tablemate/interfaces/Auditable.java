package com.tablemate.interfaces;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Contract for entities that emit audit logs.
 * Demonstrates default, static, and private interface methods (Unit 2).
 */
public interface Auditable {
    String toLogEntry();

    default String toTimestampedLog() {
        return "[" + currentTimestamp() + "] " + sanitize(toLogEntry());
    }

    static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input.replace('\n', ' ').replace('\r', ' ').trim();
    }

    private String currentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
