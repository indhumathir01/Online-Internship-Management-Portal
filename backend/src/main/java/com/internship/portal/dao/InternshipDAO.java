package com.internship.portal.dao;

import com.internship.portal.config.Database;
import com.internship.portal.model.InternshipForm;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** All SQL that deals with internship postings. */
public final class InternshipDAO {

    private static final String BASE_SELECT =
            "SELECT i.id, i.company_id, i.title, i.description, i.location, i.work_mode, i.duration_months, "
                    + "i.stipend, i.skills_required, i.openings, i.deadline, i.status, i.created_at, "
                    + "cp.company_name, "
                    + "(SELECT COUNT(*) FROM applications a WHERE a.internship_id = i.id AND a.status <> 'WITHDRAWN') AS applicants "
                    + "FROM internships i JOIN company_profiles cp ON cp.user_id = i.company_id ";

    private InternshipDAO() {
    }

    /** Public search: only OPEN internships whose deadline has not passed. */
    public static List<Map<String, Object>> search(String text, String workMode, String location) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT)
                .append("WHERE i.status = 'OPEN' AND i.deadline >= CURDATE() ");
        List<Object> params = new ArrayList<>();
        if (text != null) {
            sql.append("AND (i.title LIKE ? OR i.skills_required LIKE ? OR cp.company_name LIKE ? OR i.description LIKE ?) ");
            String like = "%" + text + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (workMode != null) {
            sql.append("AND i.work_mode = ? ");
            params.add(workMode);
        }
        if (location != null) {
            sql.append("AND i.location LIKE ? ");
            params.add("%" + location + "%");
        }
        sql.append("ORDER BY i.created_at DESC, i.id DESC");
        return Database.query(sql.toString(), params.toArray());
    }

    public static Map<String, Object> findById(long id) throws SQLException {
        return Database.queryOne(BASE_SELECT + "WHERE i.id = ?", id);
    }

    public static List<Map<String, Object>> listByCompany(long companyId) throws SQLException {
        return Database.query(BASE_SELECT + "WHERE i.company_id = ? ORDER BY i.created_at DESC, i.id DESC", companyId);
    }

    public static List<Map<String, Object>> listAll() throws SQLException {
        return Database.query(BASE_SELECT + "ORDER BY i.created_at DESC, i.id DESC");
    }

    public static long create(long companyId, InternshipForm f) throws SQLException {
        return Database.insert(
                "INSERT INTO internships (company_id, title, description, location, work_mode, duration_months, "
                        + "stipend, skills_required, openings, deadline, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                companyId, f.title, f.description, f.location, f.workMode, f.durationMonths,
                f.stipend, f.skillsRequired, f.openings, Date.valueOf(f.deadline), f.status);
    }

    public static int update(long id, InternshipForm f) throws SQLException {
        return Database.update(
                "UPDATE internships SET title = ?, description = ?, location = ?, work_mode = ?, duration_months = ?, "
                        + "stipend = ?, skills_required = ?, openings = ?, deadline = ?, status = ? WHERE id = ?",
                f.title, f.description, f.location, f.workMode, f.durationMonths,
                f.stipend, f.skillsRequired, f.openings, Date.valueOf(f.deadline), f.status, id);
    }

    public static int delete(long id) throws SQLException {
        return Database.update("DELETE FROM internships WHERE id = ?", id);
    }
}
