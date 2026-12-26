package com.tablemate.model;

import com.tablemate.enums.UserRole;

/**
 * Restaurant Partner account linked to a specific restaurant venue.
 */
public class PartnerOwner extends Person {
    private static final long serialVersionUID = 1L;

    public PartnerOwner(int id, String name, String email, String passwordHash, Integer restaurantId, String phone) {
        super(id, name, email, passwordHash, UserRole.RESTAURANT, restaurantId, phone);
    }

    @Override
    public String getDashboardRoute() {
        return "#dashboard";
    }

    @Override
    public String toLogEntry() {
        return "PARTNER " + getDisplayCode() + ": " + getName() + " -> Restaurant #" + getRestaurantId();
    }
}
