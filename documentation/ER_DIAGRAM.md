# Entity-Relationship Diagram

GitHub and VS Code (with a Mermaid preview extension) render this diagram automatically.

```mermaid
erDiagram
    USERS ||--o| STUDENT_PROFILES : "has (role = STUDENT)"
    USERS ||--o| COMPANY_PROFILES : "has (role = COMPANY)"
    USERS ||--o{ INTERNSHIPS : "posts (company)"
    USERS ||--o{ APPLICATIONS : "submits (student)"
    INTERNSHIPS ||--o{ APPLICATIONS : "receives"

    USERS {
        int id PK
        varchar full_name
        varchar email UK
        varchar password_hash
        enum role "STUDENT, COMPANY, ADMIN"
        varchar phone
        tinyint is_active
        timestamp created_at
    }
    STUDENT_PROFILES {
        int user_id PK, FK
        varchar college
        varchar course
        tinyint year_of_study
        varchar skills
        varchar resume_link
        text about
    }
    COMPANY_PROFILES {
        int user_id PK, FK
        varchar company_name
        varchar industry
        varchar website
        varchar location
        text description
    }
    INTERNSHIPS {
        int id PK
        int company_id FK
        varchar title
        text description
        varchar location
        enum work_mode "Remote, On-site, Hybrid"
        tinyint duration_months
        decimal stipend
        varchar skills_required
        int openings
        date deadline
        enum status "OPEN, CLOSED"
        timestamp created_at
    }
    APPLICATIONS {
        int id PK
        int internship_id FK
        int student_id FK
        text cover_letter
        enum status "APPLIED, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN"
        timestamp applied_at
        timestamp updated_at
    }
```

## Notes
- `student_profiles` and `company_profiles` share the primary key of `users` (one-to-one).
- `UNIQUE (internship_id, student_id)` on `applications` stops a student applying twice.
- All foreign keys use `ON DELETE CASCADE`: deleting a company removes its internships and their applications; deleting a student removes their applications.
- The tables are in Third Normal Form: profile data is separated from login data, and company names are not repeated in each internship row.
