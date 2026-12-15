# Architecture

## 1. Overview

Examorra is a **Java desktop application** built with **Java Swing** and
**JDBC**, backed by a **MySQL 8.0** database. There is no web server, no
HTML/CSS/JavaScript frontend and no REST API. The user interface runs inside a
desktop JVM process and talks to MySQL directly through the JDBC driver.

The application automates examination administration for an educational
institution: student and faculty accounts, departments and semesters, courses,
examinations and questions, registrations, seating, attendance, answer capture,
mark verification and results.

![System architecture](screenshots/architecture.png)

## 2. Technology stack

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 25 (Temurin 25.0.4 verified) |
| UI toolkit | Java Swing + AWT | JDK built-in |
| Look and feel | FlatLaf (Flat Light) | 3.7.1 |
| Build | Apache Maven | 3.9.16 verified |
| Database access | JDBC via `java.sql` | JDK built-in |
| JDBC driver | `com.mysql:mysql-connector-j` | 9.7.0 |
| Database | MySQL | 8.0.46 verified |
| Image decoding | `org.sejda.imageio:webp-imageio` | 0.1.6 |
| IDE | IntelliJ IDEA | Primary |
| IDE (alternative) | Visual Studio Code + Java Extension Pack | Supported |

## 3. Package structure

All code lives in `src/main/java/com/examoraa`:

| Package | Files | Approx. lines | Responsibility |
|---|---|---|---|
| `com.examoraa.ui` | 25 | ~36,700 | Swing frames, dialogs, navigation, input validation, user messaging |
| `com.examoraa.dao` | 9 | ~3,370 | JDBC queries, transactions, persistence |
| `com.examoraa.model` | 16 | ~735 | POJOs: `Student`, `Faculty`, `Admin`, `Exam`, `Course`, `Result`, etc. |
| `com.examoraa.util` | 2 | ~155 | `DBConnection`, `EmailValidator` |

Total: 52 Java source files, approximately 41,000 lines.

There is **no service layer** and **no repository abstraction**. UI frames call
DAO classes directly, and some administrative frames (for example
`AdminManageUsersFrame` and `AdminManageExamsFrame`) contain their own SQL and
transaction code. This is a deliberate simplification for an academic project,
but it means business rules are spread across the UI and DAO layers.

## 4. Runtime flow

```
User
  │
  ▼
Swing frame (com.examoraa.ui)
  │  validates input, builds UI state
  ▼
DAO (com.examoraa.dao)  ── JDBC ──►  MySQL 8.0 (schema: examoraa)
  │  returns model objects, booleans or String result codes
  ▼
Swing frame renders the result / shows a dialog
```

Entry point:

```
com.examoraa.ui.LoginFrame#main
```

`LoginFrame.main` installs FlatLaf and constructs the login window on the Swing
event dispatch thread.

## 5. Authentication and authorisation

- Credentials are stored in `users(username, password, role)`.
- `UserDAO.validateLogin` and `UserDAO.getUserRole` compare the entered password
  directly with the stored value (`WHERE username = ? AND password = ?`).
- **Passwords are stored and compared as plain text.** No hashing, salting or
  password policy is applied.
- Roles present in the data model: `STUDENT`, `FACULTY`, `ADMIN`,
  `ATTENDANCE_OFFICER`.
- `LoginFrame` routes `STUDENT` to `StudentDashboard` and `FACULTY` to
  `FacultyHomePage`.
- `ADMIN` login is deliberately blocked in `LoginFrame` with the message
  *"Admin login is not available yet."* The admin frames exist and can be
  launched from their `main` methods, but there is no admin login path in the
  UI.
- There is no session token, no OTP, no email verification and no account
  lockout.

Authorisation is therefore **role-based at the navigation level only**. DAO
methods do not receive the caller's role and do not enforce row-level access
control.

## 6. Data model

The schema contains **22 application tables**. The core relationships are:

