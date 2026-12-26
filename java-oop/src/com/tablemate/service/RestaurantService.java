package com.tablemate.service;

import com.tablemate.enums.TableStatus;
import com.tablemate.exception.ResourceNotFoundException;
import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
import com.tablemate.model.Restaurant;
import com.tablemate.storage.DataStore;
import com.tablemate.util.DistanceCalculator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides public restaurant discovery, menus, and slot-aware table availability.
 */
public class RestaurantService {
    private final DataStore store;

    public RestaurantService(DataStore store) {
        this.store = store;
    }

    public List<Map<String, Object>> getNearby(double userLat, double userLng) {
        List<Restaurant> all = store.getRestaurants().findAllSorted();
        List<Map<String, Object>> results = new ArrayList<>();
        for (Restaurant r : all) {
            Map<String, Object> row = toRestaurantMap(r);
            double dist = DistanceCalculator.haversineKm(userLat, userLng, r.getLat(), r.getLng());
            row.put("distanceKm", Double.valueOf(dist));
            results.add(row);
        }
        results.sort(Comparator.comparingDouble(m -> ((Number) m.get("distanceKm")).doubleValue()));
        return results;
    }

    public Map<String, Object> getById(int restaurantId) throws ResourceNotFoundException {
        Restaurant r = store.getRestaurants().findById(Integer.valueOf(restaurantId));
        if (r == null) {
            throw new ResourceNotFoundException("Restaurant not found");
        }
        return toRestaurantMap(r);
    }

    public List<Map<String, Object>> getMenu(int restaurantId) {
        List<Map<String, Object>> list = new ArrayList<>();
        Iterator<MenuItem> it = store.getMenuItems().findAllSorted().iterator();
        while (it.hasNext()) {
            MenuItem item = it.next();
            if (item.getRestaurantId() == restaurantId) {
                list.add(toMenuMap(item));
            }
        }
        return list;
    }

    public List<Map<String, Object>> getTablesWithAvailability(int restaurantId, String timeSlot) {
        List<Map<String, Object>> result = new ArrayList<>();
        Iterator<DiningTable> it = store.getTables().findAllSorted().iterator();
        while (it.hasNext()) {
            DiningTable t = it.next();
            if (t.getRestaurantId() == restaurantId) {
                TableStatus status = TableStatus.AVAILABLE;
                if (timeSlot != null && !timeSlot.trim().isEmpty()) {
                    if (store.hasConfirmedBookingConflict(t.getId(), timeSlot.trim(), null)) {
                        status = TableStatus.BOOKED;
                    }
                }
                result.add(toTableMap(t, status));
            }
        }
        return result;
    }

    public static Map<String, Object> toRestaurantMap(Restaurant r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", Integer.valueOf(r.getId()));
        m.put("owner_id", r.getOwnerId());
        m.put("name", r.getName());
        m.put("address", r.getAddress());
        m.put("lat", Double.valueOf(r.getLat()));
        m.put("lng", Double.valueOf(r.getLng()));
        m.put("image_url", r.getImageUrl());
        m.put("opening_time", r.getOpeningTime());
        m.put("closing_time", r.getClosingTime());
        m.put("created_at", r.getCreatedAt());
        return m;
    }

    public static Map<String, Object> toTableMap(DiningTable t, TableStatus overrideStatus) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", Integer.valueOf(t.getId()));
        m.put("restaurant_id", Integer.valueOf(t.getRestaurantId()));
        m.put("table_number", t.getTableNumber());
        m.put("capacity", Integer.valueOf(t.getCapacity()));
        m.put("pos_x", Double.valueOf(t.getPosX()));
        m.put("pos_y", Double.valueOf(t.getPosY()));
        m.put("status", (overrideStatus != null ? overrideStatus : t.getStatus()).getLabel());
        return m;
    }

    public static Map<String, Object> toMenuMap(MenuItem item) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", Integer.valueOf(item.getId()));
        m.put("restaurant_id", Integer.valueOf(item.getRestaurantId()));
        m.put("name", item.getName());
        m.put("price", Double.valueOf(item.getPrice()));
        m.put("category", item.getCategory());
        m.put("description", item.getDescription());
        m.put("image_url", item.getImageUrl());
        return m;
    }
}
