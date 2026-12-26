package com.tablemate.service;

import com.tablemate.enums.TableStatus;
import com.tablemate.enums.UserRole;
import com.tablemate.exception.DuplicateBookingException;
import com.tablemate.exception.InvalidInputException;
import com.tablemate.exception.ResourceNotFoundException;
import com.tablemate.exception.TablemateException;
import com.tablemate.model.AdminUser;
import com.tablemate.model.Customer;
import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
import com.tablemate.model.PartnerOwner;
import com.tablemate.model.Person;
import com.tablemate.model.Reservation;
import com.tablemate.model.Restaurant;
import com.tablemate.storage.DataStore;
import com.tablemate.util.SecurityUtil;
import com.tablemate.util.SecurityUtil.TokenClaims;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Handles Admin Portal analytics, restaurant CRUD, user CRUD, and reservation monitoring.
 * Demonstrates Type Wrappers & Autoboxing (Integer, Double) and Collections (TreeMap, Iterator).
 */
public class AdminService {
    private final DataStore store;

    public AdminService(DataStore store) {
        this.store = store;
    }

    public Map<String, Object> getOverview() {
        Map<String, Integer> countsByRole = new TreeMap<>();
        for (Person u : store.getUsers().findAllSorted()) {
            String key = u.getRole().getValue();
            // Autoboxing/Unboxing in arithmetic expression (Unit 4)
            Integer current = countsByRole.getOrDefault(key, Integer.valueOf(0));
            countsByRole.put(key, current + 1);
        }

        List<Map<String, Object>> breakdown = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : countsByRole.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("role", entry.getKey());
            row.put("count", entry.getValue());
            breakdown.add(row);
        }

