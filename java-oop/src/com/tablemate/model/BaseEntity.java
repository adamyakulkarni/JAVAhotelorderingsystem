package com.tablemate.model;

import com.tablemate.interfaces.Identifiable;
import com.tablemate.interfaces.Persistable;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base entity providing common identity and creation timestamp fields.
 * Demonstrates abstract classes, access control (protected/final), and inheritance (Unit 1 & 2).
 */
public abstract class BaseEntity implements Identifiable, Persistable, Serializable {
    private static final long serialVersionUID = 1L;

    protected int id;
    protected String createdAt;

    public BaseEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public BaseEntity(int id, String createdAt) {
        this.id = id;
        this.createdAt = (createdAt != null && !createdAt.isEmpty())
                ? createdAt
                : LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public int getId() {
        return id;
    }

    /**
     * Final method cannot be overridden by subclasses (Unit 2: final with inheritance).
     */
    public final int getEntityId() {
        return this.id;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
