package com.internship.portal.controller;

import com.internship.portal.dao.ApplicationDAO;
import com.internship.portal.dao.InternshipDAO;
import com.internship.portal.model.InternshipForm;
import com.internship.portal.server.ApiException;
import com.internship.portal.server.ApiRequest;
import com.internship.portal.server.ApiResponse;
import com.internship.portal.util.Validate;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Browsing, posting, editing and deleting internships. */
public class InternshipController {

    /** GET /api/internships?search=&workMode=&location=   (public) */
    public Object list(ApiRequest r) throws Exception {
        String mode = r.queryParam("workMode");
        return InternshipDAO.search(r.queryParam("search"), mode, r.queryParam("location"));
    }

    /** GET /api/internships/{id}   (public) */
    public Object get(ApiRequest r) throws Exception {
        Map<String, Object> internship = InternshipDAO.findById(r.pathLong("id"));
        if (internship == null) {
            throw new ApiException(404, "Internship not found");
        }
        return internship;
    }

    /** GET /api/company/internships   (company: my own postings) */
    public Object mine(ApiRequest r) throws Exception {
        return InternshipDAO.listByCompany(r.userId());
    }

    /** POST /api/internships   (company) */
    public Object create(ApiRequest r) throws Exception {
        InternshipForm form = readForm(r, true);
        long id = InternshipDAO.create(r.userId(), form);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Internship posted successfully");
        res.put("id", id);
        return ApiResponse.created(res);
    }

    /** PUT /api/internships/{id}   (company, owner only) */
    public Object update(ApiRequest r) throws Exception {
        long id = r.pathLong("id");
        requireOwner(id, r.userId());
        InternshipDAO.update(id, readForm(r, false));
        return message("Internship updated successfully");
    }

    /** DELETE /api/internships/{id}   (owner company or admin) */
    public Object delete(ApiRequest r) throws Exception {
        long id = r.pathLong("id");
        if ("ADMIN".equals(r.role())) {
            if (InternshipDAO.findById(id) == null) {
                throw new ApiException(404, "Internship not found");
            }
        } else if ("COMPANY".equals(r.role())) {
            requireOwner(id, r.userId());
        } else {
            throw new ApiException(403, "You do not have permission to do this");
        }
        InternshipDAO.delete(id);
        return message("Internship deleted");
    }

    /** GET /api/internships/{id}/applications   (company, owner only) */
    public Object applicants(ApiRequest r) throws Exception {
        long id = r.pathLong("id");
        requireOwner(id, r.userId());
        return ApplicationDAO.listByInternship(id);
    }

    // ---------- helpers ----------

    private static Map<String, Object> requireOwner(long internshipId, long userId) throws Exception {
        Map<String, Object> internship = InternshipDAO.findById(internshipId);
        if (internship == null) {
            throw new ApiException(404, "Internship not found");
        }
        if (((Number) internship.get("companyId")).longValue() != userId) {
            throw new ApiException(403, "This internship belongs to another company");
        }
        return internship;
    }

    private static InternshipForm readForm(ApiRequest r, boolean isNew) {
        InternshipForm f = new InternshipForm();

        f.title = r.required("title", "Title");
        f.description = r.required("description", "Description");
        f.location = r.required("location", "Location");
        Validate.maxLength(f.title, 150, "Title");
        Validate.maxLength(f.description, 5000, "Description");
        Validate.maxLength(f.location, 100, "Location");

        String mode = r.required("workMode", "Work mode");
        switch (mode.toLowerCase()) {
            case "remote" -> f.workMode = "Remote";
            case "on-site", "onsite" -> f.workMode = "On-site";
            case "hybrid" -> f.workMode = "Hybrid";
            default -> throw new ApiException(400, "Work mode must be Remote, On-site or Hybrid");
        }

        Integer duration = r.integer("durationMonths", "Duration");
        if (duration == null || duration < 1 || duration > 24) {
            throw new ApiException(400, "Duration must be between 1 and 24 months");
        }
        f.durationMonths = duration;

        Double stipend = r.decimal("stipend", "Stipend");
        f.stipend = stipend == null ? 0 : stipend;
        if (f.stipend < 0 || f.stipend > 10_000_000) {
            throw new ApiException(400, "Stipend must be 0 or more");
        }

        Integer openings = r.integer("openings", "Openings");
        f.openings = openings == null ? 1 : openings;
        if (f.openings < 1 || f.openings > 1000) {
            throw new ApiException(400, "Openings must be at least 1");
        }

        try {
            f.deadline = LocalDate.parse(r.required("deadline", "Application deadline"));
        } catch (DateTimeParseException e) {
            throw new ApiException(400, "Deadline must be a valid date (yyyy-mm-dd)");
        }
        if (isNew && f.deadline.isBefore(LocalDate.now())) {
            throw new ApiException(400, "Deadline cannot be in the past");
        }

        f.skillsRequired = r.str("skillsRequired");
        Validate.maxLength(f.skillsRequired, 255, "Skills");

        String status = r.str("status");
        if (status != null) {
            status = status.toUpperCase();
            if (!status.equals("OPEN") && !status.equals("CLOSED")) {
                throw new ApiException(400, "Status must be OPEN or CLOSED");
            }
            f.status = status;
        }
        return f;
    }

    private static Map<String, Object> message(String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("message", text);
        return m;
    }
}
