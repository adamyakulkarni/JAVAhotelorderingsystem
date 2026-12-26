package com.tablemate.service;

import com.tablemate.enums.BookingStatus;
import com.tablemate.exception.DuplicateBookingException;
import com.tablemate.exception.InvalidInputException;
import com.tablemate.exception.ResourceNotFoundException;
import com.tablemate.exception.TablemateException;
import com.tablemate.model.DiningTable;
import com.tablemate.model.OrderItem;
import com.tablemate.model.Reservation;
import com.tablemate.model.Restaurant;
import com.tablemate.storage.DataStore;
import com.tablemate.util.SecurityUtil.TokenClaims;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles reservations, double-booking synchronization, overloaded deposit math,
 * and customer booking edit/cancel actions.
 */
public class BookingService {
    public static final double DEFAULT_DEPOSIT_RATE = 0.20;
    private final DataStore store;

    public BookingService(DataStore store) {
        this.store = store;
    }

    // Method Overloading (Unit 1)
    public double calculateDeposit(double totalAmount) {
        return calculateDeposit(totalAmount, DEFAULT_DEPOSIT_RATE);
    }

    public double calculateDeposit(double totalAmount, double rate) {
        return ((int) Math.round(totalAmount * rate * 100.0)) / 100.0;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> checkout(Map<String, Object> body, TokenClaims claims) throws TablemateException {
        int restaurantId = toInt(body.get("restaurantId"), 0);
        int tableId = toInt(body.get("tableId"), 0);
        String customerName = AuthService.str(body.get("customerName"));
        String customerEmail = AuthService.str(body.get("customerEmail"));
        String customerPhone = AuthService.str(body.get("customerPhone"));
        String arrivalTime = AuthService.str(body.get("arrivalTime"));

        Object rawItems = body.get("cartItems");
        if (restaurantId <= 0 || tableId <= 0 || customerName.isEmpty() || arrivalTime.isEmpty()
                || !(rawItems instanceof List) || ((List<?>) rawItems).isEmpty()) {
            throw new InvalidInputException("Missing required booking details or empty cart");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;
        for (Object obj : (List<Object>) rawItems) {
            if (obj instanceof Map) {
                Map<String, Object> im = (Map<String, Object>) obj;
                int itemId = toInt(im.get("id"), 0);
                String itemName = AuthService.str(im.get("name"));
                double price = AuthService.dbl(im.get("price"), 0.0);
                int qty = toInt(im.get("quantity"), 1);
                OrderItem oi = new OrderItem(itemId, itemName, price, qty);
                orderItems.add(oi);
                totalAmount += oi.getLineTotal();
            }
        }

        double roundedTotal = ((int) Math.round(totalAmount * 100.0)) / 100.0;
        double deposit = calculateDeposit(roundedTotal);

        synchronized (store) {
            if (store.hasConfirmedBookingConflict(tableId, arrivalTime, null)) {
                throw new DuplicateBookingException("Table is already booked for this time slot.");
            }

            Integer userId = claims != null ? Integer.valueOf(claims.getId()) : null;
            String emailToSave = !customerEmail.isEmpty() ? customerEmail : (claims != null ? claims.getEmail() : null);

            int bookingId = store.allocateReservationId();
            Reservation res = new Reservation(
                    bookingId, restaurantId, tableId, userId,
                    customerName, emailToSave, customerPhone,
                    arrivalTime, deposit, orderItems, BookingStatus.CONFIRMED
            );
            store.getReservations().save(bookingId, res);
            store.persist();
            store.logActivity("Booking #" + bookingId + " confirmed for " + customerName + " at " + arrivalTime);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("bookingId", Integer.valueOf(bookingId));
            resp.put("totalAmount", Double.valueOf(roundedTotal));
            resp.put("depositPaid", Double.valueOf(deposit));
            resp.put("message", "Reservation confirmed successfully.");
            return resp;
        }
    }

    public List<Map<String, Object>> getCustomerReservations(TokenClaims claims) {
        List<Map<String, Object>> list = new ArrayList<>();
        Iterator<Reservation> it = store.getReservations().findAllDescending().iterator();
        while (it.hasNext()) {
            Reservation r = it.next();
            boolean matchId = r.getUserId() != null && r.getUserId().intValue() == claims.getId();
            boolean matchEmail = r.getCustomerEmail() != null && r.getCustomerEmail().equalsIgnoreCase(claims.getEmail());
            if (matchId || matchEmail) {
                list.add(toReservationMap(r, store));
            }
        }
        return list;
    }

    public Map<String, Object> cancelCustomerReservation(int bookingId, TokenClaims claims) throws TablemateException {
        synchronized (store) {
            Reservation r = findOwnedBooking(bookingId, claims);
            if (r.getStatus() == BookingStatus.CANCELLED) {
                throw new InvalidInputException("Reservation is already cancelled.");
            }
            r.setStatus(BookingStatus.CANCELLED);
            store.persist();
            store.logActivity("Customer cancelled booking #" + bookingId);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("message", "Reservation cancelled successfully.");
            return resp;
        }
    }

    public Map<String, Object> updateCustomerReservation(int bookingId, Map<String, Object> body, TokenClaims claims)
            throws TablemateException {
        synchronized (store) {
            Reservation r = findOwnedBooking(bookingId, claims);
            if (r.getStatus() == BookingStatus.CANCELLED) {
                throw new InvalidInputException("Cannot edit a cancelled reservation.");
            }

            String name = AuthService.str(body.get("customer_name"));
            String phone = body.containsKey("customer_phone") ? AuthService.str(body.get("customer_phone")) : null;
            String arrival = AuthService.str(body.get("arrival_time"));

            if (!arrival.isEmpty() && !arrival.equals(r.getArrivalTime())) {
                if (store.hasConfirmedBookingConflict(r.getTableId(), arrival, Integer.valueOf(bookingId))) {
                    throw new DuplicateBookingException("This table is already booked for the selected arrival time.");
                }
            }

            r.updateDetails(name, phone, arrival);
            store.persist();
            store.logActivity("Customer updated booking #" + bookingId);

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("message", "Reservation updated successfully.");
            return resp;
        }
    }

    private Reservation findOwnedBooking(int bookingId, TokenClaims claims) throws ResourceNotFoundException {
        Reservation r = store.getReservations().findById(Integer.valueOf(bookingId));
        if (r == null) {
            throw new ResourceNotFoundException("Reservation not found or unauthorized.");
        }
        boolean matchId = r.getUserId() != null && r.getUserId().intValue() == claims.getId();
        boolean matchEmail = r.getCustomerEmail() != null && r.getCustomerEmail().equalsIgnoreCase(claims.getEmail());
        if (!matchId && !matchEmail) {
            throw new ResourceNotFoundException("Reservation not found or unauthorized.");
        }
        return r;
    }

    public static Map<String, Object> toReservationMap(Reservation r, DataStore store) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", Integer.valueOf(r.getId()));
        m.put("restaurant_id", Integer.valueOf(r.getRestaurantId()));
        m.put("table_id", Integer.valueOf(r.getTableId()));
        m.put("user_id", r.getUserId());
        m.put("customer_name", r.getCustomerName());
        m.put("customer_email", r.getCustomerEmail());
        m.put("customer_phone", r.getCustomerPhone());
        m.put("arrival_time", r.getArrivalTime());
        m.put("deposit_paid", Double.valueOf(r.getDepositPaid()));
        m.put("status", r.getStatus().getLabel());
        m.put("created_at", r.getCreatedAt());

        Restaurant rest = store.getRestaurants().findById(Integer.valueOf(r.getRestaurantId()));
        m.put("restaurant_name", rest != null ? rest.getName() : "");
        m.put("restaurant_address", rest != null ? rest.getAddress() : "");
        m.put("restaurant_image", rest != null ? rest.getImageUrl() : "");

        DiningTable tbl = store.getTables().findById(Integer.valueOf(r.getTableId()));
        m.put("table_number", tbl != null ? tbl.getTableNumber() : "T?");
        m.put("table_capacity", tbl != null ? Integer.valueOf(tbl.getCapacity()) : Integer.valueOf(4));

        List<Map<String, Object>> items = new ArrayList<>();
        for (OrderItem oi : r.getOrderItems()) {
            Map<String, Object> im = new LinkedHashMap<>();
            im.put("id", Integer.valueOf(oi.getId()));
            im.put("name", oi.getName());
            im.put("price", Double.valueOf(oi.getPrice()));
            im.put("quantity", Integer.valueOf(oi.getQuantity()));
            items.add(im);
        }
        m.put("order_items", items);
        return m;
    }

    static int toInt(Object o, int fallback) {
        if (o instanceof Number) return ((Number) o).intValue();
        try {
            return o == null ? fallback : Integer.parseInt(String.valueOf(o).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
