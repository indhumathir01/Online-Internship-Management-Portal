package com.internship.portal;

import com.internship.portal.config.AppConfig;
import com.internship.portal.config.DataSeeder;
import com.internship.portal.config.Database;
import com.internship.portal.controller.AdminController;
import com.internship.portal.controller.ApplicationController;
import com.internship.portal.controller.AuthController;
import com.internship.portal.controller.InternshipController;
import com.internship.portal.controller.ProfileController;
import com.internship.portal.server.Access;
import com.internship.portal.server.ApiRouter;
import com.internship.portal.server.StaticHandler;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * Entry point.  Run this class (or "mvn compile exec:java") and open
 * http://localhost:8080 in your browser.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = AppConfig.serverPort();

        checkDatabase();
        DataSeeder.ensureAdmin();

        ApiRouter api = buildRoutes();
        Path frontend = AppConfig.frontendDir();
        Path assets = AppConfig.assetsDir();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", api);
        server.createContext("/", new StaticHandler(frontend, assets));
        server.setExecutor(Executors.newFixedThreadPool(16));
        server.start();

        System.out.println();
        System.out.println("=====================================================");
        System.out.println("  Online Internship Management Portal is running");
        System.out.println("  Open in browser : http://localhost:" + port);
        System.out.println("  Frontend folder : " + frontend
                + (Files.isDirectory(frontend) ? "" : "   <-- NOT FOUND!"));
        System.out.println("  Press Ctrl+C to stop");
        System.out.println("=====================================================");
    }

    /** All API endpoints in one place - easy to read for beginners. */
    private static ApiRouter buildRoutes() {
        AuthController auth = new AuthController();
        ProfileController profile = new ProfileController();
        InternshipController internships = new InternshipController();
        ApplicationController applications = new ApplicationController();
        AdminController admin = new AdminController();

        ApiRouter r = new ApiRouter();

        r.add("GET", "/api/health", Access.PUBLIC, req -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("status", "ok");
            return m;
        });

        // --- authentication ---
        r.add("POST", "/api/auth/register", Access.PUBLIC, auth::register);
        r.add("POST", "/api/auth/login", Access.PUBLIC, auth::login);
        r.add("POST", "/api/auth/logout", Access.ANY_USER, auth::logout);
        r.add("GET", "/api/auth/me", Access.ANY_USER, auth::me);

        // --- profile ---
        r.add("GET", "/api/profile", Access.ANY_USER, profile::get);
        r.add("PUT", "/api/profile", Access.ANY_USER, profile::update);

        // --- internships ---
        r.add("GET", "/api/internships", Access.PUBLIC, internships::list);
        r.add("GET", "/api/internships/{id}", Access.PUBLIC, internships::get);
        r.add("POST", "/api/internships", Access.COMPANY, internships::create);
        r.add("PUT", "/api/internships/{id}", Access.COMPANY, internships::update);
        r.add("DELETE", "/api/internships/{id}", Access.ANY_USER, internships::delete);
        r.add("GET", "/api/internships/{id}/applications", Access.COMPANY, internships::applicants);
        r.add("GET", "/api/company/internships", Access.COMPANY, internships::mine);

        // --- applications ---
        r.add("POST", "/api/applications", Access.STUDENT, applications::apply);
        r.add("GET", "/api/applications/my", Access.STUDENT, applications::mine);
        r.add("DELETE", "/api/applications/{id}", Access.STUDENT, applications::withdraw);
        r.add("PUT", "/api/applications/{id}/status", Access.COMPANY, applications::updateStatus);

        // --- admin ---
        r.add("GET", "/api/admin/stats", Access.ADMIN, admin::stats);
        r.add("GET", "/api/admin/users", Access.ADMIN, admin::users);
        r.add("PUT", "/api/admin/users/{id}/status", Access.ADMIN, admin::setActive);
        r.add("DELETE", "/api/admin/users/{id}", Access.ADMIN, admin::deleteUser);
        r.add("GET", "/api/admin/internships", Access.ADMIN, admin::internships);

        return r;
    }

    /** Stops with a helpful message if MySQL is not reachable. */
    private static void checkDatabase() {
        try (Connection c = Database.getConnection()) {
            System.out.println("Connected to MySQL: " + AppConfig.dbUrl()
                    + (c.isValid(3) ? "" : " (connection check failed)"));
        } catch (Exception e) {
            System.err.println();
            System.err.println("!! Could not connect to the MySQL database.");
            System.err.println("   Reason : " + e.getMessage());
            System.err.println("   Check  : 1) MySQL server is running");
            System.err.println("            2) You ran database/schema.sql (creates 'internship_portal')");
            System.err.println("            3) db.user / db.password in backend/src/main/resources/application.properties");
            System.err.println("               match your MySQL login");
            System.exit(1);
        }
    }
}
