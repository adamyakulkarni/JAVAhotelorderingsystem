package com.tablemate.model;

import com.tablemate.enums.TableStatus;

/**
 * Represents a dining table positioned on a restaurant's 2D visual floor plan.
 */
public class DiningTable extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private int restaurantId;
    private String tableNumber;
    private int capacity;
    private double posX;
    private double posY;
    private TableStatus status;

    public DiningTable(int id, int restaurantId, String tableNumber, int capacity, double posX, double posY, TableStatus status) {
        super(id);
        this.restaurantId = restaurantId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.posX = posX;
        this.posY = posY;
        this.status = status != null ? status : TableStatus.AVAILABLE;
    }

    @Override
    public String serializeRecord() {
        return id + "|" + restaurantId + "|" + tableNumber + "|" + capacity + "|" + posX + "|" + posY + "|" + status;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getPosX() {
        return posX;
    }

    public void setPosX(double posX) {
        this.posX = posX;
    }

    public double getPosY() {
        return posY;
    }

    public void setPosY(double posY) {
        this.posY = posY;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }
}