        Double depositsTotal = Double.valueOf(0.0);
        for (Reservation r : store.getReservations().findAllSorted()) {
            depositsTotal = depositsTotal + r.getDepositPaid();
        }
        double roundedDeposits = ((int) Math.round(depositsTotal * 100.0)) / 100.0;

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("restaurantsCount", Integer.valueOf(store.getRestaurants().count()));
        resp.put("usersCount", Integer.valueOf(store.getUsers().count()));
        resp.put("roleBreakdown", breakdown);
        resp.put("bookingsCount", Integer.valueOf(store.getReservations().count()));
        resp.put("depositsTotal", Double.valueOf(roundedDeposits));
        return resp;
    }

    public List<Map<String, Object>> getRestaurants() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Restaurant r : store.getRestaurants().findAllDescending()) {
            Map<String, Object> row = RestaurantService.toRestaurantMap(r);
            Person owner = r.getOwnerId() != null ? store.getUsers().findById(r.getOwnerId()) : null;
            row.put("owner_user_id", owner != null ? Integer.valueOf(owner.getId()) : null);
            row.put("owner_name", owner != null ? owner.getName() : null);
            row.put("owner_email", owner != null ? owner.getEmail() : null);

            int tCount = 0, mCount = 0, bCount = 0;
            for (DiningTable t : store.getTables().findAllSorted()) if (t.getRestaurantId() == r.getId()) tCount++;
            for (MenuItem m : store.getMenuItems().findAllSorted()) if (m.getRestaurantId() == r.getId()) mCount++;
            for (Reservation res : store.getReservations().findAllSorted()) if (res.getRestaurantId() == r.getId()) bCount++;

            row.put("tables_count", Integer.valueOf(tCount));
            row.put("menu_count", Integer.valueOf(mCount));
            row.put("bookings_count", Integer.valueOf(bCount));
            list.add(row);
        }
        return list;
    }

    public Map<String, Object> createRestaurant(Map<String, Object> body) throws TablemateException {
        String name = AuthService.str(body.get("name"));
        String address = AuthService.str(body.get("address"));
        if (name.isEmpty() || address.isEmpty()) {
            throw new InvalidInputException("Restaurant name and address are required.");
        }
        double lat = AuthService.dbl(body.get("lat"), 12.9427);
        double lng = AuthService.dbl(body.get("lng"), 77.5714);
        String img = AuthService.str(body.get("image_url"), "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500");
        String open = AuthService.str(body.get("opening_time"), "07:00");
        String close = AuthService.str(body.get("closing_time"), "22:00");
        int ownerRaw = BookingService.toInt(body.get("owner_id"), 0);
        Integer ownerId = ownerRaw > 0 ? Integer.valueOf(ownerRaw) : null;

        synchronized (store) {
            int rId = store.allocateRestaurantId();
            Restaurant r = new Restaurant(rId, ownerId, name, address, lat, lng, img, open, close);
            store.getRestaurants().save(rId, r);

            String[] labels = {"T1", "T2", "T3", "T4"};
            int[] caps = {2, 4, 4, 6};
            double[] xs = {25, 75, 25, 75};
            double[] ys = {30, 30, 70, 70};
            for (int i = 0; i < labels.length; i++) {
                int tId = store.allocateTableId();
                store.getTables().save(tId, new DiningTable(tId, rId, labels[i], caps[i], xs[i], ys[i], TableStatus.AVAILABLE));
            }

            if (ownerId != null) {
                Person owner = store.getUsers().findById(ownerId);
                if (owner != null) {
                    owner.setRestaurantId(Integer.valueOf(rId));
                    owner.setRole(UserRole.RESTAURANT);
                }
            }
            store.persist();
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("restaurantId", Integer.valueOf(rId));
            resp.put("message", "Restaurant '" + name + "' created successfully.");
            return resp;
        }
    }

    public Map<String, Object> updateRestaurant(int restId, Map<String, Object> body) throws ResourceNotFoundException {
        synchronized (store) {
            Restaurant r = store.getRestaurants().findById(Integer.valueOf(restId));
            if (r == null) throw new ResourceNotFoundException("Restaurant not found.");

            String name = AuthService.str(body.get("name"));
            if (!name.isEmpty()) r.setName(name);
            String address = AuthService.str(body.get("address"));
            if (!address.isEmpty()) r.setAddress(address);
            if (body.containsKey("lat")) r.setLat(AuthService.dbl(body.get("lat"), r.getLat()));
            if (body.containsKey("lng")) r.setLng(AuthService.dbl(body.get("lng"), r.getLng()));
            if (body.containsKey("image_url")) r.setImageUrl(AuthService.str(body.get("image_url")));
            String open = AuthService.str(body.get("opening_time"));
            if (!open.isEmpty()) r.setOpeningTime(open);
            String close = AuthService.str(body.get("closing_time"));
            if (!close.isEmpty()) r.setClosingTime(close);

            if (body.containsKey("owner_id")) {
                int ownerRaw = BookingService.toInt(body.get("owner_id"), 0);
                Integer ownerId = ownerRaw > 0 ? Integer.valueOf(ownerRaw) : null;
                r.setOwnerId(ownerId);
                if (ownerId != null) {
                    Person owner = store.getUsers().findById(ownerId);
                    if (owner != null) {
                        owner.setRestaurantId(Integer.valueOf(restId));
                        owner.setRole(UserRole.RESTAURANT);
                    }
                }
            }
            store.persist();
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("message", "Restaurant details updated.");
            return resp;
        }
    }

    public Map<String, Object> deleteRestaurant(int restId) {
        synchronized (store) {
            store.getRestaurants().delete(Integer.valueOf(restId));

            // Cascade remove tables, menu items, and reservations using Iterator (Unit 5)
            Iterator<DiningTable> tit = store.getTables().findAllSorted().iterator();
            while (tit.hasNext()) {
                DiningTable t = tit.next();
                if (t.getRestaurantId() == restId) store.getTables().delete(Integer.valueOf(t.getId()));
            }
            Iterator<MenuItem> mit = store.getMenuItems().findAllSorted().iterator();
            while (mit.hasNext()) {
                MenuItem m = mit.next();
                if (m.getRestaurantId() == restId) store.getMenuItems().delete(Integer.valueOf(m.getId()));
            }
            Iterator<Reservation> rit = store.getReservations().findAllSorted().iterator();
            while (rit.hasNext()) {
                Reservation res = rit.next();
                if (res.getRestaurantId() == restId) store.getReservations().delete(Integer.valueOf(res.getId()));
            }
            store.persist();

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("message", "Restaurant deleted successfully.");
            return resp;
        }
    }

    public List<Map<String, Object>> getUsers() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Person u : store.getUsers().findAllDescending()) {
            list.add(AuthService.toUserMap(u, store));
        }
        return list;
    }

    public Map<String, Object> createUser(Map<String, Object> body) throws TablemateException {
        String name = AuthService.str(body.get("name"));
        String email = AuthService.str(body.get("email"));
        String password = AuthService.str(body.get("password"));
        UserRole role = UserRole.fromString(AuthService.str(body.get("role"), "customer"));
        String phone = AuthService.str(body.get("phone"));
        int restRaw = BookingService.toInt(body.get("restaurant_id"), 0);
        Integer restId = restRaw > 0 ? Integer.valueOf(restRaw) : null;

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            throw new InvalidInputException("Name, email and password are required.");
        }
        String cleanEmail = email.trim().toLowerCase();
        synchronized (store) {
            if (store.findUserByEmail(cleanEmail) != null) {
                throw new DuplicateBookingException("Email already registered.");
            }
            int userId = store.allocateUserId();
            String hash = SecurityUtil.hashPassword(password);
            Person user;
            if (role == UserRole.ADMIN) {
                user = new AdminUser(userId, name, cleanEmail, hash, phone);
            } else if (role == UserRole.RESTAURANT) {
                user = new PartnerOwner(userId, name, cleanEmail, hash, restId, phone);
            } else {
                user = new Customer(userId, name, cleanEmail, hash, phone);
            }
            store.getUsers().save(userId, user);
            store.getRegisteredEmails().add(cleanEmail);
            store.persist();

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("userId", Integer.valueOf(userId));
            resp.put("message", "User " + name + " created successfully.");
            return resp;
        }
    }

    public Map<String, Object> updateUser(int userId, Map<String, Object> body) throws TablemateException {
        synchronized (store) {
            Person user = store.getUsers().findById(Integer.valueOf(userId));
            if (user == null) throw new ResourceNotFoundException("User not found.");

            boolean changed = false;
            String name = AuthService.str(body.get("name"));
            if (!name.isEmpty()) { user.setName(name); changed = true; }
            String email = AuthService.str(body.get("email"));
            if (!email.isEmpty()) {
                store.getRegisteredEmails().remove(user.getEmail());
                user.setEmail(email.trim().toLowerCase());
                store.getRegisteredEmails().add(user.getEmail());
                changed = true;
            }
            String roleStr = AuthService.str(body.get("role"));
            if (!roleStr.isEmpty()) { user.setRole(UserRole.fromString(roleStr)); changed = true; }
            if (body.containsKey("phone")) { user.setPhone(AuthService.str(body.get("phone"))); changed = true; }
            if (body.containsKey("restaurant_id")) {
                int rRaw = BookingService.toInt(body.get("restaurant_id"), 0);
                user.setRestaurantId(rRaw > 0 ? Integer.valueOf(rRaw) : null);
                changed = true;
            }
            String password = AuthService.str(body.get("password"));
            if (!password.isEmpty() && password.length() >= 6) {
                user.setPasswordHash(SecurityUtil.hashPassword(password));
                changed = true;
            }
            if (!changed) throw new InvalidInputException("No fields to update.");
            store.persist();

            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("message", "User updated successfully.");
            return resp;
        }
    }

    public Map<String, Object> deleteUser(int targetUserId, TokenClaims actingAdmin) throws TablemateException {
        if (targetUserId == actingAdmin.getId()) {
            throw new InvalidInputException("You cannot delete your own admin account.");
        }
        synchronized (store) {
            Person removed = store.getUsers().delete(Integer.valueOf(targetUserId));
            if (removed != null) {
                store.getRegisteredEmails().remove(removed.getEmail());
                store.persist();
            }
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("success", Boolean.TRUE);
            resp.put("message", "User deleted successfully.");
            return resp;
        }
    }

    public List<Map<String, Object>> getAllReservations() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Reservation res : store.getReservations().findAllDescending()) {
            Map<String, Object> m = BookingService.toReservationMap(res, store);
            Person u = res.getUserId() != null ? store.getUsers().findById(res.getUserId()) : null;
            m.put("user_account_name", u != null ? u.getName() : null);
            list.add(m);
        }
        return list;
    }
}
