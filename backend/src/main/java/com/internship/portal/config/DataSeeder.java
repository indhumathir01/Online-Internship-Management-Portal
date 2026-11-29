package com.internship.portal.config;

import com.internship.portal.util.Passwords;
import java.sql.SQLException;

/** Makes sure there is always at least one admin account so you can log in the first time. */
public final class DataSeeder {

    public static final String ADMIN_EMAIL = "admin@portal.com";
    public static final String ADMIN_PASSWORD = "Admin@123";

    private DataSeeder() {
    }

    public static void ensureAdmin() throws SQLException {
        if (Database.query("SELECT id FROM users WHERE role = 'ADMIN' LIMIT 1").isEmpty()) {
            Database.update(
                    "INSERT INTO users (full_name, email, password_hash, role, is_active) VALUES (?, ?, ?, 'ADMIN', 1)",
                    "System Admin", ADMIN_EMAIL, Passwords.hash(ADMIN_PASSWORD));
            System.out.println("Created default admin account: " + ADMIN_EMAIL + " / " + ADMIN_PASSWORD);
        }
    }
}
