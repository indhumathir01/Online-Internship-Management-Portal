# Detailed Setup Guide

## 1. Install the software

| Tool | Version | Check |
|------|---------|-------|
| JDK | 17 or newer | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| MySQL Server | 8.x | `mysql --version` |
| VS Code + *Extension Pack for Java* | latest | – |

On Windows, make sure `JAVA_HOME` points to the JDK folder and that Maven's `bin` folder is on `PATH`. Open a **new** terminal after changing them.

## 2. Create the database

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```
Verify:
```sql
USE internship_portal;
SHOW TABLES;                 -- 5 tables
SELECT COUNT(*) FROM users;  -- 8 users
```
`schema.sql` drops and re-creates the tables, so running it again resets everything.

## 3. Configure the connection

Edit `backend/src/main/resources/application.properties`:

```properties
server.port=8080
db.url=jdbc:mysql://localhost:3306/internship_portal?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_PASSWORD
```
Alternatively set environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, `PORT` (they override the file).

## 4. Start the application

- VS Code: open the folder, open `Main.java`, press **Run**; or use the existing Run/Debug entry "Run Internship Portal".
- Terminal: `cd backend` then `mvn compile exec:java`
- Runnable jar: `cd backend && mvn clean package && java -jar target/internship-portal.jar` (start it from the `backend` folder so the `frontend` folder is found; otherwise set `FRONTEND_DIR` and `ASSETS_DIR`).

Open <http://localhost:8080>.

## 5. Using VS Code Live Server (optional)
Install *Live Server*, right-click `frontend/index.html` → *Open with Live Server*. Keep the Java backend running; the pages detect they are not on port 8080 and call `http://localhost:8080` for data.

## 6. How the pieces fit together

```
Browser (HTML/CSS/JS)  --fetch JSON-->  Java HttpServer  --JDBC-->  MySQL
        ^                                    |
        +---- static files (frontend/) ------+
```
- `Main.java` registers every API route and starts the server.
- `ApiRouter` matches the URL, checks the user's role, runs the controller method.
- Controllers validate input and call DAO classes.
- DAO classes contain all SQL (always `PreparedStatement`).

## 7. Common errors

| Message | Cause / fix |
|---------|-------------|
| `Communications link failure` | MySQL is not running |
| `Access denied for user` | Wrong `db.user` / `db.password` |
| `Unknown database 'internship_portal'` | `schema.sql` not executed |
| `Address already in use` | Another program uses port 8080; change `server.port` and the port in `frontend/js/common.js` |
| `Unsupported class file major version` | JDK older than 17 |
| Blank page / 404 for CSS | Start the server from the project (the `frontend` folder must be next to `backend`) |
| Cannot log in with sample accounts | Run `sample_data.sql` after `schema.sql` |

## 8. Uploading to GitHub
```bash
git init
git add .
git commit -m "Initial commit: Online Internship Management Portal"
git branch -M main
git remote add origin https://github.com/<your-username>/Online-Internship-Management-Portal.git
git push -u origin main
```
Before pushing, replace the database password in `application.properties` with a placeholder if your repository is public.
