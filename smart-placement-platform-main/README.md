# Smart Student Placement & Recruitment Platform

A centralized platform that matches students to company-specific eligibility
criteria and tracks placement applications end-to-end — built with plain
**Java + JDBC + MySQL** on the backend and **HTML/CSS/JavaScript** on the
frontend. No frameworks, no build tools, no application server required.

---

## What it does

- **Students** register with their branch, CGPA, backlog count and skill set,
  browse open placement drives, and apply.
- **Eligibility matching**: every company defines a minimum CGPA, max backlog
  count, allowed branches and required skills. The platform automatically
  computes which registered students are eligible for each company
  (`GET /api/companies/eligible?companyId=`).
- **Recruitment tracking**: each application moves through a pipeline —
  `Applied → Shortlisted → Interview → Selected/Rejected` — visualized as a
  stage tracker on both the student and admin dashboards.
- **Placement analytics**: an admin overview shows total applications,
  selections, company-wise outcomes and branch-wise selection rates.

## Tech stack

| Layer     | Technology |
|-----------|------------|
| Backend   | Java 11+ (`com.sun.net.httpserver.HttpServer` — built into the JDK, no framework) |
| Data      | JDBC + MySQL 8 |
| Frontend  | Plain HTML / CSS / JavaScript (`fetch` calls to a REST API) |
| JSON      | Hand-written parser/writer (`Json.java`) — zero external dependencies |

The whole backend compiles with just `javac` and one third-party JAR
(the MySQL JDBC driver). There is no Maven/Gradle project to configure.

---

## Project structure

```
SmartPlacementPlatform/
├── sql/
│   └── schema.sql              # Tables + seed data (run this first)
├── src/com/placement/
│   ├── Main.java                # Starts the HTTP server on :8080
│   ├── db/DBConfig.java         # MySQL connection settings — EDIT THIS
│   ├── dao/                     # JDBC data-access classes
│   │   ├── StudentDAO.java
│   │   ├── CompanyDAO.java      # includes the eligibility-matching query
│   │   ├── SkillDAO.java
│   │   ├── DriveDAO.java
│   │   ├── ApplicationDAO.java
│   │   ├── AnalyticsDAO.java
│   │   └── AdminDAO.java
│   ├── handlers/                # REST endpoints (one per resource)
│   └── util/
│       ├── Json.java            # Dependency-free JSON parse/write
│       ├── HttpUtil.java        # Request/response helpers, CORS
│       └── PasswordUtil.java    # SHA-256 password hashing
├── web/                          # Static frontend, served by Main.java
│   ├── index.html                # Login / register
│   ├── student.html               # Student dashboard
│   ├── admin.html                  # Admin dashboard
│   ├── css/style.css
│   └── js/{api.js, login.js, student.js, admin.js}
└── lib/                          # Put mysql-connector-j-x.x.x.jar here
```

---

## Setup

### 1. Install prerequisites
- JDK 11 or newer
- MySQL Server 8.x (or MariaDB 10.x, which is wire-compatible)

### 2. Create the database
```bash
mysql -u root -p < sql/schema.sql
```
This creates the `placement_platform` database, all tables, and seed data:
- **Admin login** → username: `admin` / password: `admin123`
- **Sample student login** → email: `aisha@example.com` / password: `student123`
- 3 sample companies, 3 sample drives, 10 sample skills

### 3. Download the MySQL JDBC driver
Download `mysql-connector-j-8.x.x.jar` from
https://dev.mysql.com/downloads/connector/j/ and place it in the `lib/`
folder.

### 4. Configure the connection
Open `src/com/placement/db/DBConfig.java` and set your MySQL username/password:
```java
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_password";
```

### 5. Compile
From the project root:
```bash
find src -name "*.java" > sources.txt
javac -cp "lib/*" -d build @sources.txt
```

### 6. Run
```bash
java -cp "build:lib/*" com.placement.Main       # macOS/Linux
java -cp "build;lib/*" com.placement.Main       # Windows
```
You should see:
```
=====================================================
 Smart Student Placement & Recruitment Platform
 Server running at: http://localhost:8080
=====================================================
```

### 7. Open the app
Visit **http://localhost:8080** in your browser. Sign in as the demo
student or the admin, or register a new student account.

---

## REST API reference

| Method | Path | Description |
|--------|------|--------------|
| POST | `/api/auth/register` | Register a new student |
| POST | `/api/auth/login` | Login (`role: "student"` or `"admin"`) |
| GET  | `/api/students` / `?id=` | List / fetch students |
| PUT  | `/api/students?id=` | Update a student's skills |
| GET  | `/api/companies` / `?id=` | List / fetch companies |
| POST | `/api/companies` | Create a company (with eligibility rules) |
| GET  | `/api/companies/eligible?companyId=` | **Eligible-student matching** |
| GET  | `/api/skills` | List all skills |
| GET  | `/api/drives` / `?id=` | List / fetch placement drives |
| POST | `/api/drives` | Create a drive |
| PUT  | `/api/drives/{id}/status` | Update a drive's status |
| GET  | `/api/applications?studentId=` | A student's applications |
| GET  | `/api/applications?driveId=` | A drive's applicants |
| POST | `/api/applications` | Apply to a drive |
| PUT  | `/api/applications/{id}` | Update recruitment stage / remarks |
| GET  | `/api/analytics` | Overview + company-wise + branch-wise stats |

All endpoints return JSON. Errors return `{"error": "..."}` with a
4xx/5xx status code.

---

## Database schema (ER overview)

```
students ──< student_skills >── skills
companies ──< company_required_skills >── skills
companies ──< placement_drives ──< applications >── students
admins (separate login table)
```

- `students.branch`, `cgpa`, `backlogs` drive eligibility checks.
- `companies.allowed_branches` is a comma-separated list matched with
  MySQL's `FIND_IN_SET()`.
- `applications.stage` is an ENUM tracking the recruitment pipeline; the
  `(student_id, drive_id)` pair is unique so a student can't double-apply.

---

## Notes for evaluators / viva

- Passwords are stored as SHA-256 hashes (`PasswordUtil.java`), never plaintext.
- The eligibility-matching logic lives in `CompanyDAO.getEligibleStudents()` —
  a single parameterized JDBC query using `FIND_IN_SET`.
- No JSON library (Gson/Jackson) is used; `Json.java` is a small hand-written
  parser/writer, which keeps the project dependency-free apart from the
  MySQL driver.
- The frontend talks to the backend purely over `fetch()` calls in `api.js` —
  there is no server-side templating, so the same REST API could back a
  mobile app with no backend changes.
