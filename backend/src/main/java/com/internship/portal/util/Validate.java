package com.internship.portal.util;

import com.internship.portal.server.ApiException;
import java.util.regex.Pattern;

/** Small input-validation helpers. Each one throws a 400 error with a friendly message. */
public final class Validate {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\-\\s]{7,15}$");

    private Validate() {
    }

    public static void email(String email) {
        if (email.length() > 120 || !EMAIL.matcher(email).matches()) {
            throw new ApiException(400, "Please enter a valid email address");
        }
    }

    public static void password(String password) {
        if (password.length() < 6) {
            throw new ApiException(400, "Password must be at least 6 characters long");
        }
        if (password.length() > 100) {
            throw new ApiException(400, "Password is too long");
        }
    }

    public static void phone(String phone) {
        if (phone != null && !PHONE.matcher(phone).matches()) {
            throw new ApiException(400, "Phone number must contain 7-15 digits");
        }
    }

    public static void maxLength(String value, int max, String label) {
        if (value != null && value.length() > max) {
            throw new ApiException(400, label + " must be at most " + max + " characters");
        }
    }
}
