package com.tablemate.interfaces;

/**
 * Contract for entities identified by an integer ID.
 * Demonstrates Unit 2 Interfaces with default and static interface methods.
 */
public interface Identifiable {
    int getId();

    /**
     * Default interface method returning a formatted entity identifier.
     */
    default String getDisplayCode() {
        return "#" + getId();
    }

    /**
     * Static interface method validating positive IDs.
     */
    static boolean isValidId(int id) {
        return id > 0;
    }
}
