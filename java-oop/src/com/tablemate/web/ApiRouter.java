package com.tablemate.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.tablemate.enums.UserRole;
import com.tablemate.exception.InvalidInputException;
import com.tablemate.exception.ResourceNotFoundException;
import com.tablemate.exception.TablemateException;
import com.tablemate.exception.UnauthorizedAccessException;
import com.tablemate.service.AdminService;
import com.tablemate.service.AuthService;
import com.tablemate.service.BookingService;
import com.tablemate.service.PartnerService;
import com.tablemate.service.RestaurantService;
import com.tablemate.storage.DataStore;
import com.tablemate.util.SecurityUtil;
import com.tablemate.util.SecurityUtil.TokenClaims;
import com.tablemate.util.SimpleJson;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API dispatcher for /api/* routes using com.sun.net.httpserver.HttpHandler.
 * Demonstrates nested try, multiple catch clauses, and finally (Unit 3).
 */
public class ApiRouter implements HttpHandler {
    private final DataStore store;
    private final AuthService authService;
    private final RestaurantService restaurantService;
    private final BookingService bookingService;
    private final PartnerService partnerService;
    private final AdminService adminService;

    public ApiRouter(DataStore store) {
        this.store = store;
        this.authService = new AuthService(store);
        this.restaurantService = new RestaurantService(store);
        this.bookingService = new BookingService(store);
        this.partnerService = new PartnerService(store);
        this.adminService = new AdminService(store);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");

        String method = exchange.getRequestMethod().toUpperCase();
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());

        int statusCode = 200;
        Object payload;

        try {
            try {
                Map<String, Object> body = ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method))
                        ? SimpleJson.parseObject(readBody(exchange.getRequestBody()))
                        : new LinkedHashMap<>();

