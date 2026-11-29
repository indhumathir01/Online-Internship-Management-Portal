package com.internship.portal.controller;

import com.internship.portal.config.Database;
import com.internship.portal.dao.UserDAO;
import com.internship.portal.server.ApiException;
import com.internship.portal.server.ApiRequest;
import com.internship.portal.server.ApiResponse;
import com.internship.portal.util.Passwords;
import com.internship.portal.util.Sessions;
import com.internship.portal.util.Validate;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Register, login, logout and "who am I". */
public class AuthController {

    /** POST /api/auth/register */
    public Object register(ApiRequest r) throws Exception {
        String role = r.required("role", "Role").toUpperCase();
        if (!role.equals("STUDENT") && !role.equals("COMPANY")) {
            throw new ApiException(400, "Role must be STUDENT or COMPANY");
        }
        String fullName = r.required("fullName", "Full name");
        String email = r.required("email", "Email").toLowerCase();
        String password = r.rawString("password");
        if (password == null || password.isEmpty()) {
            throw new ApiException(400, "Password is required");
        }
        String phone = r.str("phone");

        Validate.maxLength(fullName, 100, "Full name");
        Validate.email(email);
        Validate.password(password);
        Validate.phone(phone);

        Map<String, Object> profile = new HashMap<>();
        if (role.equals("STUDENT")) {
            profile.put("college", r.required("college", "College / University"));
            profile.put("course", r.str("course"));
            Integer year = r.integer("yearOfStudy", "Year of study");
            if (year != null && (year < 1 || year > 6)) {
                throw new ApiException(400, "Year of study must be between 1 and 6");
            }
            profile.put("yearOfStudy", year);
            profile.put("skills", r.str("skills"));
        } else {
            profile.put("companyName", r.required("companyName", "Company name"));
            profile.put("industry", r.str("industry"));
            profile.put("website", r.str("website"));
            profile.put("location", r.str("location"));
        }

        if (UserDAO.findByEmail(email) != null) {
            throw new ApiException(409, "An account with this email already exists");
        }
        try {
            UserDAO.register(role, fullName, email, Passwords.hash(password), phone, profile);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ApiException(409, "An account with this email already exists");
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Registration successful! You can now log in.");
        return ApiResponse.created(res);
    }

    /** POST /api/auth/login */
    public Object login(ApiRequest r) throws Exception {
        String email = r.required("email", "Email").toLowerCase();
        String password = r.rawString("password");
        Map<String, Object> user = UserDAO.findByEmail(email);

        if (user == null || !Passwords.verify(password, (String) user.get("passwordHash"))) {
            throw new ApiException(401, "Invalid email or password");
        }
        if (!Database.bool(user.get("isActive"))) {
            throw new ApiException(403, "Your account has been deactivated. Please contact the admin.");
        }

        String token = Sessions.create(Database.toLong(user.get("id")));
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("token", token);
        res.put("user", publicUser(user));
        return res;
    }

    /** POST /api/auth/logout */
    public Object logout(ApiRequest r) {
        Sessions.remove(r.bearerToken());
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Logged out");
        return res;
    }

    /** GET /api/auth/me */
    public Object me(ApiRequest r) {
        return publicUser(r.user());
    }

    /** Only the fields the browser is allowed to see (never the password hash). */
    private static Map<String, Object> publicUser(Map<String, Object> u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.get("id"));
        m.put("fullName", u.get("fullName"));
        m.put("email", u.get("email"));
        m.put("role", u.get("role"));
        return m;
    }
}
