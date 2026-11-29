# Online Internship Management Portal – Project Report

## 1. Abstract
Finding internships is scattered across notice boards, e-mails and social media. The **Online Internship Management Portal** is a web application that brings students, companies and the administrator onto one platform. Students search and apply for internships and track their status; companies publish internships and shortlist applicants; the administrator monitors and moderates the system. The project uses HTML, CSS and JavaScript for the frontend, Java for the backend REST API and MySQL for storage.

## 2. Objectives
- Provide a single place to publish and discover internships.
- Automate the application and selection workflow.
- Give each type of user a role-specific dashboard.
- Store data securely and consistently in a relational database.

## 3. Scope
Three roles: **Student**, **Company**, **Admin**. Out of scope: payments, interviews scheduling, file uploads, e-mail notifications (listed as future work).

## 4. Technology stack
| Layer | Technology | Why |
|-------|-----------|-----|
| Frontend | HTML5, CSS3, JavaScript (Fetch API) | Simple, no build step |
| Backend | Java 17, `com.sun.net.httpserver`, JDBC | Easy to understand, no framework |
| Database | MySQL 8 (InnoDB) | Relational integrity, foreign keys |
| Build | Maven | Downloads the MySQL driver, runs the app |

## 5. System architecture
Three-tier architecture:
1. **Presentation tier** – static pages in `frontend/`, JavaScript calls the API.
2. **Application tier** – Java: Router → Controller → DAO.
3. **Data tier** – MySQL database `internship_portal`.

## 6. Modules
**Authentication** – registration, login, logout, session tokens, PBKDF2 password hashing.
**Student module** – profile, search/filter, apply, withdraw, status tracking.
**Company module** – profile, post/edit/delete internships, view applicants, shortlist/accept/reject.
**Admin module** – statistics, activate/deactivate/delete users, delete postings.

## 7. Database design
See [ER_DIAGRAM.md](ER_DIAGRAM.md). Tables: `users`, `student_profiles`, `company_profiles`, `internships`, `applications`.
Key constraints: unique e-mail, foreign keys with cascade delete, unique (internship, student) pair, ENUMs for roles and statuses.

## 8. Use cases
| Actor | Use cases |
|-------|-----------|
| Visitor | Browse internships, register, log in |
| Student | Edit profile, search, apply, withdraw, view status |
| Company | Edit profile, post/edit/close/delete internships, review applicants |
| Admin | View statistics, manage users, remove postings |

## 9. Application status flow
```
APPLIED --> SHORTLISTED --> ACCEPTED
   |             |
   |             +--> REJECTED
   +--> REJECTED
APPLIED / SHORTLISTED --> WITHDRAWN (by student)
```

## 10. Data flow (apply for an internship)
1. Student clicks *Submit application* → `POST /api/applications` with token.
2. Router verifies the token and that the role is STUDENT.
3. Controller checks that the internship exists, is open and not past deadline.
4. DAO inserts into `applications` (duplicate blocked by the UNIQUE key).
5. JSON response → browser shows a success message.

## 11. Security measures
- Salted PBKDF2-HMAC-SHA256 password hashes (65 536 iterations).
- Random 256-bit session tokens, expire after 8 hours.
- Role checks on every route; ownership checks for company actions.
- `PreparedStatement` everywhere (SQL-injection safe).
- Output escaping in the browser (XSS safe).
- Server-side validation of all input.

## 12. Testing
See [TEST_CASES.md](TEST_CASES.md) – 32 manual test cases covering authentication, access control, workflow and security.

## 13. Limitations
Sessions are kept in server memory (restart logs users out); no e-mail or file upload; the server uses plain HTTP (use HTTPS in production).

## 14. Future enhancements
E-mail notifications, resume upload, pagination, JWT with HTTPS, chat between company and student, analytics charts.

## 15. Conclusion
The portal demonstrates a complete full-stack workflow – from a responsive UI through a secured REST API to a normalised relational database – and meets the objective of simplifying internship management for students, companies and administrators.
