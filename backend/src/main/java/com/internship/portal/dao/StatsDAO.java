package com.internship.portal.dao;

import com.internship.portal.config.Database;
import java.sql.SQLException;
import java.util.Map;

/** Numbers shown on the admin dashboard. */
public final class StatsDAO {

    private StatsDAO() {
    }

    public static Map<String, Object> adminStats() throws SQLException {
        return Database.queryOne(
                "SELECT "
                        + "(SELECT COUNT(*) FROM users WHERE role = 'STUDENT') AS students, "
                        + "(SELECT COUNT(*) FROM users WHERE role = 'COMPANY') AS companies, "
                        + "(SELECT COUNT(*) FROM internships) AS internships, "
                        + "(SELECT COUNT(*) FROM internships WHERE status = 'OPEN' AND deadline >= CURDATE()) AS open_internships, "
                        + "(SELECT COUNT(*) FROM applications WHERE status <> 'WITHDRAWN') AS applications, "
                        + "(SELECT COUNT(*) FROM applications WHERE status = 'ACCEPTED') AS accepted");
    }
}
