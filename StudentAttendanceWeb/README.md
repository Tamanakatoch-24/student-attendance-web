# Student Attendance & Performance Management System — Web Edition

A full-stack web app: **HTML/CSS frontend** (Thymeleaf templates) +
**Java backend** (Spring Boot, JDBC) + **MySQL**.

This is the same feature set as the console version, now with a browser
based interface, faculty login, and page-based navigation.

---

## 1. Tech Stack

- **Backend:** Java 17+, Spring Boot 3, Spring MVC, Spring JDBC (`JdbcTemplate`)
- **Frontend:** HTML + CSS, rendered server-side with Thymeleaf (no separate
  JS framework needed — the backend renders complete HTML pages)
- **Database:** MySQL

---

## 2. Project Structure

```
StudentAttendanceWeb/
├── pom.xml                          -> Maven build file (dependencies)
├── sql/schema.sql                   -> Run this first to create the DB
├── src/main/java/com/attendance/
│   ├── StudentAttendanceWebApplication.java   -> Spring Boot entry point
│   ├── model/          -> Student, AttendanceRecord, MarksRecord
│   ├── dao/             -> StudentDao, AttendanceDao, MarksDao, FacultyDao (JDBC)
│   ├── controller/       -> AuthController, DashboardController,
│   │                        StudentController, AttendanceController,
│   │                        MarksController, ReportController
│   ├── config/           -> AuthInterceptor, WebConfig (login protection)
│   └── exception/        -> InvalidDataException
└── src/main/resources/
    ├── application.properties        -> DB connection settings
    ├── templates/                    -> HTML pages (Thymeleaf)
    └── static/css/style.css          -> All styling
```

---

## 3. Setup Steps

### Step 1 — Create the database
Open a terminal and log in to MySQL:
```
mysql -u root -p
```
Then run the schema (adjust the path to wherever you extracted this project):
```sql
SOURCE C:/path/to/StudentAttendanceWeb/sql/schema.sql;
```
This creates the database, all four tables, and a default login
(`admin` / `admin123`).

> If you already have the `attendance_system` database from the console
> version of this project, you can reuse it as-is — just make sure the
> `faculty` table exists (see the schema file for the `CREATE TABLE
> faculty` statement if you need to add it separately).

### Step 2 — Set your DB password
Open `src/main/resources/application.properties` and change:
```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
to your actual MySQL root password.

### Step 3 — Install VS Code extensions
Install **"Extension Pack for Java"** and **"Spring Boot Extension Pack"**
(both by Microsoft/VMware) from the Extensions tab. These let VS Code
resolve Maven dependencies and give you a Run button, without needing to
install Maven separately.

---

## 4. How to Run

### Option A — VS Code (recommended)
1. `File > Open Folder` → select the `StudentAttendanceWeb` folder.
2. Wait for the bottom-right corner to show "Java: Ready" (VS Code will
   download the Spring Boot dependencies automatically the first time —
   this can take a few minutes and requires an internet connection).
3. Open `src/main/java/com/attendance/StudentAttendanceWebApplication.java`.
4. Click the **Run** button above the `main` method (or use the Spring
   Boot Dashboard panel in the sidebar and click the play icon).
5. Once the console shows `Started StudentAttendanceWebApplication`,
   open a browser and go to: **http://localhost:8080**

### Option B — Command line (requires Maven installed)
```powershell
mvn spring-boot:run
```

---

## 5. Using the App

There are now **two logins** on the same login page (switch tabs at the top of the form):

### Faculty
1. **Username:** `admin` / **Password:** `admin123`
2. From the dashboard, use the left sidebar to navigate:
   - **Students** — add, edit, delete, search students (a portal password
     field is now on the "Add Student" form — leave it blank and it
     defaults to the student's own roll number)
   - **Attendance** — mark daily attendance, view a student's attendance %
   - **Marks** — enter MST/assignment marks, view a student's marks
   - **Reports** — combined attendance + marks report for any student

### Student
1. **Roll No.:** any existing student's roll number
2. **Password:** same as their roll number by default (unless a faculty
   member set a custom one when adding them)
3. Students land on their own read-only dashboard with an attendance ring,
   and can check their attendance history and marks — never anyone else's.

---

## 6. Features Checklist

| Requirement                          | Where implemented                                 |
|----------------------------------------|-----------------------------------------------------|
| Faculty login                         | `AuthController`, `FacultyDao`, session-based via `AuthInterceptor` |
| Add/update/delete student details      | `StudentController` + `students.html` / `student-form.html` |
| Mark daily attendance                 | `AttendanceController` + `attendance-form.html`     |
| Calculate attendance percentage        | `AttendanceDao.calculatePercentage`                 |
| Attendance shortage notification       | `AttendanceDao.hasShortage` (< 75%), shown as a badge |
| Enter MST/assignment marks             | `MarksController` + `marks-form.html`               |
| Generate performance report            | `ReportController` + `report.html`                  |
| Search students by Roll No./Name       | `StudentDao.search`, search box on `students.html`  |
| Exception handling for invalid data     | `InvalidDataException`, caught in each controller and shown as an alert |
| JDBC for database operations           | `JdbcTemplate` in every `*Dao` class                |
| HTML/CSS frontend                     | Thymeleaf templates in `templates/`, styling in `static/css/style.css` |
| Java backend                          | Spring Boot controllers + DAOs                       |
| Student self-service portal            | `StudentPortalController` (`/my/**`), guarded by `StudentAuthInterceptor` |

---

## 7. Troubleshooting

- **"Started StudentAttendanceWebApplication" never appears / errors about
  DB connection** — double check `application.properties` has the right
  password and that MySQL is running (`mysql -u root -p` should work in
  a terminal).
- **Page not found / blank page** — make sure you're going to
  `http://localhost:8080` (not `https`, and the port must match
  `server.port` in `application.properties`).
- **Dependencies won't download** — Maven needs an internet connection the
  first time to fetch Spring Boot libraries; make sure you're connected.
