package com.internship.portal.server;

import com.internship.portal.util.Json;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Everything a controller needs to know about the incoming request. */
public class ApiRequest {

    private final HttpExchange exchange;
    private final Map<String, String> query = new HashMap<>();
    private final Map<String, String> pathParams = new HashMap<>();
    private Map<String, Object> body;
    private boolean bodyRead = false;
    private Map<String, Object> user; // logged-in user (null if not logged in)

    public ApiRequest(HttpExchange exchange) {
        this.exchange = exchange;
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw != null && !raw.isEmpty()) {
            for (String pair : raw.split("&")) {
                int eq = pair.indexOf('=');
                String key = eq >= 0 ? pair.substring(0, eq) : pair;
                String val = eq >= 0 ? pair.substring(eq + 1) : "";
                query.put(URLDecoder.decode(key, StandardCharsets.UTF_8),
                        URLDecoder.decode(val, StandardCharsets.UTF_8));
            }
        }
    }

    // ---------- request info ----------

    public String bearerToken() {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    void setUser(Map<String, Object> user) {
        this.user = user;
    }

    void setPathParam(String name, String value) {
        pathParams.put(name, value);
    }

    public Map<String, Object> user() {
        return user;
    }

    public long userId() {
        return ((Number) user.get("id")).longValue();
    }

    public String role() {
        return user == null ? null : (String) user.get("role");
    }

    // ---------- URL parts ----------

    public String queryParam(String name) {
        String v = query.get(name);
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    public long pathLong(String name) {
        try {
            return Long.parseLong(pathParams.get(name));
        } catch (NumberFormatException e) {
            throw new ApiException(400, "Invalid " + name);
        }
    }

    // ---------- JSON body ----------

    public Map<String, Object> body() {
        if (!bodyRead) {
            bodyRead = true;
            try {
                byte[] bytes = exchange.getRequestBody().readAllBytes();
                if (bytes.length > 0) {
                    body = Json.parseObject(new String(bytes, StandardCharsets.UTF_8));
                }
            } catch (IllegalArgumentException e) {
                throw new ApiException(400, "Invalid JSON in request body");
            } catch (IOException e) {
                throw new ApiException(400, "Could not read request body");
            }
            if (body == null) {
                body = new HashMap<>();
            }
        }
        return body;
    }

    /** Trimmed string value, or null if missing/blank. */
    public String str(String key) {
        Object v = body().get(key);
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() ? null : s;
    }

    /** Exact string value (used for passwords - no trimming). */
    public String rawString(String key) {
        Object v = body().get(key);
        return v == null ? null : String.valueOf(v);
    }

    public String required(String key, String label) {
        String v = str(key);
        if (v == null) {
            throw new ApiException(400, label + " is required");
        }
        return v;
    }

    public Integer integer(String key, String label) {
        String v = str(key);
        if (v == null) {
            return null;
        }
        try {
            return (int) Double.parseDouble(v);
        } catch (NumberFormatException e) {
            throw new ApiException(400, label + " must be a number");
        }
    }

    public Double decimal(String key, String label) {
        String v = str(key);
        if (v == null) {
            return null;
        }
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            throw new ApiException(400, label + " must be a number");
        }
    }
}
