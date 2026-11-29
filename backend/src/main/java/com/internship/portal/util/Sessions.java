package com.internship.portal.util;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps login sessions in memory.
 * After login the browser receives a random token and sends it back in the
 * "Authorization: Bearer <token>" header on every request.
 * (Restarting the server logs everybody out - fine for a mini project.)
 */
public final class Sessions {

    private static final long LIFETIME_MS = 8L * 60 * 60 * 1000; // 8 hours
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<String, Session> STORE = new ConcurrentHashMap<>();

    private record Session(long userId, long expiresAt) {
    }

    private Sessions() {
    }

    public static String create(long userId) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        StringBuilder token = new StringBuilder();
        for (byte b : bytes) {
            token.append(String.format("%02x", b));
        }
        STORE.put(token.toString(), new Session(userId, System.currentTimeMillis() + LIFETIME_MS));
        return token.toString();
    }

    /** Returns the user id for a valid token, or null. */
    public static Long getUserId(String token) {
        if (token == null) {
            return null;
        }
        Session s = STORE.get(token);
        if (s == null) {
            return null;
        }
        if (s.expiresAt() < System.currentTimeMillis()) {
            STORE.remove(token);
            return null;
        }
        return s.userId();
    }

    public static void remove(String token) {
        if (token != null) {
            STORE.remove(token);
        }
    }
}
