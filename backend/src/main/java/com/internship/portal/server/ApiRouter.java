package com.internship.portal.server;

import com.internship.portal.config.Database;
import com.internship.portal.dao.UserDAO;
import com.internship.portal.util.Json;
import com.internship.portal.util.Sessions;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Receives every request that starts with /api, finds the matching route,
 * checks who is allowed to call it, runs it and sends back JSON.
 */
public class ApiRouter implements HttpHandler {

    private record RouteDef(String method, Pattern pattern, List<String> paramNames, Access access, Route handler) {
    }

    private final List<RouteDef> routes = new ArrayList<>();

    /**
     * Register a route. Use {name} for URL parameters, e.g. "/api/internships/{id}".
     */
    public void add(String method, String template, Access access, Route handler) {
        List<String> names = new ArrayList<>();
        Matcher m = Pattern.compile("\\{(\\w+)}").matcher(template);
        StringBuilder regex = new StringBuilder();
        int last = 0;
        while (m.find()) {
            regex.append(Pattern.quote(template.substring(last, m.start())));
            regex.append("([^/]+)");
            names.add(m.group(1));
            last = m.end();
        }
        regex.append(Pattern.quote(template.substring(last)));
        routes.add(new RouteDef(method, Pattern.compile("^" + regex + "$"), names, access, handler));
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        int status = 500;
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        try {
            addCorsHeaders(ex);
            if ("OPTIONS".equals(method)) { // browser "pre-flight" check
                status = 204;
                ex.sendResponseHeaders(204, -1);
                return;
            }
            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }

            RouteDef found = null;
            Matcher foundMatcher = null;
            boolean pathExists = false;
            for (RouteDef r : routes) {
                Matcher m = r.pattern().matcher(path);
                if (m.matches()) {
                    pathExists = true;
                    if (r.method().equals(method)) {
                        found = r;
                        foundMatcher = m;
                        break;
                    }
                }
            }
            if (found == null) {
                throw new ApiException(pathExists ? 405 : 404,
                        pathExists ? "Method not allowed" : "API endpoint not found");
            }

            ApiRequest request = new ApiRequest(ex);
            for (int i = 0; i < found.paramNames().size(); i++) {
                request.setPathParam(found.paramNames().get(i), foundMatcher.group(i + 1));
            }
            request.setUser(loadUser(request.bearerToken()));
            checkAccess(found.access(), request);

            Object result = found.handler().handle(request);
            if (result instanceof ApiResponse r) {
                status = r.status();
                send(ex, status, r.body());
            } else {
                status = 200;
                send(ex, 200, result);
            }
        } catch (ApiException e) {
            status = e.getStatus();
            send(ex, status, error(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            status = 500;
            send(ex, 500, error("Internal server error. Check the backend console for details."));
        } finally {
            System.out.println(method + " " + path + " -> " + status);
            ex.close();
        }
    }

    /** Looks up the logged-in user for a token (null if not logged in or deactivated). */
    private Map<String, Object> loadUser(String token) throws Exception {
        Long userId = Sessions.getUserId(token);
        if (userId == null) {
            return null;
        }
        Map<String, Object> user = UserDAO.findById(userId);
        if (user == null || !Database.bool(user.get("isActive"))) {
            Sessions.remove(token);
            return null;
        }
        return user;
    }

    private void checkAccess(Access access, ApiRequest request) {
        if (access == Access.PUBLIC) {
            return;
        }
        if (request.user() == null) {
            throw new ApiException(401, "Please log in to continue");
        }
        if (access != Access.ANY_USER && !access.name().equals(request.role())) {
            throw new ApiException(403, "You do not have permission to do this");
        }
    }

    private static Map<String, Object> error(String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", message);
        return m;
    }

    private static void addCorsHeaders(HttpExchange ex) {
        // Lets the frontend also work when opened with VS Code "Live Server" (another port)
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    }

    private static void send(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = Json.stringify(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