```
years ──< semesters ──< students >── departments
                          │
users ──1:1── students    │
users ──1:1── faculty     │
                          │
courses >── departments   │
courses >── semesters     │
                          │
exams >── courses         │
exams >── exam_halls      │
exams >── faculty (assigned_faculty_id)
                          │
exam_registrations >── exams, students
exam_attempts      >── exams, students
exam_questions     >── exams
exam_answers       >── exam_attempts, exam_questions
results            >── students, exams
exam_attendance    >── exams, students
seating_arrangements >── exams, students
attendance         >── students, courses
```

Key constraints:

- `users.username` is unique; `students.username` and `faculty.username`
  reference it.
- `students.student_code`, `students.email`, `students.username` are unique.
- `faculty.faculty_code`, `faculty.email`, `faculty.username` are unique.
- `exam_attempts(exam_id, student_id)` is unique: one attempt per student per
  exam.
- `exam_answers(attempt_id, question_id)` is unique, enabling an upsert when a
  student changes an answer.
- `results(student_id, exam_id)` is unique.
- Answer, question and attempt rows cascade on delete where configured.

![Entity relationship diagram](screenshots/er-diagram.png)

The live development database also contained nine `*_backup_*` tables from a
one-off migration. They are not used by the application and are excluded from
`database/schema.sql`.

## 7. Transaction boundaries

Explicit transactions (`setAutoCommit(false)` + `commit()` / `rollback()`) are
used where more than one row must change atomically:

| Location | Operation |
|---|---|
| `UserDAO.createStudentAccount` | Insert into `users` and `students` |
| `ExamAttemptDAO` | Save / submit an attempt and its answers |
| `SeatingArrangementDAO` | Generate a seating plan |
| `AdminManageUsersFrame` | Add / edit / delete user and profile rows |
| `AdminManageExamsFrame` | Create an exam and its related rows |

Everywhere else, JDBC auto-commit is used for single statements.

## 8. Error handling

- JDBC operations use `try-with-resources`, so connections, statements and
  result sets are closed even when an exception is thrown.
- Expected business outcomes (duplicate email, invalid email, submitted
  attempt) are returned as **result codes** (`"EMAIL_EXISTS"`, `"DUPLICATE"`,
  `"INVALID_EMAIL"`, `"ERROR"`, `false`, `null`) rather than thrown.
- Unexpected failures are caught locally: `SQLException` and
  `SQLIntegrityConstraintViolationException` in DAOs, `DateTimeParseException`
  and `NumberFormatException` in date/number fields, `HeadlessException` for
  clipboard access.
- Diagnostics use `e.printStackTrace()`; there is **no logging framework, no
  log file and no central error handler**.
- `ExamAttemptDAO.isAttemptSubmitted` **fails closed**: if the state cannot be
  read, it returns `true`, preventing edits to a possibly submitted attempt.

## 9. Workflows

The following diagrams describe the implemented flows.

### Student

![Student workflow](screenshots/workflow-student.png)

### Faculty

![Faculty workflow](screenshots/workflow-faculty.png)

### Administrator

![Administrator workflow](screenshots/workflow-admin.png)

### Examination attempt

![Examination attempt workflow](screenshots/workflow-exam-attempt.png)

## 10. Architectural limitations

1. **No service layer** — UI frames contain business logic and, in some cases,
   SQL.
2. **No custom exception hierarchy** — JDK exception types are handled inline.
3. **No connection pooling** — a new `DriverManager` connection is opened per
   operation.
4. **No dependency injection** — DAOs are instantiated directly.
5. **Plain-text passwords** — unsuitable for production.
6. **Admin login disabled** — the admin UI is not reachable through the login
   screen.
7. **No automated tests** — `src/test` is empty.
8. **Desktop only** — the UI is designed for desktop/laptop screens and is not
   a responsive web application.
9. **Classpath vs working directory** — most images are loaded from the
   classpath, but the campus gallery lists `src/main/resources/images` as a
   relative filesystem path, so the gallery only works when the working
   directory is the project root.
