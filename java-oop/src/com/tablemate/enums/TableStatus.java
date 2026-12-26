package com.tablemate.enums;

/**
 * Represents the availability status of a dining table on the floor plan.
 */
public enum TableStatus {
    AVAILABLE("AVAILABLE"),
    BOOKED("BOOKED");

    private final String label;

    TableStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
