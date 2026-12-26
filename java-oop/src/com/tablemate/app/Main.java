package com.tablemate.app;

import com.sun.net.httpserver.HttpServer;
import com.tablemate.storage.DataStore;
import com.tablemate.thread.ActivityLoggerThread;
import com.tablemate.thread.SlotMonitorThread;
import com.tablemate.web.ApiRouter;
import com.tablemate.web.StaticFileHandler;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Entry point for the Tablemate Java OOP HTTP Server.
 * Demonstrates Command-Line Arguments, Thread management (main thread,
 * Thread/Runnable creation, setPriority, isAlive, join), and OOP startup (Unit 1 & 4).
 */
public class Main {
    private static final int DEFAULT_PORT = 3000;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        boolean forceReseed = false;

        // Parse Command-Line Arguments (Unit 1)
        for (String arg : args) {
            if ("--reseed".equalsIgnoreCase(arg) || "-f".equalsIgnoreCase(arg)) {
                forceReseed = true;
            } else if ("--help".equalsIgnoreCase(arg) || "-h".equalsIgnoreCase(arg)) {
                System.out.println("Usage: java -cp out com.tablemate.app.Main [port] [--reseed]");
                return;
            } else {
                try {
                    port = Integer.parseInt(arg);
                } catch (NumberFormatException ex) {
                    System.err.println("Ignoring unrecognized argument: " + arg);
                }
            }
        }

        Thread mainThread = Thread.currentThread();
        mainThread.setName("Tablemate-Main");

        String baseDir = resolveBaseDir();
        String dataDir = new File(baseDir, "data").getPath();
        String publicDir = new File(baseDir, "public").getPath();

        DataStore store = DataStore.getInstance(dataDir);
        store.initialize(forceReseed);

        // Start Multithreaded background workers (Unit 4)
        ActivityLoggerThread loggerTask = new ActivityLoggerThread(store);
        Thread loggerThread = new Thread(loggerTask, "Tablemate-AuditLogger");
        loggerThread.setPriority(Thread.NORM_PRIORITY - 1);
        loggerThread.start();

        SlotMonitorThread monitorThread = new SlotMonitorThread(store);
        monitorThread.start();

        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/api/", new ApiRouter(store));
            server.createContext("/", new StaticFileHandler(publicDir));
            server.setExecutor(Executors.newFixedThreadPool(8));
            server.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutting down Tablemate Java OOP Server...");
                server.stop(1);
                loggerTask.shutdown();
                monitorThread.stopMonitor();
                try {
                    if (loggerThread.isAlive()) loggerThread.join(1500);
                    if (monitorThread.isAlive()) monitorThread.join(1500);
                } catch (InterruptedException ignored) {}
                store.persist();
            }, "Tablemate-Shutdown"));

            String jdbcStatus = store.getJdbc().isConnected()
                    ? "Connected (" + store.getJdbc().getJdbcUrl() + ")"
                    : "Offline Fallback (File I/O only)";

            System.out.println("============================================================");
            System.out.println("  Tablemate OOP Java Server running at http://localhost:" + port);
            System.out.println("  Main Thread      : " + mainThread.getName());
            System.out.println("  Audit Thread     : " + loggerThread.getName() + " (alive=" + loggerThread.isAlive() + ")");
            System.out.println("  Monitor Thread   : " + monitorThread.getName() + " (alive=" + monitorThread.isAlive() + ")");
            System.out.println("  JDBC Status      : " + jdbcStatus);
            System.out.println("  File Backup      : " + new File(dataDir, "tablemate_store.dat").getPath());
            System.out.println("  Restaurants Seed : " + store.getRestaurants().count() + " South Indian venues");
            System.out.println("============================================================");
        } catch (IOException ex) {
            System.err.println("Failed to start HTTP server on port " + port + ": " + ex.getMessage());
            loggerTask.shutdown();
            monitorThread.stopMonitor();
            System.exit(1);
        }
    }

    private static String resolveBaseDir() {
        File directPublic = new File("public");
        if (directPublic.exists() && directPublic.isDirectory()) {
            return ".";
        }
        File subPublic = new File("java-oop/public");
        if (subPublic.exists() && subPublic.isDirectory()) {
            return "java-oop";
        }
        return ".";
    }
}
