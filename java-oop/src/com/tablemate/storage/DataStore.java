package com.tablemate.storage;

import com.tablemate.enums.BookingStatus;
import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
import com.tablemate.model.Person;
import com.tablemate.model.Reservation;
import com.tablemate.model.Restaurant;
import com.tablemate.util.ActionHistoryStack;
import com.tablemate.util.Repository;
import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;
import java.util.TreeSet;

/**
 * Thread-safe centralized in-memory + file-backed data store.
 * Uses Generics (Repository<K, V>) and Collections (HashSet, TreeSet, LinkedList/Queue, Stack).
 */
public class DataStore {
    private static DataStore instance;

    private final Repository<Integer, Person> users = new Repository<>();
    private final Repository<Integer, Restaurant> restaurants = new Repository<>();
    private final Repository<Integer, DiningTable> tables = new Repository<>();
    private final Repository<Integer, MenuItem> menuItems = new Repository<>();
    private final Repository<Integer, Reservation> reservations = new Repository<>();

    private final Set<String> registeredEmails = new HashSet<>();
    private final Set<String> menuCategories = new TreeSet<>();
    private final Queue<String> activityQueue = new LinkedList<>();
    private final ActionHistoryStack<String> actionStack = new ActionHistoryStack<>(100);

    private int nextUserId = 1;
    private int nextRestaurantId = 1;
    private int nextTableId = 1;
    private int nextMenuId = 1;
    private int nextReservationId = 1;

    private final FilePersistenceManager persistence;
    private final JdbcDatabaseManager jdbc;

    private DataStore(String dataDir) {
        this.persistence = new FilePersistenceManager(dataDir);
        this.jdbc = new JdbcDatabaseManager();
    }

