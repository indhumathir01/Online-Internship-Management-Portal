package com.internship.portal.dao;

import com.internship.portal.config.Database;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** All SQL that deals with users and their student/company profiles. */
public final class UserDAO {

    private UserDAO() {
    }

    public static Map<String, Object> findByEmail(String email) throws SQLException {
        return Database.queryOne(
                "SELECT id, full_name, email, password_hash, role, phone, is_active FROM users WHERE email = ?", email);
    }

    public static Map<String, Object> findById(long id) throws SQLException {
        return Database.queryOne(
                "SELECT id, full_name, email, role, phone, is_active FROM users WHERE id = ?", id);
    }

    /**
     * Creates the user AND the matching profile row inside one transaction,
     * so we never end up with a user that has no profile.
     */
    public static long register(String role, String fullName, String email, String passwordHash,
                                String phone, Map<String, Object> profile) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long id = Database.insert(c,
                        "INSERT INTO users (full_name, email, password_hash, role, phone) VALUES (?, ?, ?, ?, ?)",
                        fullName, email, passwordHash, role, phone);
                if ("STUDENT".equals(role)) {
                    Database.update(c,
                            "INSERT INTO student_profiles (user_id, college, course, year_of_study, skills) VALUES (?, ?, ?, ?, ?)",
                            id, profile.get("college"), profile.get("course"),
                            profile.get("yearOfStudy"), profile.get("skills"));
                } else {
                    Database.update(c,
                            "INSERT INTO company_profiles (user_id, company_name, industry, website, location) VALUES (?, ?, ?, ?, ?)",
                            id, profile.get("companyName"), profile.get("industry"),
                            profile.get("website"), profile.get("location"));
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ---------- profile ----------

    public static Map<String, Object> getProfile(long userId, String role) throws SQLException {
        if ("STUDENT".equals(role)) {
            return Database.queryOne(
                    "SELECT u.id, u.full_name, u.email, u.phone, u.role, sp.college, sp.course, "
                            + "sp.year_of_study, sp.skills, sp.resume_link, sp.about "
                            + "FROM users u LEFT JOIN student_profiles sp ON sp.user_id = u.id WHERE u.id = ?", userId);
        }
        if ("COMPANY".equals(role)) {
            return Database.queryOne(
                    "SELECT u.id, u.full_name, u.email, u.phone, u.role, cp.company_name, cp.industry, "
                            + "cp.website, cp.location, cp.description "
                            + "FROM users u LEFT JOIN company_profiles cp ON cp.user_id = u.id WHERE u.id = ?", userId);
        }
        return findById(userId);
    }

    public static void updateProfile(long userId, String role, String fullName, String phone,
                                     Map<String, Object> p) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                Database.update(c, "UPDATE users SET full_name = ?, phone = ? WHERE id = ?", fullName, phone, userId);
                if ("STUDENT".equals(role)) {
                    Database.update(c,
                            "UPDATE student_profiles SET college = ?, course = ?, year_of_study = ?, skills = ?, "
                                    + "resume_link = ?, about = ? WHERE user_id = ?",
                            p.get("college"), p.get("course"), p.get("yearOfStudy"), p.get("skills"),
                            p.get("resumeLink"), p.get("about"), userId);
                } else if ("COMPANY".equals(role)) {
                    Database.update(c,
                            "UPDATE company_profiles SET company_name = ?, industry = ?, website = ?, location = ?, "
                                    + "description = ? WHERE user_id = ?",
                            p.get("companyName"), p.get("industry"), p.get("website"), p.get("location"),
                            p.get("description"), userId);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ---------- admin ----------

    public static List<Map<String, Object>> listAll() throws SQLException {
        return Database.query(
                "SELECT u.id, u.full_name, u.email, u.role, u.phone, u.is_active, u.created_at, "
                        + "COALESCE(cp.company_name, sp.college) AS organization "
                        + "FROM users u "
                        + "LEFT JOIN student_profiles sp ON sp.user_id = u.id "
                        + "LEFT JOIN company_profiles cp ON cp.user_id = u.id "
                        + "ORDER BY u.created_at DESC, u.id DESC");
    }

    public static int setActive(long userId, boolean active) throws SQLException {
        return Database.update("UPDATE users SET is_active = ? WHERE id = ?", active ? 1 : 0, userId);
    }

    public static int delete(long userId) throws SQLException {
        // internships / applications / profiles are removed automatically (ON DELETE CASCADE)
        return Database.update("DELETE FROM users WHERE id = ?", userId);
    }
}
