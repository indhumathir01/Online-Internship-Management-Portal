package com.internship.portal.model;

import java.time.LocalDate;

/** The data a company enters when posting or editing an internship. */
public class InternshipForm {

    public String title;
    public String description;
    public String location;
    public String workMode;        // Remote | On-site | Hybrid
    public int durationMonths;
    public double stipend;         // per month, 0 = unpaid
    public int openings;
    public LocalDate deadline;
    public String skillsRequired;
    public String status = "OPEN"; // OPEN | CLOSED
}
