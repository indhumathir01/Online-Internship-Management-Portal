# 🎓 Online Internship Management Portal

A full-stack college mini project where **students** find and apply for internships, **companies** post internships and review applicants, and an **admin** manages the whole portal.

| Layer      | Technology                                   |
|------------|----------------------------------------------|
| Frontend   | HTML5, CSS3, JavaScript (no framework)       |
| Backend    | Java 17+ (built-in `HttpServer`, JDBC, REST) |
| Database   | MySQL 8                                      |
| Build tool | Maven (only to download the MySQL driver)    |

> The backend uses **no Spring and no extra libraries** except the MySQL JDBC driver, so every line of code is easy to read and explain in a viva.

---

## ✨ Features

**Student**
- Register / log in, edit profile (college, course, skills, resume link)
- Search internships by keyword, work mode (Remote / On-site / Hybrid) and location
- View details and apply with a cover letter
- Track application status (Applied → Shortlisted → Accepted / Rejected) and withdraw an application

**Company**
- Register / log in, edit company profile
- Post, edit, close and delete internships
- See all applicants for each internship, read their profile and cover letter
- Shortlist, accept or reject applicants

**Admin**
- Dashboard statistics (students, companies, internships, applications)
- Activate / deactivate / delete users
- Delete any inappropriate internship posting

**Security & quality**
- Passwords stored as salted **PBKDF2** hashes (never plain text)
- Token-based login sessions, **role-based access control** on every API
- All SQL uses `PreparedStatement` (prevents SQL injection); all output is HTML-escaped (prevents XSS)
- Input validation in both the browser and the server

---

## 📁 Project structure

```
Online-Internship-Management-Portal/
├── README.md
├── LICENSE
├── .gitignore
├── .vscode/                     VS Code run / debug settings
├── scripts/                     run.bat (Windows) and run.sh (Mac/Linux)
│
├── frontend/                    HTML + CSS + JavaScript
│   ├── index.html               home page
│   ├── login.html  register.html
│   ├── internships.html         browse, search, apply
│   ├── student-dashboard.html
│   ├── company-dashboard.html
│   ├── admin-dashboard.html
│   ├── css/style.css
│   └── js/                      common.js + one script per page
│
├── backend/                     Java + Maven
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.properties   <- DB settings
│       └── java/com/internship/portal/
│           ├── Main.java                      <- start here
│           ├── config/       AppConfig, Database (JDBC helper), DataSeeder
│           ├── server/       ApiRouter, ApiRequest, StaticHandler ...
│           ├── controller/   Auth, Profile, Internship, Application, Admin
│           ├── dao/          UserDAO, InternshipDAO, ApplicationDAO, StatsDAO
│           ├── model/        InternshipForm
│           └── util/         Json, Passwords, Sessions, Validate
│
├── database/
│   ├── schema.sql               creates database + 5 tables
│   ├── sample_data.sql          demo users, internships, applications
│   └── queries.sql              handy report queries
│
├── assets/images/logo.svg
└── documentation/
    ├── PROJECT_REPORT.md        abstract, design, testing (for your report)
    ├── API_DOCUMENTATION.md     every REST endpoint
    ├── ER_DIAGRAM.md            database diagram (Mermaid)
    ├── SETUP_GUIDE.md           detailed setup + troubleshooting
    └── TEST_CASES.md            manual test cases
```

---

## 🚀 How to run (5 steps)

### Prerequisites
Install these once:
1. **JDK 17 or newer** – <https://adoptium.net>  (check: `java -version`)
2. **Apache Maven 3.8+** – <https://maven.apache.org/download.cgi>  (check: `mvn -version`)
3. **MySQL Server 8** (+ MySQL Workbench optional) – <https://dev.mysql.com/downloads/>
4. **VS Code** with the **Extension Pack for Java** (`vscjava.vscode-java-pack`)

