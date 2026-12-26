package com.tablemate.enums;

import com.tablemate.exception.InvalidInputException;

/**
 * Represents the lifecycle status of a table reservation.
 */
public enum BookingStatus {
    CONFIRMED("CONFIRMED"),
    COMPLETED("COMPLETED"),
    CANCELLED("CANCELLED");

    private final String label;

    BookingStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static BookingStatus fromStringStrict(String text) throws InvalidInputException {
        if (text == null) {
            throw new InvalidInputException("Invalid reservation status.");
        }
        String upper = text.trim().toUpperCase();
        for (BookingStatus status : BookingStatus.values()) {
            if (status.label.equals(upper)) {
                return status;
            }
        }
        throw new InvalidInputException("Invalid reservation status.");
    }
}