    public static synchronized DataStore getInstance(String dataDir) {
        if (instance == null) {
            instance = new DataStore(dataDir);
        }
        return instance;
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore("data");
        }
        return instance;
    }

    public synchronized void initialize(boolean forceReseed) {
        if (!forceReseed) {
            clearAll();
            if (jdbc.loadIntoDataStore(this) && restaurants.count() > 0) {
                saveFileSnapshotOnly();
                logActivity("Loaded data via MySQL JDBC (" + restaurants.count() + " restaurants, "
                        + reservations.count() + " bookings).");
                return;
            }
            FilePersistenceManager.Snapshot snap = persistence.loadSnapshot();
            if (snap != null && snap.restaurants != null && !snap.restaurants.isEmpty()) {
                loadFromSnapshot(snap);
                if (jdbc.isConnected()) {
                    jdbc.syncDataStoreToMySql(this);
                }
                logActivity("Loaded persisted File I/O store (" + restaurants.count() + " restaurants, "
                        + reservations.count() + " bookings).");
                return;
            }
        }
        clearAll();
        SeedDataLoader.seed(this);
        jdbc.testConnectionAndEnsureSchema();
        persist();
        logActivity("Seeded 11 South Indian restaurants (Basavanagudi & Bengaluru) and 5 accounts.");
    }

    public synchronized void syncIdCounters(int userId, int restId, int tableId, int menuId, int resId) {
        this.nextUserId = Math.max(this.nextUserId, userId);
        this.nextRestaurantId = Math.max(this.nextRestaurantId, restId);
        this.nextTableId = Math.max(this.nextTableId, tableId);
        this.nextMenuId = Math.max(this.nextMenuId, menuId);
        this.nextReservationId = Math.max(this.nextReservationId, resId);
    }

    public JdbcDatabaseManager getJdbc() {
        return jdbc;
    }

    private void clearAll() {
        users.clear();
        restaurants.clear();
        tables.clear();
        menuItems.clear();
        reservations.clear();
        registeredEmails.clear();
        menuCategories.clear();
        nextUserId = 1;
        nextRestaurantId = 1;
        nextTableId = 1;
        nextMenuId = 1;
        nextReservationId = 1;
    }

    private void loadFromSnapshot(FilePersistenceManager.Snapshot snap) {
        clearAll();
        if (snap.users != null) {
            for (Person u : snap.users) {
                users.save(Integer.valueOf(u.getId()), u);
                registeredEmails.add(u.getEmail());
            }
        }
        if (snap.restaurants != null) {
            for (Restaurant r : snap.restaurants) {
                restaurants.save(Integer.valueOf(r.getId()), r);
            }
        }
        if (snap.tables != null) {
            for (DiningTable t : snap.tables) {
                tables.save(Integer.valueOf(t.getId()), t);
            }
        }
        if (snap.menuItems != null) {
            for (MenuItem m : snap.menuItems) {
                menuItems.save(Integer.valueOf(m.getId()), m);
                menuCategories.add(m.getCategory());
            }
        }
        if (snap.reservations != null) {
            for (Reservation res : snap.reservations) {
                reservations.save(Integer.valueOf(res.getId()), res);
            }
        }
        this.nextUserId = Math.max(1, snap.nextUserId);
        this.nextRestaurantId = Math.max(1, snap.nextRestaurantId);
        this.nextTableId = Math.max(1, snap.nextTableId);
        this.nextMenuId = Math.max(1, snap.nextMenuId);
        this.nextReservationId = Math.max(1, snap.nextReservationId);
    }

    private void saveFileSnapshotOnly() {
        FilePersistenceManager.Snapshot snap = new FilePersistenceManager.Snapshot();
        snap.users = users.findAllSorted();
        snap.restaurants = restaurants.findAllSorted();
        snap.tables = tables.findAllSorted();
        snap.menuItems = menuItems.findAllSorted();
        snap.reservations = reservations.findAllSorted();
        snap.nextUserId = nextUserId;
        snap.nextRestaurantId = nextRestaurantId;
        snap.nextTableId = nextTableId;
        snap.nextMenuId = nextMenuId;
        snap.nextReservationId = nextReservationId;
        try {
            persistence.saveSnapshot(snap);
        } catch (IOException ex) {
            System.err.println("Warning: could not persist snapshot: " + ex.getMessage());
        }
    }

    public synchronized void persist() {
        saveFileSnapshotOnly();
        if (jdbc.isConnected()) {
            jdbc.syncDataStoreToMySql(this);
        }
    }

    public synchronized void logActivity(String entry) {
        actionStack.push(entry);
        activityQueue.offer(entry);
    }

    public synchronized String pollActivity() {
        return activityQueue.poll();
    }

    public FilePersistenceManager getPersistence() {
        return persistence;
    }

    public synchronized int allocateUserId() { return nextUserId++; }
    public synchronized int allocateRestaurantId() { return nextRestaurantId++; }
    public synchronized int allocateTableId() { return nextTableId++; }
    public synchronized int allocateMenuId() { return nextMenuId++; }
    public synchronized int allocateReservationId() { return nextReservationId++; }

    public Repository<Integer, Person> getUsers() { return users; }
    public Repository<Integer, Restaurant> getRestaurants() { return restaurants; }
    public Repository<Integer, DiningTable> getTables() { return tables; }
    public Repository<Integer, MenuItem> getMenuItems() { return menuItems; }
    public Repository<Integer, Reservation> getReservations() { return reservations; }
    public Set<String> getRegisteredEmails() { return registeredEmails; }
    public Set<String> getMenuCategories() { return menuCategories; }
    public ActionHistoryStack<String> getActionStack() { return actionStack; }

    public synchronized Person findUserByEmail(String email) {
        if (email == null) return null;
        String clean = email.trim().toLowerCase();
        Iterator<Person> it = users.findAllSorted().iterator();
        while (it.hasNext()) {
            Person p = it.next();
            if (p.getEmail().equalsIgnoreCase(clean)) {
                return p;
            }
        }
        return null;
    }

    public synchronized boolean hasConfirmedBookingConflict(int tableId, String arrivalTime, Integer excludeBookingId) {
        Iterator<Reservation> it = reservations.findAllSorted().iterator();
        while (it.hasNext()) {
            Reservation r = it.next();
            if (excludeBookingId != null && r.getId() == excludeBookingId.intValue()) {
                continue;
            }
            if (r.getTableId() == tableId
                    && r.getStatus() == BookingStatus.CONFIRMED
                    && r.getArrivalTime().equals(arrivalTime)) {
                return true;
            }
        }
        return false;
    }
}
