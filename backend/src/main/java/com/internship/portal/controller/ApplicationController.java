package com.internship.portal.controller;

import com.internship.portal.dao.ApplicationDAO;
import com.internship.portal.dao.InternshipDAO;
import com.internship.portal.server.ApiException;
import com.internship.portal.server.ApiRequest;
import com.internship.portal.server.ApiResponse;
import com.internship.portal.util.Validate;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Students applying for internships and companies reviewing applicants. */
public class ApplicationController {

    private static final List<String> REVIEW_STATUSES = List.of("APPLIED", "SHORTLISTED", "ACCEPTED", "REJECTED");

    /** POST /api/applications   (student) */
    public Object apply(ApiRequest r) throws Exception {
        Integer internshipId = r.integer("internshipId", "Internship");
        if (internshipId == null) {
            throw new ApiException(400, "Internship is required");
        }
        String coverLetter = r.str("coverLetter");
        Validate.maxLength(coverLetter, 3000, "Cover letter");

        Map<String, Object> internship = InternshipDAO.findById(internshipId);
        if (internship == null) {
            throw new ApiException(404, "Internship not found");
        }
        boolean closed = !"OPEN".equals(internship.get("status"))
                || LocalDate.parse((String) internship.get("deadline")).isBefore(LocalDate.now());
        if (closed) {
            throw new ApiException(400, "Applications for this internship are closed");
        }

        Map<String, Object> existing = ApplicationDAO.findByInternshipAndStudent(internshipId, r.userId());
        try {
            if (existing == null) {
                ApplicationDAO.create(internshipId, r.userId(), coverLetter);
            } else if ("WITHDRAWN".equals(existing.get("status"))) {
                ApplicationDAO.reapply(((Number) existing.get("id")).longValue(), coverLetter);
            } else {
                throw new ApiException(409, "You have already applied for this internship");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ApiException(409, "You have already applied for this internship");
        }
        return ApiResponse.created(message("Application submitted successfully"));
    }

    /** GET /api/applications/my   (student) */
    public Object mine(ApiRequest r) throws Exception {
        return ApplicationDAO.listByStudent(r.userId());
    }

    /** DELETE /api/applications/{id}   (student withdraws own application) */
    public Object withdraw(ApiRequest r) throws Exception {
        Map<String, Object> app = ApplicationDAO.findWithOwner(r.pathLong("id"));
        if (app == null || ((Number) app.get("studentId")).longValue() != r.userId()) {
            throw new ApiException(404, "Application not found");
        }
        String status = (String) app.get("status");
        if (!status.equals("APPLIED") && !status.equals("SHORTLISTED")) {
            throw new ApiException(400, "This application can no longer be withdrawn");
        }
        ApplicationDAO.updateStatus(r.pathLong("id"), "WITHDRAWN");
        return message("Application withdrawn");
    }

    /** PUT /api/applications/{id}/status   (company that owns the internship) */
    public Object updateStatus(ApiRequest r) throws Exception {
        long id = r.pathLong("id");
        String status = r.required("status", "Status").toUpperCase();
        if (!REVIEW_STATUSES.contains(status)) {
            throw new ApiException(400, "Status must be one of " + REVIEW_STATUSES);
        }
        Map<String, Object> app = ApplicationDAO.findWithOwner(id);
        if (app == null) {
            throw new ApiException(404, "Application not found");
        }
        if (((Number) app.get("companyId")).longValue() != r.userId()) {
            throw new ApiException(403, "This application belongs to another company");
        }
        if ("WITHDRAWN".equals(app.get("status"))) {
            throw new ApiException(400, "The student has withdrawn this application");
        }
        ApplicationDAO.updateStatus(id, status);
        return message("Application marked as " + status.toLowerCase());
    }

    private static Map<String, Object> message(String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("message", text);
        return m;
    }
}
