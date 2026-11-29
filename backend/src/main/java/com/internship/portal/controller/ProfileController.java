package com.internship.portal.controller;

import com.internship.portal.dao.UserDAO;
import com.internship.portal.server.ApiException;
import com.internship.portal.server.ApiRequest;
import com.internship.portal.util.Validate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** View and edit the logged-in user's own profile. */
public class ProfileController {

    /** GET /api/profile */
    public Object get(ApiRequest r) throws Exception {
        return UserDAO.getProfile(r.userId(), r.role());
    }

    /** PUT /api/profile */
    public Object update(ApiRequest r) throws Exception {
        String role = r.role();
        String fullName = r.required("fullName", "Full name");
        String phone = r.str("phone");
        Validate.maxLength(fullName, 100, "Full name");
        Validate.phone(phone);

        Map<String, Object> p = new HashMap<>();
        if ("STUDENT".equals(role)) {
            p.put("college", r.required("college", "College / University"));
            p.put("course", r.str("course"));
            Integer year = r.integer("yearOfStudy", "Year of study");
            if (year != null && (year < 1 || year > 6)) {
                throw new ApiException(400, "Year of study must be between 1 and 6");
            }
            p.put("yearOfStudy", year);
            p.put("skills", r.str("skills"));
            p.put("resumeLink", r.str("resumeLink"));
            p.put("about", r.str("about"));
            Validate.maxLength((String) p.get("skills"), 255, "Skills");
            Validate.maxLength((String) p.get("resumeLink"), 255, "Resume link");
        } else if ("COMPANY".equals(role)) {
            p.put("companyName", r.required("companyName", "Company name"));
            p.put("industry", r.str("industry"));
            p.put("website", r.str("website"));
            p.put("location", r.str("location"));
            p.put("description", r.str("description"));
            Validate.maxLength((String) p.get("website"), 150, "Website");
        }

        UserDAO.updateProfile(r.userId(), role, fullName, phone, p);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Profile updated successfully");
        res.put("fullName", fullName);
        return res;
    }
}
