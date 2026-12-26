package com.tablemate.util;

import com.tablemate.enums.UserRole;
import com.tablemate.model.Person;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Handles password hashing (salted SHA-256) and JWT HS256 token creation/verification
 * using standard JDK crypto APIs with no external libraries.
 */
public final class SecurityUtil {
    private static final String JWT_SECRET = "tablemate_java_oop_jwt_secret_2026";
    private static final long TOKEN_TTL_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SecurityUtil() {}

    public static String hashPassword(String rawPassword) {
        byte[] saltBytes = new byte[12];
        RANDOM.nextBytes(saltBytes);
        String salt = Base64.getUrlEncoder().withoutPadding().encodeToString(saltBytes);
        String digest = sha256Hex(salt + ":" + rawPassword);
        return salt + "$" + digest;
    }

    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        int sep = storedHash.indexOf('$');
        if (sep <= 0) {
            return false;
        }
        String salt = storedHash.substring(0, sep);
        String expected = storedHash.substring(sep + 1);
        String actual = sha256Hex(salt + ":" + rawPassword);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static String generateToken(Person user) {
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", Integer.valueOf(user.getId()));
        payload.put("email", user.getEmail());
        payload.put("name", user.getName());
        payload.put("role", user.getRole().getValue());
        payload.put("restaurant_id", user.getRestaurantId());
        payload.put("exp", Long.valueOf(System.currentTimeMillis() + TOKEN_TTL_MS));

        String headerPart = base64Url(SimpleJson.stringify(header).getBytes(StandardCharsets.UTF_8));
        String payloadPart = base64Url(SimpleJson.stringify(payload).getBytes(StandardCharsets.UTF_8));
        String signingInput = headerPart + "." + payloadPart;
        String sigPart = hmacSha256(signingInput);
        return signingInput + "." + sigPart;
    }

    public static TokenClaims verifyToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            String[] parts = token.trim().split("\\.");
            if (parts.length != 3) {
                return null;
            }
            String signingInput = parts[0] + "." + parts[1];
            String expectedSig = hmacSha256(signingInput);
            if (!MessageDigest.isEqual(
                    expectedSig.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            String json = new String(decodedBytes, StandardCharsets.UTF_8);
            Map<String, Object> claims = SimpleJson.parseObject(json);
            Object expObj = claims.get("exp");
            if (expObj instanceof Number) {
                long exp = ((Number) expObj).longValue();
                if (System.currentTimeMillis() > exp) {
                    return null;
                }
            }
            int id = ((Number) claims.get("id")).intValue();
            String email = String.valueOf(claims.get("email"));
            String name = String.valueOf(claims.get("name"));
            UserRole role = UserRole.fromString(String.valueOf(claims.get("role")));
            Object restObj = claims.get("restaurant_id");
            Integer restId = (restObj instanceof Number) ? Integer.valueOf(((Number) restObj).intValue()) : null;
            return new TokenClaims(id, email, name, role, restId);
        } catch (Exception ex) {
            return null;
        }
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) sb.append('0');
                sb.append(hex);
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    private static String hmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(JWT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(key);
            return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("HMAC-SHA256 unavailable", ex);
        }
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static class TokenClaims {
        private final int id;
        private final String email;
        private final String name;
        private final UserRole role;
        private final Integer restaurantId;

        public TokenClaims(int id, String email, String name, UserRole role, Integer restaurantId) {
            this.id = id;
            this.email = email;
            this.name = name;
            this.role = role;
            this.restaurantId = restaurantId;
        }

        public int getId() { return id; }
        public String getEmail() { return email; }
        public String getName() { return name; }
        public UserRole getRole() { return role; }
        public Integer getRestaurantId() { return restaurantId; }
    }
}
