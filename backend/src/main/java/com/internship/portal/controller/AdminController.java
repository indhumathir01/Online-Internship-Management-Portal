package com.internship.portal.controller;

import com.internship.portal.dao.InternshipDAO;
import com.internship.portal.dao.StatsDAO;
import com.internship.portal.dao.UserDAO;
import com.internship.portal.server.ApiException;
import com.internship.portal.server.ApiRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/** Admin-only actions: statistics, user management, moderation. */
public class AdminController {

    /** GET /api/admin/stats */
    public Object stats(ApiRequest r) throws Exception {
        return StatsDAO.adminStats();
    }

    /** GET /api/admin/users */
    public Object users(ApiRequest r) throws Exception {
        return UserDAO.listAll();
    }

    /** GET /api/admin/internships */
    public Object internships(ApiRequest r) throws Exception {
        return InternshipDAO.listAll();
    }

    /** PUT /api/admin/users/{id}/status   body: { "active": true|false } */
    public Object setActive(ApiRequest r) throws Exception {
        long id = r.pathLong("id");
        Map<String, Object> target = requireManageableUser(id, r);
        Object flag = r.body().get("active");
        if (flag == null) {
            throw new ApiException(400, "'active' (true/false) is required");
        }
        boolean active = flag instanceof Boolean b ? b : Boolean.parseBoolean(String.valueOf(flag));
        UserDAO.setActive(id, active);
        return message("User " + target.get("fullName") + (active ? " activated" : " deactivated"));
    }

    /** DELETE /api/admin/users/{id} */
    public Object deleteUser(ApiRequest r) throws Exception {
        long id = r.pathLong("id");
        Map<String, Object> target = requireManageableUser(id, r);
        UserDAO.delete(id);
        return message("User " + target.get("fullName") + " deleted");
    }

    private static Map<String, Object> requireManageableUser(long id, ApiRequest r) throws Exception {
        Map<String, Object> target = UserDAO.findById(id);
        if (target == null) {
            throw new ApiException(404, "User not found");
        }
        if ("ADMIN".equals(target.get("role")) || id == r.userId()) {
            throw new ApiException(400, "Admin accounts cannot be changed here");
        }
        return target;
    }

    private static Map<String, Object> message(String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("message", text);
        return m;
    }
}
