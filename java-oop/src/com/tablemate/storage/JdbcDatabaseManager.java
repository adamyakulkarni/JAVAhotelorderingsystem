package com.tablemate.storage;

import com.tablemate.enums.BookingStatus;
import com.tablemate.enums.TableStatus;
import com.tablemate.enums.UserRole;
import com.tablemate.model.AdminUser;
import com.tablemate.model.Customer;
import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
import com.tablemate.model.OrderItem;
import com.tablemate.model.PartnerOwner;
import com.tablemate.model.Person;
import com.tablemate.model.Reservation;
import com.tablemate.model.Restaurant;
import com.tablemate.util.SimpleJson;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the JDBC connection to MySQL (DriverManager, Connection, PreparedStatement,
 * ResultSet, SQLException). Syncs data between MySQL and DataStore collections, with
 * automatic fallback to FilePersistenceManager if MySQL is unavailable.
 */
public class JdbcDatabaseManager {
    private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";

    private String host = "127.0.0.1";
    private String port = "3306";
    private String database = "tablemate";
    private String username = "root";
    private String password = "";
    private boolean connected = false;

    public JdbcDatabaseManager() {
        loadEnvConfig();
    }

    /**
     * Reads MYSQL_* credentials from .env or ../.env using FileInputStream & BufferedInputStream.
     */
    private void loadEnvConfig() {
        File envFile = new File(".env");
        if (!envFile.exists()) {
            envFile = new File("../.env");
        }
        if (!envFile.exists()) {
            return;
        }
        FileInputStream fis = null;
        BufferedInputStream bis = null;
        try {
            fis = new FileInputStream(envFile);
            bis = new BufferedInputStream(fis);
            String content = new String(bis.readAllBytes(), StandardCharsets.UTF_8);
            String[] lines = content.split("\\r?\\n");
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                int eq = trimmed.indexOf('=');
                if (eq <= 0) continue;
                String key = trimmed.substring(0, eq).trim();
                String val = trimmed.substring(eq + 1).trim();
                if (val.length() >= 2 && ((val.startsWith("\"") && val.endsWith("\""))
                        || (val.startsWith("'") && val.endsWith("'")))) {
                    val = val.substring(1, val.length() - 1);
                }
                if ("MYSQL_HOST".equals(key) && !val.isEmpty()) host = val;
                else if ("MYSQL_PORT".equals(key) && !val.isEmpty()) port = val;
                else if ("MYSQL_DATABASE".equals(key) && !val.isEmpty()) database = val;
                else if ("MYSQL_USER".equals(key) && !val.isEmpty()) username = val;
                else if ("MYSQL_PASSWORD".equals(key)) password = val;
            }
        } catch (IOException ex) {
            System.err.println("Could not read .env for JDBC config: " + ex.getMessage());
        } finally {
            try {
                if (bis != null) bis.close();
                else if (fis != null) fis.close();
            } catch (IOException ignored) {}
        }
    }

    public String getJdbcUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    /**
     * Opens a JDBC Connection to MySQL using Class.forName() and DriverManager.getConnection().
     */
    public Connection getConnection() throws SQLException {
        try {
            Class.forName(MYSQL_DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver not found on classpath.", ex);
        }
        return DriverManager.getConnection(getJdbcUrl(), username, password);
    }

    public boolean isConnected() {
        return connected;
    }

    public boolean testConnectionAndEnsureSchema() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS restaurants ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, owner_id INT NULL, name VARCHAR(255) NOT NULL,"
                + "address TEXT NOT NULL, lat DOUBLE NOT NULL, lng DOUBLE NOT NULL, image_url TEXT,"
                + "opening_time VARCHAR(10) DEFAULT '09:00', closing_time VARCHAR(10) DEFAULT '22:00',"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) NOT NULL, email VARCHAR(255) NOT NULL UNIQUE,"
                + "password_hash VARCHAR(255) NOT NULL, role VARCHAR(50) NOT NULL DEFAULT 'customer',"
                + "restaurant_id INT NULL, phone VARCHAR(50) NULL,"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tables ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, restaurant_id INT NOT NULL, table_number VARCHAR(50) NOT NULL,"
                + "capacity INT NOT NULL DEFAULT 4, pos_x DOUBLE NOT NULL DEFAULT 20, pos_y DOUBLE NOT NULL DEFAULT 20,"
                + "status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE') ENGINE=InnoDB");
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS menu_items ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, restaurant_id INT NOT NULL, name VARCHAR(255) NOT NULL,"
                + "price DOUBLE NOT NULL, category VARCHAR(100) DEFAULT 'Main Course', description TEXT,"
                + "image_url TEXT) ENGINE=InnoDB");
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS reservations ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, restaurant_id INT NOT NULL, table_id INT NOT NULL,"
                + "user_id INT NULL, customer_name VARCHAR(255) NOT NULL, customer_email VARCHAR(255) NULL,"
                + "customer_phone VARCHAR(50) NULL, arrival_time VARCHAR(100) NOT NULL,"
                + "deposit_paid DOUBLE NOT NULL, order_items_json JSON, status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
            connected = true;
            return true;
        } catch (SQLException ex) {
            connected = false;
            System.err.println("JDBC unavailable (" + ex.getMessage() + ") — using File I/O fallback.");
            return false;
        } finally {
            closeQuietly(null, stmt, conn);
        }
    }

    /**
     * Loads all 5 tables from MySQL into DataStore using PreparedStatement and ResultSet.
     */
    public boolean loadIntoDataStore(DataStore store) {
        if (!testConnectionAndEnsureSchema()) {
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();

            // 1. Check restaurant count
            ps = conn.prepareStatement("SELECT COUNT(*) FROM restaurants");
            rs = ps.executeQuery();
            int restCount = rs.next() ? rs.getInt(1) : 0;
            closeQuietly(rs, ps, null);
            if (restCount == 0) {
                return false; // let caller seed first, then syncAllToMySql
            }

            // 2. Load restaurants
            int maxRestId = 0;
            ps = conn.prepareStatement("SELECT id, owner_id, name, address, lat, lng, image_url, opening_time, closing_time, created_at FROM restaurants ORDER BY id ASC");
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int ownerRaw = rs.getInt("owner_id");
                Integer ownerId = rs.wasNull() ? null : Integer.valueOf(ownerRaw);
                Restaurant r = new Restaurant(
                        id, ownerId, rs.getString("name"), rs.getString("address"),
                        rs.getDouble("lat"), rs.getDouble("lng"), rs.getString("image_url"),
                        rs.getString("opening_time"), rs.getString("closing_time"));
                if (rs.getString("created_at") != null) r.setCreatedAt(rs.getString("created_at"));
                store.getRestaurants().save(Integer.valueOf(id), r);
                if (id > maxRestId) maxRestId = id;
            }
            closeQuietly(rs, ps, null);

            // 3. Load users
            int maxUserId = 0;
            ps = conn.prepareStatement("SELECT id, name, email, password_hash, role, restaurant_id, phone, created_at FROM users ORDER BY id ASC");
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int restRaw = rs.getInt("restaurant_id");
                Integer restId = rs.wasNull() ? null : Integer.valueOf(restRaw);
                UserRole role = UserRole.fromString(rs.getString("role"));
                String name = rs.getString("name");
                String email = rs.getString("email");
                String hash = rs.getString("password_hash");
                String phone = rs.getString("phone");
                Person p;
                if (role == UserRole.ADMIN) {
                    p = new AdminUser(id, name, email, hash, phone);
                } else if (role == UserRole.RESTAURANT) {
                    p = new PartnerOwner(id, name, email, hash, restId, phone);
                } else {
                    p = new Customer(id, name, email, hash, phone);
                }
                if (rs.getString("created_at") != null) p.setCreatedAt(rs.getString("created_at"));
                store.getUsers().save(Integer.valueOf(id), p);
                store.getRegisteredEmails().add(p.getEmail());
                if (id > maxUserId) maxUserId = id;
            }
            closeQuietly(rs, ps, null);

            // 4. Load tables
            int maxTableId = 0;
            ps = conn.prepareStatement("SELECT id, restaurant_id, table_number, capacity, pos_x, pos_y, status FROM tables ORDER BY id ASC");
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                TableStatus ts = "BOOKED".equalsIgnoreCase(rs.getString("status"))
                        ? TableStatus.BOOKED : TableStatus.AVAILABLE;
                DiningTable t = new DiningTable(
                        id, rs.getInt("restaurant_id"), rs.getString("table_number"),
                        rs.getInt("capacity"), rs.getDouble("pos_x"), rs.getDouble("pos_y"), ts);
                store.getTables().save(Integer.valueOf(id), t);
                if (id > maxTableId) maxTableId = id;
            }
            closeQuietly(rs, ps, null);

            // 5. Load menu_items
            int maxMenuId = 0;
            ps = conn.prepareStatement("SELECT id, restaurant_id, name, price, category, description, image_url FROM menu_items ORDER BY id ASC");
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                MenuItem mi = new MenuItem(
                        id, rs.getInt("restaurant_id"), rs.getString("name"),
                        rs.getDouble("price"), rs.getString("category"),
                        rs.getString("description"), rs.getString("image_url"));
                store.getMenuItems().save(Integer.valueOf(id), mi);
                store.getMenuCategories().add(mi.getCategory());
                if (id > maxMenuId) maxMenuId = id;
            }
            closeQuietly(rs, ps, null);

            // 6. Load reservations
            int maxResId = 0;
            ps = conn.prepareStatement("SELECT id, restaurant_id, table_id, user_id, customer_name, customer_email, customer_phone, arrival_time, deposit_paid, order_items_json, status, created_at FROM reservations ORDER BY id ASC");
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                int uRaw = rs.getInt("user_id");
                Integer userId = rs.wasNull() ? null : Integer.valueOf(uRaw);
                List<OrderItem> items = parseOrderItemsJson(rs.getString("order_items_json"));
                BookingStatus bs = BookingStatus.CONFIRMED;
                try {
                    bs = BookingStatus.fromStringStrict(rs.getString("status"));
                } catch (Exception ignored) {}
                Reservation res = new Reservation(
                        id, rs.getInt("restaurant_id"), rs.getInt("table_id"), userId,
                        rs.getString("customer_name"), rs.getString("customer_email"),
                        rs.getString("customer_phone"), rs.getString("arrival_time"),
                        rs.getDouble("deposit_paid"), items, bs);
                if (rs.getString("created_at") != null) res.setCreatedAt(rs.getString("created_at"));
                store.getReservations().save(Integer.valueOf(id), res);
                if (id > maxResId) maxResId = id;
            }
            closeQuietly(rs, ps, null);

            store.syncIdCounters(maxUserId + 1, maxRestId + 1, maxTableId + 1, maxMenuId + 1, maxResId + 1);
            connected = true;
            return true;
        } catch (SQLException ex) {
            connected = false;
            System.err.println("JDBC load failed (" + ex.getMessage() + ") — falling back to File I/O.");
            return false;
        } finally {
            closeQuietly(rs, ps, conn);
        }
    }

    /**
     * Synchronizes DataStore snapshot to MySQL using JDBC batch/PreparedStatement transactions.
     */
    public synchronized void syncDataStoreToMySql(DataStore store) {
        if (!connected) {
            return;
        }
        Connection conn = null;
        Statement stmt = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            stmt = conn.createStatement();
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            stmt.executeUpdate("TRUNCATE TABLE reservations");
            stmt.executeUpdate("TRUNCATE TABLE menu_items");
            stmt.executeUpdate("TRUNCATE TABLE tables");
            stmt.executeUpdate("TRUNCATE TABLE restaurants");
            stmt.executeUpdate("TRUNCATE TABLE users");

            // 1. Insert users
            ps = conn.prepareStatement("INSERT INTO users (id, name, email, password_hash, role, restaurant_id, phone) VALUES (?, ?, ?, ?, ?, ?, ?)");
            for (Person u : store.getUsers().findAllSorted()) {
                ps.setInt(1, u.getId());
                ps.setString(2, u.getName());
                ps.setString(3, u.getEmail());
                ps.setString(4, u.getPasswordHash());
                ps.setString(5, u.getRole().getValue());
                if (u.getRestaurantId() != null) ps.setInt(6, u.getRestaurantId().intValue());
                else ps.setNull(6, Types.INTEGER);
                ps.setString(7, u.getPhone());
                ps.addBatch();
            }
            ps.executeBatch();
            closeQuietly(null, ps, null);

            // 2. Insert restaurants
            ps = conn.prepareStatement("INSERT INTO restaurants (id, owner_id, name, address, lat, lng, image_url, opening_time, closing_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
            for (Restaurant r : store.getRestaurants().findAllSorted()) {
                ps.setInt(1, r.getId());
                if (r.getOwnerId() != null) ps.setInt(2, r.getOwnerId().intValue());
                else ps.setNull(2, Types.INTEGER);
                ps.setString(3, r.getName());
                ps.setString(4, r.getAddress());
                ps.setDouble(5, r.getLat());
                ps.setDouble(6, r.getLng());
                ps.setString(7, r.getImageUrl());
                ps.setString(8, r.getOpeningTime());
                ps.setString(9, r.getClosingTime());
                ps.addBatch();
            }
            ps.executeBatch();
            closeQuietly(null, ps, null);

            // 3. Insert tables
            ps = conn.prepareStatement("INSERT INTO tables (id, restaurant_id, table_number, capacity, pos_x, pos_y, status) VALUES (?, ?, ?, ?, ?, ?, ?)");
            for (DiningTable t : store.getTables().findAllSorted()) {
                ps.setInt(1, t.getId());
                ps.setInt(2, t.getRestaurantId());
                ps.setString(3, t.getTableNumber());
                ps.setInt(4, t.getCapacity());
                ps.setDouble(5, t.getPosX());
                ps.setDouble(6, t.getPosY());
                ps.setString(7, t.getStatus().getLabel());
                ps.addBatch();
            }
            ps.executeBatch();
            closeQuietly(null, ps, null);

            // 4. Insert menu_items
            ps = conn.prepareStatement("INSERT INTO menu_items (id, restaurant_id, name, price, category, description, image_url) VALUES (?, ?, ?, ?, ?, ?, ?)");
            for (MenuItem m : store.getMenuItems().findAllSorted()) {
                ps.setInt(1, m.getId());
                ps.setInt(2, m.getRestaurantId());
                ps.setString(3, m.getName());
                ps.setDouble(4, m.getPrice());
                ps.setString(5, m.getCategory());
                ps.setString(6, m.getDescription());
                ps.setString(7, m.getImageUrl());
                ps.addBatch();
            }
            ps.executeBatch();
            closeQuietly(null, ps, null);

            // 5. Insert reservations
            ps = conn.prepareStatement("INSERT INTO reservations (id, restaurant_id, table_id, user_id, customer_name, customer_email, customer_phone, arrival_time, deposit_paid, order_items_json, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
            for (Reservation res : store.getReservations().findAllSorted()) {
                ps.setInt(1, res.getId());
                ps.setInt(2, res.getRestaurantId());
                ps.setInt(3, res.getTableId());
                if (res.getUserId() != null) ps.setInt(4, res.getUserId().intValue());
                else ps.setNull(4, Types.INTEGER);
                ps.setString(5, res.getCustomerName());
                ps.setString(6, res.getCustomerEmail());
                ps.setString(7, res.getCustomerPhone());
                ps.setString(8, res.getArrivalTime());
                ps.setDouble(9, res.getDepositPaid());
                ps.setString(10, orderItemsToJson(res.getOrderItems()));
                ps.setString(11, res.getStatus().getLabel());
                ps.addBatch();
            }
            ps.executeBatch();
            closeQuietly(null, ps, null);

            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            System.err.println("JDBC sync failed (" + ex.getMessage() + ") — File I/O snapshot still saved.");
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
            closeQuietly(null, stmt, null);
            closeQuietly(null, ps, conn);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<OrderItem> parseOrderItemsJson(String json) {
        List<OrderItem> items = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return items;
        try {
            Map<String, Object> wrapper = SimpleJson.parseObject("{\"items\":" + json + "}");
            Object raw = wrapper.get("items");
            if (raw instanceof List) {
                for (Object obj : (List<Object>) raw) {
                    if (obj instanceof Map) {
                        Map<String, Object> m = (Map<String, Object>) obj;
                        int id = m.get("id") instanceof Number ? ((Number) m.get("id")).intValue() : 0;
                        String name = m.get("name") != null ? String.valueOf(m.get("name")) : "";
                        double price = m.get("price") instanceof Number ? ((Number) m.get("price")).doubleValue() : 0.0;
                        int qty = m.get("quantity") instanceof Number ? ((Number) m.get("quantity")).intValue() : 1;
                        items.add(new OrderItem(id, name, price, qty));
                    }
                }
            }
        } catch (Exception ignored) {}
        return items;
    }

    private static String orderItemsToJson(List<OrderItem> items) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (items != null) {
            for (OrderItem oi : items) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", Integer.valueOf(oi.getId()));
                m.put("name", oi.getName());
                m.put("price", Double.valueOf(oi.getPrice()));
                m.put("quantity", Integer.valueOf(oi.getQuantity()));
                list.add(m);
            }
        }
        return SimpleJson.stringify(list);
    }

    private static void closeQuietly(ResultSet rs, Statement st, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (st != null) st.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}
