package com.tablemate.enums;

/**
 * Standard menu categories displayed on the pre-order screen.
 */
public enum MenuCategory {
    APPETIZERS("Appetizers"),
    MAIN_COURSE("Main Course"),
    DESSERTS("Desserts"),
    BEVERAGES("Beverages");

    private final String displayName;

    MenuCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static String normalize(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return MAIN_COURSE.displayName;
        }
        String trimmed = raw.trim();
        for (MenuCategory cat : values()) {
            if (cat.displayName.equalsIgnoreCase(trimmed)) {
                return cat.displayName;
            }
        }
        return trimmed;
    }
}
