package com.tablemate.model;

import com.tablemate.enums.BookingStatus;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer table reservation and associated food pre-order.
 * Demonstrates Collections inside user-defined classes and method overloading.
 */
public class Reservation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private int restaurantId;
    private int tableId;
    private Integer userId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String arrivalTime;
    private double depositPaid;
    private List<OrderItem> orderItems;
    private BookingStatus status;

    public Reservation(int id, int restaurantId, int tableId, Integer userId, String customerName,
                       String customerEmail, String customerPhone, String arrivalTime,
                       double depositPaid, List<OrderItem> orderItems, BookingStatus status) {
        super(id);
        this.restaurantId = restaurantId;
        this.tableId = tableId;
        this.userId = userId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone != null ? customerPhone : "";
        this.arrivalTime = arrivalTime;
        this.depositPaid = depositPaid;
        this.orderItems = orderItems != null ? new ArrayList<>(orderItems) : new ArrayList<>();
        this.status = status != null ? status : BookingStatus.CONFIRMED;
    }

    // Overloaded update method for customer edits (Unit 1: Method Overloading)
    public void updateDetails(String customerName, String customerPhone, String arrivalTime) {
        if (customerName != null && !customerName.trim().isEmpty()) {
            this.customerName = customerName.trim();
        }
        if (customerPhone != null) {
            this.customerPhone = customerPhone.trim();
        }
        if (arrivalTime != null && !arrivalTime.trim().isEmpty()) {
            this.arrivalTime = arrivalTime.trim();
        }
    }

    // Overloaded update method for partner edits including status
    public void updateDetails(String customerName, String customerPhone, String arrivalTime, BookingStatus status) {
        updateDetails(customerName, customerPhone, arrivalTime);
        if (status != null) {
            this.status = status;
        }
    }

    @Override
    public String serializeRecord() {
        return id + "|rest=" + restaurantId + "|table=" + tableId + "|" + customerName + "|" + arrivalTime + "|" + status;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public int getTableId() {
        return tableId;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public double getDepositPaid() {
        return depositPaid;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
