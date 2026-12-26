package com.tablemate.enums;

/**
 * Enumerates the three role-based account types in Tablemate.
 * Demonstrates Unit 4 Enumerations with fields and helper methods.
 */
public enum UserRole {
    CUSTOMER("customer"),
    RESTAURANT("restaurant"),
    ADMIN("admin");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Parses a role string into a UserRole enum, defaulting to CUSTOMER.
     */
    public static UserRole fromString(String text) {
        if (text == null) {
            return CUSTOMER;
        }
        String clean = text.trim().toLowerCase();
        for (UserRole role : UserRole.values()) {
            if (role.value.equals(clean)) {
                return role;
            }
        }
        return CUSTOMER;
    }
}
