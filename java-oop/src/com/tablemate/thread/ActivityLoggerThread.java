package com.tablemate.thread;

import com.tablemate.storage.DataStore;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Runnable worker thread draining queued audit events and writing them via
 * BufferedOutputStream / FileOutputStream (Unit 4: Multithreading & I/O).
 */
public class ActivityLoggerThread implements Runnable {
    private final DataStore store;
    private volatile boolean running = true;

    public ActivityLoggerThread(DataStore store) {
        this.store = store;
    }

    public void shutdown() {
        this.running = false;
    }

    @Override
    public void run() {
        while (running) {
            flushPending();
            try {
                Thread.sleep(500L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        flushPending();
    }

    private void flushPending() {
        String event;
        while ((event = store.pollActivity()) != null) {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            store.getPersistence().appendLogLine("[" + ts + "] " + event);
        }
    }
}
