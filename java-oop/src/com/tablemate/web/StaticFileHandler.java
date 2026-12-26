package com.tablemate.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Serves static HTML/CSS/JS files from the public directory using
 * FileInputStream and BufferedInputStream (Unit 4 I/O) with SPA fallback.
 */
public class StaticFileHandler implements HttpHandler {
    private final File publicDir;

    public StaticFileHandler(String publicDirPath) {
        this.publicDir = new File(publicDirPath);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            byte[] msg = "Method Not Allowed".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(405, msg.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(msg);
            }
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path == null || path.equals("/")) {
            path = "/index.html";
        }
        // Prevent path traversal
        if (path.contains("..")) {
            path = "/index.html";
        }

        File target = new File(publicDir, path.substring(1));
        if (!target.exists() || target.isDirectory()) {
            target = new File(publicDir, "index.html");
        }

        byte[] content = readFileBuffered(target);
        exchange.getResponseHeaders().set("Content-Type", detectContentType(target.getName()));
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private byte[] readFileBuffered(File file) throws IOException {
        FileInputStream fis = null;
        BufferedInputStream bis = null;
        try {
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);
            return bis.readAllBytes();
        } finally {
            try {
                if (bis != null) bis.close();
                else if (fis != null) fis.close();
            } catch (IOException ignored) {}
        }
    }

    private String detectContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (lower.endsWith(".json")) return "application/json; charset=utf-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
