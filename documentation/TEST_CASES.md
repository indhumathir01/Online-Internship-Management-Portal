# Manual Test Cases

Load `schema.sql` and `sample_data.sql` first. Demo password: `Password@123` (admin: `Admin@123`).

| ID | Module | Steps | Expected result |
|----|--------|-------|-----------------|
| T01 | Register | Register a student with valid data | Redirected to login with success message |
| T02 | Register | Register again with the same email | Error "An account with this email already exists" |
| T03 | Register | Password shorter than 6 characters | Error shown, no account created |
| T04 | Register | Passwords do not match | Error "Passwords do not match" |
| T05 | Login | Correct student credentials | Student dashboard opens |
| T06 | Login | Wrong password | Error "Invalid email or password" |
| T07 | Login | Deactivated user logs in | Error "Your account has been deactivated" |
| T08 | Access | Open `company-dashboard.html` while logged in as student | Redirected to student dashboard |
| T09 | Access | Open any dashboard while logged out | Redirected to login |
| T10 | Browse | Search "Java" | Only matching internships listed |
| T11 | Browse | Filter work mode = Remote | Only Remote internships |
| T12 | Browse | Closed internship (`Digital Marketing Intern`) | Not in the list |
| T13 | Apply | Student applies to an internship | Success toast; appears in My Applications as *Applied* |
| T14 | Apply | Apply to the same internship again | Error "already applied" |
| T15 | Apply | Company user opens an internship | Message "Only student accounts can apply" |
| T16 | Apply | Visitor (not logged in) opens an internship | "Log in to apply" button |
| T17 | Withdraw | Student withdraws an *Applied* application | Status becomes *Withdrawn* |
| T18 | Post | Company posts an internship with past deadline | Error "Deadline cannot be in the past" |
| T19 | Post | Company posts a valid internship | Appears in My Internships and in public list |
| T20 | Edit | Company sets status to Closed | Disappears from public list |
| T21 | Review | Company opens Applicants → Review → Shortlist | Student sees *Shortlisted* |
| T22 | Review | Company accepts / rejects | Student sees *Accepted* / *Rejected* |
| T23 | Security | Company A calls `PUT /api/internships/{id}` of company B (curl) | 403 |
| T24 | Security | Student calls `GET /api/admin/users` | 403 |
| T25 | Security | Call a protected API without a token | 401 |
| T26 | Admin | Dashboard shows statistics | Counts match the database |
| T27 | Admin | Deactivate a student | Student cannot log in |
| T28 | Admin | Delete a company | Its internships and applications are removed |
| T29 | Admin | Try to delete admin via API | 400 |
| T30 | Profile | Student edits skills and saves | Saved; visible to companies when reviewing |
| T31 | XSS | Register with name `<script>alert(1)</script>` | Shown as text, no script runs |
| T32 | Logout | Click Logout | Token removed; dashboards redirect to login |