                payload = routeRequest(method, path, query, body, exchange);
            } catch (NumberFormatException nfex) {
                throw new InvalidInputException("Invalid numeric ID or coordinate parameter.");
            }
        } catch (TablemateException tex) {
            statusCode = tex.getStatusCode();
            payload = errorObj(tex.getMessage());
        } catch (IOException ioex) {
            statusCode = 500;
            payload = errorObj("I/O error while reading request: " + ioex.getMessage());
        } catch (Exception ex) {
            statusCode = 500;
            payload = errorObj(ex.getMessage() != null ? ex.getMessage() : "Internal server error.");
        } finally {
            // Ensure response stream handling never leaks
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        }

        byte[] jsonBytes = SimpleJson.stringify(payload).getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, jsonBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(jsonBytes);
        }
    }

    private Object routeRequest(String method, String path, Map<String, String> query,
                                Map<String, Object> body, HttpExchange exchange) throws TablemateException {
        // --- Auth Routes ---
        if ("/api/auth/register".equals(path) && "POST".equals(method)) {
            return authService.register(body);
        }
        if ("/api/auth/login".equals(path) && "POST".equals(method)) {
            return authService.login(body);
        }
        if ("/api/auth/me".equals(path) && "GET".equals(method)) {
            TokenClaims claims = requireAuth(exchange);
            return authService.getMe(claims.getId());
        }
        if ("/api/auth/profile".equals(path) && "PUT".equals(method)) {
            TokenClaims claims = requireAuth(exchange);
            return authService.updateProfile(claims.getId(), body);
        }

        // --- Public Restaurant & Booking Routes ---
        if ("/api/restaurants/nearby".equals(path) && "GET".equals(method)) {
            double lat = parseDoubleOrDefault(query.get("lat"), 12.9427);
            double lng = parseDoubleOrDefault(query.get("lng"), 77.5714);
            return restaurantService.getNearby(lat, lng);
        }
        if (("/api/restaurants/register".equals(path) || "/api/partners/register".equals(path)) && "POST".equals(method)) {
            body.put("role", "restaurant");
            if (body.containsKey("name") && !body.containsKey("restaurantName")) {
                body.put("restaurantName", body.get("name"));
            }
            return authService.register(body);
        }
        if (path.startsWith("/api/restaurants/") && "GET".equals(method)) {
            String rest = path.substring("/api/restaurants/".length());
            String[] segs = rest.split("/");
            int restId = Integer.parseInt(segs[0]);
            if (segs.length == 1) {
                return restaurantService.getById(restId);
            }
            if (segs.length == 2 && "menu".equals(segs[1])) {
                return restaurantService.getMenu(restId);
            }
            if (segs.length == 2 && "tables".equals(segs[1])) {
                String slot = query.getOrDefault("arrivalTime", query.getOrDefault("time", ""));
                return restaurantService.getTablesWithAvailability(restId, slot);
            }
        }
        if ("/api/checkout".equals(path) && "POST".equals(method)) {
            TokenClaims claims = optionalAuth(exchange);
            return bookingService.checkout(body, claims);
        }

        // --- Customer Reservation Routes ---
        if ("/api/customer/reservations".equals(path) && "GET".equals(method)) {
            TokenClaims claims = requireAuth(exchange);
            return bookingService.getCustomerReservations(claims);
        }
        if (path.startsWith("/api/customer/reservations/")) {
            TokenClaims claims = requireAuth(exchange);
            String tail = path.substring("/api/customer/reservations/".length());
            String[] segs = tail.split("/");
            int resId = Integer.parseInt(segs[0]);
            if (segs.length == 2 && "cancel".equals(segs[1]) && "PATCH".equals(method)) {
                return bookingService.cancelCustomerReservation(resId, claims);
            }
            if (segs.length == 1 && "PUT".equals(method)) {
                return bookingService.updateCustomerReservation(resId, body, claims);
            }
        }

        // --- Restaurant Partner Routes ---
        if (path.startsWith("/api/partner/")) {
            TokenClaims claims = requireRole(exchange, UserRole.RESTAURANT, UserRole.ADMIN);
            Integer queryRestId = query.containsKey("restaurantId")
                    ? Integer.valueOf(Integer.parseInt(query.get("restaurantId")))
                    : null;

            if ("/api/partner/my-restaurant".equals(path)) {
                if ("GET".equals(method)) return partnerService.getDashboard(claims, queryRestId);
                if ("PUT".equals(method)) return partnerService.updateDetails(claims, queryRestId, body);
            }
            if ("/api/partner/tables".equals(path) && "POST".equals(method)) {
                return partnerService.addTable(claims, queryRestId, body);
            }
            if (path.startsWith("/api/partner/tables/")) {
                int tableId = Integer.parseInt(path.substring("/api/partner/tables/".length()));
                if ("PUT".equals(method)) return partnerService.updateTable(claims, queryRestId, tableId, body);
                if ("DELETE".equals(method)) return partnerService.deleteTable(claims, queryRestId, tableId);
            }
            if ("/api/partner/menu".equals(path) && "POST".equals(method)) {
                return partnerService.addMenuItem(claims, queryRestId, body);
            }
            if (path.startsWith("/api/partner/menu/")) {
                int itemId = Integer.parseInt(path.substring("/api/partner/menu/".length()));
                if ("PUT".equals(method)) return partnerService.updateMenuItem(claims, queryRestId, itemId, body);
                if ("DELETE".equals(method)) return partnerService.deleteMenuItem(claims, queryRestId, itemId);
            }
            if (path.startsWith("/api/partner/reservations/")) {
                int resId = Integer.parseInt(path.substring("/api/partner/reservations/".length()));
                if ("PATCH".equals(method)) return partnerService.updateReservationStatus(claims, queryRestId, resId, body);
                if ("PUT".equals(method)) return partnerService.updateReservation(claims, queryRestId, resId, body);
                if ("DELETE".equals(method)) return partnerService.deleteReservation(claims, queryRestId, resId);
            }
        }

        // --- Admin Portal Routes ---
        if (path.startsWith("/api/admin/")) {
            TokenClaims claims = requireRole(exchange, UserRole.ADMIN);
            if ("/api/admin/overview".equals(path) && "GET".equals(method)) {
                return adminService.getOverview();
            }
            if ("/api/admin/restaurants".equals(path)) {
                if ("GET".equals(method)) return adminService.getRestaurants();
                if ("POST".equals(method)) return adminService.createRestaurant(body);
            }
            if (path.startsWith("/api/admin/restaurants/")) {
                int rId = Integer.parseInt(path.substring("/api/admin/restaurants/".length()));
                if ("PUT".equals(method)) return adminService.updateRestaurant(rId, body);
                if ("DELETE".equals(method)) return adminService.deleteRestaurant(rId);
            }
            if ("/api/admin/users".equals(path)) {
                if ("GET".equals(method)) return adminService.getUsers();
                if ("POST".equals(method)) return adminService.createUser(body);
            }
            if (path.startsWith("/api/admin/users/")) {
                int uId = Integer.parseInt(path.substring("/api/admin/users/".length()));
                if ("PUT".equals(method)) return adminService.updateUser(uId, body);
                if ("DELETE".equals(method)) return adminService.deleteUser(uId, claims);
            }
            if ("/api/admin/reservations".equals(path) && "GET".equals(method)) {
                return adminService.getAllReservations();
            }
        }

        // --- System Audit Stack endpoint ---
        if ("/api/system/audit".equals(path) && "GET".equals(method)) {
            Map<String, Object> audit = new LinkedHashMap<>();
            audit.put("recentActions", store.getActionStack().toRecentFirstList());
            audit.put("categories", new java.util.ArrayList<>(store.getMenuCategories()));
            return audit;
        }

        throw new ResourceNotFoundException("API endpoint not found: " + method + " " + path);
    }

    private TokenClaims optionalAuth(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7).trim();
        return SecurityUtil.verifyToken(token);
    }

    private TokenClaims requireAuth(HttpExchange exchange) throws UnauthorizedAccessException {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedAccessException(401, "Authentication required. Please sign in.");
        }
        TokenClaims claims = SecurityUtil.verifyToken(authHeader.substring(7).trim());
        if (claims == null) {
            throw new UnauthorizedAccessException(403, "Session expired or invalid. Please sign in again.");
        }
        return claims;
    }

    private TokenClaims requireRole(HttpExchange exchange, UserRole... allowed) throws UnauthorizedAccessException {
        TokenClaims claims = requireAuth(exchange);
        for (UserRole role : allowed) {
            if (claims.getRole() == role) {
                return claims;
            }
        }
        throw new UnauthorizedAccessException(403, "Access denied: insufficient permissions");
    }

    private static String readBody(InputStream is) throws IOException {
        BufferedInputStream bis = new BufferedInputStream(is);
        byte[] bytes = bis.readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        String[] pairs = raw.split("&");
        for (String p : pairs) {
            int eq = p.indexOf('=');
            if (eq > 0) {
                String k = URLDecoder.decode(p.substring(0, eq), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(p.substring(eq + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static double parseDoubleOrDefault(String s, double fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static Map<String, Object> errorObj(String msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", msg);
        return m;
    }
}
