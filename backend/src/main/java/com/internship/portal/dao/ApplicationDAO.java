package com.internship.portal.dao;

import com.internship.portal.config.Database;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** All SQL that deals with student applications. */
public final class ApplicationDAO {

    private ApplicationDAO() {
    }

    public static Map<String, Object> findByInternshipAndStudent(long internshipId, long studentId) throws SQLException {
        return Database.queryOne(
                "SELECT id, status FROM applications WHERE internship_id = ? AND student_id = ?",
                internshipId, studentId);
    }

    public static long create(long internshipId, long studentId, String coverLetter) throws SQLException {
        return Database.insert(
                "INSERT INTO applications (internship_id, student_id, cover_letter, status) VALUES (?, ?, ?, 'APPLIED')",
                internshipId, studentId, coverLetter);
    }

    /** A student who withdrew may apply again: we simply re-activate the old row. */
    public static void reapply(long applicationId, String coverLetter) throws SQLException {
        Database.update("UPDATE applications SET status = 'APPLIED', cover_letter = ?, applied_at = NOW() WHERE id = ?",
                coverLetter, applicationId);
    }

    public static List<Map<String, Object>> listByStudent(long studentId) throws SQLException {
        return Database.query(
                "SELECT a.id, a.internship_id, a.cover_letter, a.status, a.applied_at, "
                        + "i.title, i.location, i.work_mode, i.stipend, cp.company_name "
                        + "FROM applications a "
                        + "JOIN internships i ON i.id = a.internship_id "
                        + "JOIN company_profiles cp ON cp.user_id = i.company_id "
                        + "WHERE a.student_id = ? ORDER BY a.applied_at DESC, a.id DESC", studentId);
    }

    public static List<Map<String, Object>> listByInternship(long internshipId) throws SQLException {
        return Database.query(
                "SELECT a.id, a.student_id, a.cover_letter, a.status, a.applied_at, "
                        + "u.full_name, u.email, u.phone, sp.college, sp.course, sp.year_of_study, sp.skills, sp.resume_link "
                        + "FROM applications a "
                        + "JOIN users u ON u.id = a.student_id "
                        + "LEFT JOIN student_profiles sp ON sp.user_id = u.id "
                        + "WHERE a.internship_id = ? AND a.status <> 'WITHDRAWN' "
                        + "ORDER BY a.applied_at DESC, a.id DESC", internshipId);
    }

    /** Application together with the id of the company that owns the internship. */
    public static Map<String, Object> findWithOwner(long applicationId) throws SQLException {
        return Database.queryOne(
                "SELECT a.id, a.student_id, a.status, i.company_id "
                        + "FROM applications a JOIN internships i ON i.id = a.internship_id WHERE a.id = ?",
                applicationId);
    }

    public static int updateStatus(long applicationId, String status) throws SQLException {
        return Database.update("UPDATE applications SET status = ? WHERE id = ?", status, applicationId);
    }
}
