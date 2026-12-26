package com.tablemate.storage;

import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
import com.tablemate.model.Person;
import com.tablemate.model.Reservation;
import com.tablemate.model.Restaurant;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Handles binary object persistence and audit logging using FileInputStream,
 * FileOutputStream, BufferedInputStream, and BufferedOutputStream (Unit 4 I/O).
 */
public class FilePersistenceManager {
    private final String dataFilePath;
    private final String logFilePath;

    public FilePersistenceManager(String dataDir) {
        File dir = new File(dataDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.dataFilePath = new File(dir, "tablemate_store.dat").getPath();
        this.logFilePath = new File(dir, "tablemate_audit.log").getPath();
    }

    public static class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        public List<Person> users;
        public List<Restaurant> restaurants;
        public List<DiningTable> tables;
        public List<MenuItem> menuItems;
        public List<Reservation> reservations;
        public int nextUserId;
        public int nextRestaurantId;
        public int nextTableId;
        public int nextMenuId;
        public int nextReservationId;
    }

    /**
     * Persists the full in-memory snapshot using FileOutputStream + BufferedOutputStream.
     */
    public synchronized void saveSnapshot(Snapshot snapshot) throws IOException {
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        ObjectOutputStream oos = null;
        try {
            fos = new FileOutputStream(dataFilePath);
            bos = new BufferedOutputStream(fos);
            oos = new ObjectOutputStream(bos);
            oos.writeObject(snapshot);
            oos.flush();
        } finally {
            try {
                if (oos != null) oos.close();
                else if (bos != null) bos.close();
                else if (fos != null) fos.close();
            } catch (IOException ignored) {}
        }
    }

    /**
     * Loads a previously saved snapshot using FileInputStream + BufferedInputStream.
     * Demonstrates nested try-catch-finally and multiple catch clauses (Unit 3 & 4).
     */
    public synchronized Snapshot loadSnapshot() {
        File f = new File(dataFilePath);
        if (!f.exists() || f.length() == 0) {
            return null;
        }
        FileInputStream fis = null;
        BufferedInputStream bis = null;
        ObjectInputStream ois = null;
        try {
            fis = new FileInputStream(f);
            bis = new BufferedInputStream(fis);
            ois = new ObjectInputStream(bis);
            try {
                Object obj = ois.readObject();
                if (obj instanceof Snapshot) {
                    return (Snapshot) obj;
                }
            } catch (ClassNotFoundException | ClassCastException ex) {
                System.err.println("Snapshot format mismatch; starting fresh seed: " + ex.getMessage());
            }
        } catch (IOException ex) {
            System.err.println("Failed to read persisted data file: " + ex.getMessage());
        } finally {
            try {
                if (ois != null) ois.close();
                else if (bis != null) bis.close();
                else if (fis != null) fis.close();
            } catch (IOException ignored) {}
        }
        return null;
    }

    /**
     * Appends an audit log line using FileOutputStream + BufferedOutputStream.
     */
    public synchronized void appendLogLine(String line) {
        if (line == null || line.isEmpty()) return;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        try {
            fos = new FileOutputStream(logFilePath, true);
            bos = new BufferedOutputStream(fos);
            byte[] bytes = (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8);
            bos.write(bytes);
            bos.flush();
        } catch (IOException ex) {
            System.err.println("Audit log write failed: " + ex.getMessage());
        } finally {
            try {
                if (bos != null) bos.close();
                else if (fos != null) fos.close();
            } catch (IOException ignored) {}
        }
    }

    /**
     * Reads audit log tail via FileInputStream + BufferedInputStream.
     */
    public synchronized String readAuditTail(int maxBytes) {
        File f = new File(logFilePath);
        if (!f.exists()) return "";
        FileInputStream fis = null;
        BufferedInputStream bis = null;
        try {
            fis = new FileInputStream(f);
            bis = new BufferedInputStream(fis);
            byte[] all = bis.readAllBytes();
            int start = Math.max(0, all.length - maxBytes);
            return new String(all, start, all.length - start, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return "";
        } finally {
            try {
                if (bis != null) bis.close();
                else if (fis != null) fis.close();
            } catch (IOException ignored) {}
        }
    }
}
