package com.tablemate.service;

import com.tablemate.enums.BookingStatus;
import com.tablemate.enums.TableStatus;
import com.tablemate.enums.UserRole;
import com.tablemate.exception.InvalidInputException;
import com.tablemate.exception.ResourceNotFoundException;
import com.tablemate.exception.TablemateException;
import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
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
 * Handles Restaurant Partner portal operations (profile, floorplan tables, menu, bookings).
 */
public class PartnerService {
    private final DataStore store;

    public PartnerService(DataStore store) {
        this.store = store;
    }

    public int resolvePartnerRestaurantId(TokenClaims claims, Integer queryRestId) throws ResourceNotFoundException {
        if (claims.getRole() == UserRole.ADMIN && queryRestId != null) {
            return queryRestId.intValue();
        }
        if (claims.getRestaurantId() != null) {
            return claims.getRestaurantId().intValue();
        }
        for (Restaurant r : store.getRestaurants().findAllSorted()) {
            if (r.getOwnerId() != null && r.getOwnerId().intValue() == claims.getId()) {
                return r.getId();
            }
        }
        throw new ResourceNotFoundException("No restaurant associated with your account yet.");
    }

    public Map<String, Object> getDashboard(TokenClaims claims, Integer queryRestId) throws ResourceNotFoundException {
        int restId = resolvePartnerRestaurantId(claims, queryRestId);
        Restaurant r = store.getRestaurants().findById(Integer.valueOf(restId));
        if (r == null) throw new ResourceNotFoundException("Restaurant not found.");

        List<Map<String, Object>> tableList = new ArrayList<>();
        for (DiningTable t : store.getTables().findAllSorted()) {
            if (t.getRestaurantId() == restId) {
                tableList.add(RestaurantService.toTableMap(t, null));
            }
        }

        List<Map<String, Object>> menuList = new ArrayList<>();
        for (MenuItem mi : store.getMenuItems().findAllSorted()) {
            if (mi.getRestaurantId() == restId) {
                menuList.add(RestaurantService.toMenuMap(mi));
            }
        }

        List<Map<String, Object>> bookingList = new ArrayList<>();
        for (Reservation res : store.getReservations().findAllDescending()) {
            if (res.getRestaurantId() == restId) {
                bookingList.add(BookingService.toReservationMap(res, store));
            }
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("restaurant", RestaurantService.toRestaurantMap(r));
        resp.put("tables", tableList);
        resp.put("menuItems", menuList);
        resp.put("reservations", bookingList);
        return resp;
    }

    public Map<String, Object> updateDetails(TokenClaims claims, Integer queryRestId, Map<String, Object> body)
            throws ResourceNotFoundException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            Restaurant r = store.getRestaurants().findById(Integer.valueOf(restId));
            if (r == null) throw new ResourceNotFoundException("Restaurant not found.");

            String name = AuthService.str(body.get("name"));
            if (!name.isEmpty()) r.setName(name);
            String address = AuthService.str(body.get("address"));
            if (!address.isEmpty()) r.setAddress(address);
            if (body.containsKey("lat")) r.setLat(AuthService.dbl(body.get("lat"), r.getLat()));
            if (body.containsKey("lng")) r.setLng(AuthService.dbl(body.get("lng"), r.getLng()));
            String open = AuthService.str(body.get("opening_time"));
            if (!open.isEmpty()) r.setOpeningTime(open);
            String close = AuthService.str(body.get("closing_time"));
            if (!close.isEmpty()) r.setClosingTime(close);
            if (body.containsKey("image_url")) r.setImageUrl(AuthService.str(body.get("image_url")));

            store.persist();
            return ok("Restaurant profile updated successfully.");
        }
    }

    public Map<String, Object> addTable(TokenClaims claims, Integer queryRestId, Map<String, Object> body)
            throws TablemateException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            String num = AuthService.str(body.get("table_number"));
            if (num.isEmpty()) throw new InvalidInputException("Table number is required.");
            int cap = BookingService.toInt(body.get("capacity"), 4);
            double x = AuthService.dbl(body.get("pos_x"), 50.0);
            double y = AuthService.dbl(body.get("pos_y"), 50.0);

            int tId = store.allocateTableId();
            store.getTables().save(tId, new DiningTable(tId, restId, num, cap, x, y, TableStatus.AVAILABLE));
            store.persist();
            Map<String, Object> resp = ok("Table " + num + " added.");
            resp.put("id", Integer.valueOf(tId));
            return resp;
        }
    }

    public Map<String, Object> updateTable(TokenClaims claims, Integer queryRestId, int tableId, Map<String, Object> body)
            throws ResourceNotFoundException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            DiningTable t = store.getTables().findById(Integer.valueOf(tableId));
            if (t == null || t.getRestaurantId() != restId) {
                throw new ResourceNotFoundException("Table not found.");
            }
            String num = AuthService.str(body.get("table_number"));
            if (!num.isEmpty()) t.setTableNumber(num);
            if (body.containsKey("capacity")) t.setCapacity(BookingService.toInt(body.get("capacity"), t.getCapacity()));
            if (body.containsKey("pos_x")) t.setPosX(AuthService.dbl(body.get("pos_x"), t.getPosX()));
            if (body.containsKey("pos_y")) t.setPosY(AuthService.dbl(body.get("pos_y"), t.getPosY()));
            store.persist();
            return ok("Table updated.");
        }
    }

    public Map<String, Object> deleteTable(TokenClaims claims, Integer queryRestId, int tableId)
            throws ResourceNotFoundException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            DiningTable t = store.getTables().findById(Integer.valueOf(tableId));
            if (t != null && t.getRestaurantId() == restId) {
                store.getTables().delete(Integer.valueOf(tableId));
                store.persist();
            }
            return ok("Table deleted.");
        }
    }

    public Map<String, Object> addMenuItem(TokenClaims claims, Integer queryRestId, Map<String, Object> body)
            throws TablemateException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            String name = AuthService.str(body.get("name"));
            if (name.isEmpty() || !body.containsKey("price")) {
                throw new InvalidInputException("Dish name and price are required.");
            }
            double price = AuthService.dbl(body.get("price"), 0.0);
            String cat = AuthService.str(body.get("category"), "Main Course");
            String desc = AuthService.str(body.get("description"));
            String img = AuthService.str(body.get("image_url"));

            int mId = store.allocateMenuId();
            MenuItem mi = new MenuItem(mId, restId, name, price, cat, desc, img);
            store.getMenuItems().save(mId, mi);
            store.getMenuCategories().add(mi.getCategory());
            store.persist();
            Map<String, Object> resp = ok("Dish '" + name + "' added to menu.");
            resp.put("id", Integer.valueOf(mId));
            return resp;
        }
    }

    public Map<String, Object> updateMenuItem(TokenClaims claims, Integer queryRestId, int itemId, Map<String, Object> body)
            throws ResourceNotFoundException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            MenuItem mi = store.getMenuItems().findById(Integer.valueOf(itemId));
            if (mi == null || mi.getRestaurantId() != restId) {
                throw new ResourceNotFoundException("Menu item not found.");
            }
            String name = AuthService.str(body.get("name"));
            if (!name.isEmpty()) mi.setName(name);
            if (body.containsKey("price")) mi.setPrice(AuthService.dbl(body.get("price"), mi.getPrice()));
            String cat = AuthService.str(body.get("category"));
            if (!cat.isEmpty()) {
                mi.setCategory(cat);
                store.getMenuCategories().add(mi.getCategory());
            }
            if (body.containsKey("description")) mi.setDescription(AuthService.str(body.get("description")));
            if (body.containsKey("image_url")) mi.setImageUrl(AuthService.str(body.get("image_url")));
            store.persist();
            return ok("Menu item updated.");
        }
    }

    public Map<String, Object> deleteMenuItem(TokenClaims claims, Integer queryRestId, int itemId)
            throws ResourceNotFoundException {
        synchronized (store) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            MenuItem mi = store.getMenuItems().findById(Integer.valueOf(itemId));
            if (mi != null && mi.getRestaurantId() == restId) {
                store.getMenuItems().delete(Integer.valueOf(itemId));
                store.persist();
            }
            return ok("Menu item deleted.");
        }
    }

    public Map<String, Object> updateReservationStatus(TokenClaims claims, Integer queryRestId, int resId, Map<String, Object> body)
            throws TablemateException {
        synchronized (store) {
            BookingStatus status = BookingStatus.fromStringStrict(AuthService.str(body.get("status")));
            Reservation r = findAuthorizedReservation(claims, queryRestId, resId);
            r.setStatus(status);
            store.persist();
            return ok("Booking status updated to " + status.getLabel() + ".");
        }
    }

    public Map<String, Object> updateReservation(TokenClaims claims, Integer queryRestId, int resId, Map<String, Object> body)
            throws TablemateException {
        synchronized (store) {
            Reservation r = findAuthorizedReservation(claims, queryRestId, resId);
            String name = AuthService.str(body.get("customer_name"));
            String phone = body.containsKey("customer_phone") ? AuthService.str(body.get("customer_phone")) : null;
            String arrival = AuthService.str(body.get("arrival_time"));
            BookingStatus status = body.containsKey("status") && !AuthService.str(body.get("status")).isEmpty()
                    ? BookingStatus.fromStringStrict(AuthService.str(body.get("status")))
                    : null;
            r.updateDetails(name, phone, arrival, status);
            store.persist();
            return ok("Reservation details updated.");
        }
    }

    public Map<String, Object> deleteReservation(TokenClaims claims, Integer queryRestId, int resId)
            throws ResourceNotFoundException {
        synchronized (store) {
            Reservation r = findAuthorizedReservation(claims, queryRestId, resId);
            store.getReservations().delete(Integer.valueOf(r.getId()));
            store.persist();
            return ok("Reservation removed.");
        }
    }

    private Reservation findAuthorizedReservation(TokenClaims claims, Integer queryRestId, int resId)
            throws ResourceNotFoundException {
        Reservation r = store.getReservations().findById(Integer.valueOf(resId));
        if (r == null) throw new ResourceNotFoundException("Reservation not found.");
        if (claims.getRole() != UserRole.ADMIN) {
            int restId = resolvePartnerRestaurantId(claims, queryRestId);
            if (r.getRestaurantId() != restId) {
                throw new ResourceNotFoundException("Reservation not found for this restaurant.");
            }
        }
        return r;
    }

    private static Map<String, Object> ok(String msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("success", Boolean.TRUE);
        m.put("message", msg);
        return m;
    }
}
