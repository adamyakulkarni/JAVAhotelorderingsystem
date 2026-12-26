package com.tablemate.model;

import com.tablemate.enums.UserRole;

/**
 * System Administrator account with full portal privileges.
 */
public class AdminUser extends Person {
    private static final long serialVersionUID = 1L;

    public AdminUser(int id, String name, String email, String passwordHash, String phone) {
        super(id, name, email, passwordHash, UserRole.ADMIN, null, phone);
    }

    @Override
    public String getDashboardRoute() {
        return "#admin";
    }

    @Override
    public String toLogEntry() {
        return "ADMIN " + getDisplayCode() + ": " + getName();
    }
}
