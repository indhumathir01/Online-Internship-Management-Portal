package com.internship.portal.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Reads settings from application.properties.
 * An environment variable (DB_URL, DB_USER, DB_PASSWORD, PORT, FRONTEND_DIR, ASSETS_DIR)
 * overrides the value in the file.
 */
public final class AppConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            System.err.println("Could not read application.properties: " + e.getMessage());
        }
    }

    private AppConfig() {
    }

    private static String get(String key, String envName, String fallback) {
        String env = System.getenv(envName);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String value = PROPS.getProperty(key);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    public static int serverPort() {
        try {
            return Integer.parseInt(get("server.port", "PORT", "8080"));
        } catch (NumberFormatException e) {
            return 8080;
        }
    }

    public static String dbUrl() {
        return get("db.url", "DB_URL",
                "jdbc:mysql://localhost:3306/internship_portal?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String dbUser() {
        return get("db.user", "DB_USER", "root");
    }

    public static String dbPassword() {
        // password may legitimately be empty, so read it without the blank check
        String env = System.getenv("DB_PASSWORD");
        if (env != null) {
            return env;
        }
        return PROPS.getProperty("db.password", "");
    }

    public static Path frontendDir() {
        return findDir("frontend", get("frontend.dir", "FRONTEND_DIR", null));
    }

    public static Path assetsDir() {
        return findDir("assets", get("assets.dir", "ASSETS_DIR", null));
    }

    /** Finds the website folders no matter where the program is started from. */
    private static Path findDir(String name, String configured) {
        if (configured != null) {
            return Paths.get(configured).toAbsolutePath().normalize();
        }
        String[] candidates = {name, "../" + name, "../../" + name};
        for (String c : candidates) {
            Path p = Paths.get(c).toAbsolutePath().normalize();
            if (Files.isDirectory(p)) {
                return p;
            }
        }
        return Paths.get(name).toAbsolutePath().normalize();
    }
}
