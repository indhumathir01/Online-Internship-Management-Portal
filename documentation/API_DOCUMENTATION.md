# REST API Documentation

Base URL: `http://localhost:8080`
All request and response bodies are JSON. Errors look like `{ "error": "message" }`.

**Authentication:** after login, send the token on every protected request:
`Authorization: Bearer <token>`

| Status | Meaning |
|--------|---------|
| 200 / 201 | Success / created |
| 400 | Validation error |
| 401 | Not logged in or session expired |
| 403 | Logged in but not allowed |
| 404 | Not found |
| 409 | Conflict (duplicate email, already applied) |
| 500 | Server error (see backend console) |

---

## Authentication

| Method | Path | Access | Body |
|--------|------|--------|------|
| POST | `/api/auth/register` | Public | see below |
| POST | `/api/auth/login` | Public | `{ "email", "password" }` |
| POST | `/api/auth/logout` | Any user | – |
| GET | `/api/auth/me` | Any user | – |

**Register (student):**
```json
{ "role": "STUDENT", "fullName": "Aarav Sharma", "email": "a@x.com", "password": "secret1",
  "phone": "9876543210", "college": "NIT", "course": "B.Tech CSE", "yearOfStudy": 3, "skills": "Java, SQL" }
```
**Register (company):**
```json
{ "role": "COMPANY", "fullName": "Neha Kapoor", "email": "hr@x.com", "password": "secret1",
  "companyName": "TechNova", "industry": "IT", "location": "Bengaluru", "website": "https://x.com" }
```
**Login response:**
```json
{ "token": "9f2c...", "user": { "id": 5, "fullName": "Aarav Sharma", "email": "a@x.com", "role": "STUDENT" } }
```

## Profile

| Method | Path | Access | Notes |
|--------|------|--------|-------|
| GET | `/api/profile` | Any user | Returns profile fields for the user's role |
| PUT | `/api/profile` | Any user | Student: `fullName, phone, college, course, yearOfStudy, skills, resumeLink, about`. Company: `fullName, phone, companyName, industry, website, location, description` |

## Internships

| Method | Path | Access | Notes |
|--------|------|--------|-------|
| GET | `/api/internships?search=&workMode=&location=` | Public | Open internships with a future deadline |
| GET | `/api/internships/{id}` | Public | One internship |
| POST | `/api/internships` | Company | Create |
| PUT | `/api/internships/{id}` | Company (owner) | Update, may include `status` OPEN/CLOSED |
| DELETE | `/api/internships/{id}` | Company (owner) or Admin | Also removes its applications |
| GET | `/api/company/internships` | Company | Own postings with applicant counts |
| GET | `/api/internships/{id}/applications` | Company (owner) | Applicants (withdrawn ones hidden) |

**Create / update body:**
```json
{ "title": "Java Intern", "description": "...", "location": "Pune", "workMode": "Hybrid",
  "durationMonths": 3, "stipend": 15000, "openings": 2, "deadline": "2026-12-31",
  "skillsRequired": "Java, SQL" }
```

## Applications

| Method | Path | Access | Notes |
|--------|------|--------|-------|
| POST | `/api/applications` | Student | `{ "internshipId": 1, "coverLetter": "..." }` |
| GET | `/api/applications/my` | Student | Own applications |
| DELETE | `/api/applications/{id}` | Student (owner) | Withdraws (only while APPLIED / SHORTLISTED) |
| PUT | `/api/applications/{id}/status` | Company (owner) | `{ "status": "SHORTLISTED" }` – APPLIED, SHORTLISTED, ACCEPTED or REJECTED |

## Admin

| Method | Path | Notes |
|--------|------|-------|
| GET | `/api/admin/stats` | Counts for the dashboard |
| GET | `/api/admin/users` | All users |
| PUT | `/api/admin/users/{id}/status` | `{ "active": true }` |
| DELETE | `/api/admin/users/{id}` | Admin accounts cannot be removed |
| GET | `/api/admin/internships` | All internships |

## Utility
`GET /api/health` → `{ "status": "ok" }`

## Quick test with curl
```bash
curl http://localhost:8080/api/internships
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
     -d '{"email":"aarav@student.com","password":"Password@123"}'
```
