package com.internship.portal.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Serves the website itself: HTML/CSS/JS from the "frontend" folder and
 * images from the "assets" folder (URL prefix /assets/).
 */
public class StaticHandler implements HttpHandler {

    private static final Map<String, String> TYPES = Map.ofEntries(
            Map.entry("html", "text/html; charset=utf-8"),
            Map.entry("css", "text/css; charset=utf-8"),
            Map.entry("js", "application/javascript; charset=utf-8"),
            Map.entry("json", "application/json; charset=utf-8"),
            Map.entry("svg", "image/svg+xml"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("gif", "image/gif"),
            Map.entry("ico", "image/x-icon"),
            Map.entry("webp", "image/webp"),
            Map.entry("txt", "text/plain; charset=utf-8"));

    private final Path frontendDir;
    private final Path assetsDir;

    public StaticHandler(Path frontendDir, Path assetsDir) {
        this.frontendDir = frontendDir;
        this.assetsDir = assetsDir;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            if (!"GET".equals(method) && !"HEAD".equals(method)) {
                respond(ex, 405, "text/plain; charset=utf-8", "Method not allowed".getBytes(StandardCharsets.UTF_8));
                return;
            }

            String urlPath = URLDecoder.decode(ex.getRequestURI().getPath(), StandardCharsets.UTF_8);
            Path base = frontendDir;
            if (urlPath.startsWith("/assets/")) {
                base = assetsDir;
                urlPath = urlPath.substring("/assets".length());
            }
            if (urlPath.equals("/") || urlPath.isEmpty()) {
                urlPath = "/index.html";
            }

            Path file = base.resolve(urlPath.substring(1)).normalize();
            // security: never serve anything outside the website folder
            if (!file.startsWith(base) || !Files.isRegularFile(file)) {
                respond(ex, 404, "text/html; charset=utf-8",
                        ("<h1>404 - Page not found</h1><p><a href=\"/\">Back to home</a></p>")
                                .getBytes(StandardCharsets.UTF_8));
                return;
            }

            String name = file.getFileName().toString();
            String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase() : "";
            String type = TYPES.getOrDefault(ext, "application/octet-stream");
            ex.getResponseHeaders().set("Cache-Control", "no-cache");
            respond(ex, 200, type, "HEAD".equals(method) ? new byte[0] : Files.readAllBytes(file));
        } finally {
            ex.close();
        }
    }

    private static void respond(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0) {
            try (OutputStream os = ex.getResponseBody()) {
                os.write(body);
            }
        }
    }
}
