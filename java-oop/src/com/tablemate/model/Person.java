package com.tablemate.model;

import com.tablemate.enums.UserRole;
import com.tablemate.interfaces.Auditable;

/**
 * Abstract base class for all Tablemate system accounts.
 * Extended by Customer, PartnerOwner, and AdminUser for Dynamic Method Dispatch (Unit 2).
 */
public abstract class Person extends BaseEntity implements Auditable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String passwordHash;
    private String phone;
    private UserRole role;
    private Integer restaurantId;

    public Person(int id, String name, String email, String passwordHash, UserRole role, Integer restaurantId, String phone) {
        super(id);
        this.name = name;
        this.email = email != null ? email.trim().toLowerCase() : "";
        this.passwordHash = passwordHash;
        this.role = role;
        this.restaurantId = restaurantId;
        this.phone = phone != null ? phone : "";
    }

    /**
     * Abstract method overridden by subclasses to return their portal hash route.
     */
    public abstract String getDashboardRoute();

    /**
     * Final method inherited unchanged by all user types (Unit 2).
     */
    public final String getIdentityTag() {
        return this.name + " <" + this.email + "> [" + this.role.getValue() + "]";
    }

    @Override
    public String toLogEntry() {
        return "USER " + getDisplayCode() + ": " + getIdentityTag();
    }

    @Override
    public String serializeRecord() {
        return id + "|" + role.getValue() + "|" + name + "|" + email + "|" + phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : "";
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone : "";
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Integer getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Integer restaurantId) {
        this.restaurantId = restaurantId;
    }
}
