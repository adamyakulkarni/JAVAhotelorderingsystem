package com.tablemate.model;

import com.tablemate.enums.UserRole;

/**
 * Customer account subclass demonstrating super(), overriding, and Dynamic Method Dispatch.
 */
public class Customer extends Person {
    private static final long serialVersionUID = 1L;

    public Customer(int id, String name, String email, String passwordHash, String phone) {
        super(id, name, email, passwordHash, UserRole.CUSTOMER, null, phone);
    }

    @Override
    public String getDashboardRoute() {
        return "#my-bookings";
    }

    @Override
    public String toLogEntry() {
        return "CUSTOMER " + getDisplayCode() + ": " + getName() + " (" + getEmail() + ")";
    }
}