### Step 1 – Create the database
Open a terminal in the project folder and run (enter your MySQL root password when asked):

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```
*(or open both files in MySQL Workbench and press the ⚡ Execute button – `schema.sql` first)*

### Step 2 – Set your MySQL password
Open `backend/src/main/resources/application.properties` and change:

```properties
db.user=root
db.password=YOUR_MYSQL_PASSWORD
```

### Step 3 – Open the project in VS Code
`File → Open Folder…` → choose **Online-Internship-Management-Portal**.
Wait a few seconds while the Java extension downloads the MySQL driver.

### Step 4 – Start the server
Choose **one** way:

- **VS Code:** open `backend/src/main/java/com/internship/portal/Main.java` and click **▶ Run** above `main`, *or* press **F5** (configuration “Run Internship Portal”).
- **Terminal:**
  ```bash
  cd backend
  mvn compile exec:java
  ```
- **Double-click script:** `scripts/run.bat` (Windows) or `./scripts/run.sh` (Mac/Linux)

You should see:
```
Connected to MySQL: jdbc:mysql://localhost:3306/internship_portal ...
  Online Internship Management Portal is running
  Open in browser : http://localhost:8080
```

### Step 5 – Open the website
Go to **<http://localhost:8080>** in your browser. 🎉

The Java server serves both the website and the REST API, so no other web server is needed.

---

## 🔑 Demo accounts (from `sample_data.sql`)

| Role    | Email                  | Password       |
|---------|------------------------|----------------|
| Admin   | admin@portal.com       | `Admin@123`    |
| Company | hr@technova.com        | `Password@123` |
| Company | careers@greenleaf.com  | `Password@123` |
| Company | talent@finedge.com     | `Password@123` |
| Student | aarav@student.com      | `Password@123` |
| Student | priya@student.com      | `Password@123` |

The login page also has one-click buttons to fill these in.

> If you skip `sample_data.sql`, the server still creates the admin account (`admin@portal.com` / `Admin@123`) on first start.

---

## 🧭 Quick tour for your demo / viva

1. Log in as **student** → *Internships* → open one → **Apply**.
2. Log in as **company** (`hr@technova.com`) → *Applicants* tab → **Review** → **Shortlist / Accept**.
3. Back as the student → status badge changes in *My Applications*.
4. Log in as **admin** → see statistics, deactivate a user, delete a posting.

---

## 🌐 REST API at a glance

| Method | Endpoint                               | Who            |
|--------|----------------------------------------|----------------|
| POST   | `/api/auth/register`, `/api/auth/login`| Public         |
| GET    | `/api/internships`, `/api/internships/{id}` | Public    |
| POST/PUT/DELETE | `/api/internships[/{id}]`     | Company (owner) |
| GET    | `/api/internships/{id}/applications`   | Company (owner) |
| POST   | `/api/applications`                    | Student        |
| GET    | `/api/applications/my`                 | Student        |
| PUT    | `/api/applications/{id}/status`        | Company (owner) |
| GET    | `/api/admin/stats`, `/api/admin/users` | Admin          |

Full details: [`documentation/API_DOCUMENTATION.md`](documentation/API_DOCUMENTATION.md)

---

## 🛠 Troubleshooting

| Problem | Fix |
|---------|-----|
| `Could not connect to the MySQL database` | Start MySQL; check `db.user` / `db.password` in `application.properties`; make sure you ran `schema.sql` |
| `Access denied for user 'root'` | Wrong password in `application.properties` |
| `Port 8080 already in use` | Change `server.port` in `application.properties` **and** `BACKEND_URL` / the `8080` check at the top of `frontend/js/common.js` |
| `mvn` is not recognised | Install Maven and reopen the terminal (add it to PATH) |
| Page shows “Cannot reach the server” | The Java server is not running – start it (Step 4) |
| Sample logins fail | Re-run `database/sample_data.sql` after `schema.sql` |
| Using **Live Server** (port 5500) | Works too – the frontend automatically calls the backend on `localhost:8080` (keep the Java server running) |

More help: [`documentation/SETUP_GUIDE.md`](documentation/SETUP_GUIDE.md)

---

## 🔮 Future enhancements
- E-mail notifications on status change
- Resume file upload
- Pagination and sorting on listings
- JWT + HTTPS for production deployment
- Company ratings and student reviews

## 📄 License
Released under the MIT License – see [LICENSE](LICENSE). Made for educational use.
## Live Website

Online Internship Management Portal

https://indhumathir01.github.io/Online-Internship-Management-Portal/
