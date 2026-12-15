# Examorra — Academic Project Documentation

**Project:** Examorra — Online Assessment and Examination System
**Author:** Anex
**Copyright:** © 2026 Anex. All Rights Reserved.
**Category:** Educational Technology
**Document status:** Public academic package
**Version:** 1.0

> This document is self-contained. It describes the project without exposing
> source code, credentials or database records. The source code is maintained
> in a **proprietary repository that is publicly readable but not open source**.
> Access to the repository is not required to understand this document.

---

## 1. Project Title

**Examorra — Online Assessment and Examination System**

A desktop application for managing the examination lifecycle in an educational
institution, implemented in Java Swing with a MySQL database.

---

## 2. Abstract

Examination administration involves coordination between student records,
course offerings, examination schedules, question papers, seating, attendance,
answer evaluation and result publication. When these activities are handled
through separate spreadsheets and paper registers, records become inconsistent,
registration errors increase and results are delayed.

Examorra addresses this problem with a centralised relational database and a
role-oriented desktop interface. Students can create accounts, view eligible
examinations, register, attempt mid-term examinations on screen and view
results. Faculty can view assigned examinations, record attendance and upload
marks. Administrators can manage users, courses, examinations, questions, rooms,
seating and reports.

The system is implemented as a three-layer Java application: a Swing
presentation layer, a JDBC data-access layer and a MySQL 8.0 database. It
demonstrates practical database design, transactional integrity, input
validation and desktop UI engineering. The project is an independent academic
and portfolio artefact and is not intended for production deployment.

---

## 3. Project Overview

Examorra is a single-user desktop client. Each workstation connects directly to
a MySQL server; there is no application server, web frontend or REST API.

| Item | Value |
|---|---|
| Application type | Desktop (Java Swing) |
| Architecture | Presentation → Data Access → Database |
| Language | Java 25 |
| UI toolkit | Swing with FlatLaf |
| Database | MySQL 8.0 |
| Data access | JDBC |
| Build | Maven |
| Users | Student, Faculty, Administrator (model), Attendance Officer (model) |

The interface is organised around dashboards. A user authenticates with an
institutional username and password, and the application opens the dashboard
associated with the account role.

---

## 4. Problem Statement

Manual examination administration creates several recurring problems:

1. **Fragmented records.** Student details, registrations, marks and attendance
   are stored in different files, causing duplication and inconsistency.
2. **Registration errors.** Eligibility and duplicate registrations are
   difficult to detect manually.
3. **Seating and attendance overhead.** Preparing room allocations and
   attendance sheets is time-consuming and error-prone.
4. **Delayed results.** Marks are consolidated manually, delaying publication.
5. **Weak auditability.** It is difficult to determine who changed a mark or
   when an examination attempt was submitted.
6. **Security of answer data.** Paper-based or file-based answer collection
   offers limited control over submission state.

A centralised system with database constraints and role-specific screens can
reduce these problems.

---

## 5. Project Objectives

1. Centralise student, faculty, course and examination data in one database.
2. Provide secure, role-appropriate access to examination functions.
3. Enable online registration for eligible examinations.
4. Support on-screen multiple-choice examination attempts with per-question
   answer saving and a final submission step.
5. Support faculty marks entry and administrative verification.
6. Generate seating arrangements and record examination attendance.
7. Enforce data integrity through primary keys, unique keys, foreign keys and
   transactions.
8. Present results and reports through a clear desktop interface.
9. Demonstrate a maintainable three-layer architecture using standard Java
   technologies.

---

## 6. Project Scope

### In scope

- Student registration and login.
- Department, year, semester and course management.
- Examination creation and question-bank management.
- Student examination registration.
- Mid-term examination attempts and answer submission.
- Examination attendance.
- Room and seating management.
- Faculty marks entry and administrator verification.
- Student results and administrative reports.

### Out of scope

- Web or mobile clients.
- Payment processing.
- Biometric authentication.
- Real-time remote proctoring.
- Email/SMS delivery.
- Production-grade security hardening.
- Integration with an external student information system.

---

## 7. Existing System

The existing manual or semi-digital process typically uses:

- paper registers for attendance;
- spreadsheets for student and marks data;
- printed question papers;
- manual seating charts;
- separate files for each course or semester.

Limitations of this approach:

- duplicated and inconsistent records;
- no single source of truth;
- slow consolidation of marks;
- difficulty detecting duplicate registrations;
- limited traceability of changes;
- increased risk of lost or misplaced records.

---

## 8. Proposed System

Examorra replaces the fragmented process with:

- a **normalised relational database** containing 22 application tables;
- **role-specific dashboards** for students and faculty;
- **database-enforced uniqueness** for usernames, codes, emails and
  examination registrations;
- **transactional writes** for account creation, examination submission,
  seating generation and user administration;
- **on-screen examination attempts** with per-question answer persistence and
  submission control;
- **centralised results and reports**.

The proposed system is a desktop application, chosen because it provides a rich
interface with direct database connectivity and is appropriate for a
laboratory or departmental network.

---

## 9. Technology Stack

| Layer | Technology | Version |
|---|---|---|
| Language | Java | 25 |
| UI | Java Swing / AWT | JDK built-in |
| Look and feel | FlatLaf | 3.7.1 |
| Data access | JDBC (`java.sql`) | JDK built-in |
| JDBC driver | MySQL Connector/J | 9.7.0 |
| Database | MySQL | 8.0.46 |
| Build | Apache Maven | 3.9.16 |
| Image decoding | webp-imageio | 0.1.6 |
| Primary IDE | IntelliJ IDEA | 2024+ |
| Alternative IDE | Visual Studio Code | current |

**Not used:** HTML, CSS, JavaScript, Spring, Hibernate/JPA, servlets, REST,
Docker, connection pooling or logging frameworks.

---

## 10. System Architecture

Examorra follows a three-layer architecture.

```
┌─────────────────────────────────────────────┐
│ Presentation layer — Java Swing              │
│ Login, dashboards, examination, results      │
└──────────────────────┬──────────────────────┘
                       │ model objects, result codes
┌──────────────────────▼──────────────────────┐
│ Data-access layer — DAO classes (JDBC)       │
│ Queries, transactions, integrity handling    │
└──────────────────────┬──────────────────────┘
                       │ SQL
┌──────────────────────▼──────────────────────┐
│ Database — MySQL 8.0 (schema: examoraa)      │
└─────────────────────────────────────────────┘
```

**Presentation layer.** Swing frames handle navigation, input validation and
user messaging. There are 25 UI classes (24 windows and one dialog).

**Data-access layer.** Nine DAO classes execute parameterised SQL, manage
transactions and return model objects, booleans or result codes. Some
administrative frames contain their own SQL and transaction code.

**Model layer.** Sixteen POJOs represent students, faculty, exams, questions,
attempts, results, courses and related entities.

**Utility layer.** `DBConnection` resolves external database configuration;
`EmailValidator` applies institutional email validation.

![System architecture](diagrams/system-architecture.png)

---

## 11. Database Architecture

The database is a relational MySQL schema named `examoraa`, using the InnoDB
engine and `utf8mb4` encoding. It contains 22 application tables.

Design principles:

- **Normalisation.** Departments, years, semesters, courses, students, faculty
  and examinations are separate entities.
- **Referential integrity.** Foreign keys link profiles to accounts, courses to
  departments and semesters, and examination data to students and exams.
- **Uniqueness.** Usernames, student codes, faculty codes, emails, examination
  registrations and per-question answers are constrained to prevent duplicates.
- **Cascading rules.** Answer, question and attempt records cascade on delete
  where configured.
- **Transactional boundaries.** Multi-table operations use explicit commits and
  rollbacks.

---

## 12. ER Diagram

The entity-relationship diagram shows the principal entities and relationships.

![Entity relationship diagram](diagrams/er-diagram.png)

Core relationships:

- `users` is the account table; `students` and `faculty` reference it by
  username.
- `students` belongs to a `departments` row and a `semesters` row.
- `semesters` belongs to a `years` row.
- `courses` belongs to a department and a semester.
- `exams` references a course, an exam hall and optionally an assigned faculty
  member.
- `exam_registrations` links students to examinations.
- `exam_attempts` links a student to an examination and stores submission state.
- `exam_answers` stores the selected option for each question in an attempt.
- `results` stores the outcome for a student and examination.
- `attendance` stores course attendance; `exam_attendance` stores examination
  attendance.
- `seating_arrangements` stores generated seating allocations.

---

## 13. Database Schema Overview

| Table | Purpose |
|---|---|
| `users` | Login accounts: username, password, role |
| `students` | Student profile linked to a user, department and semester |
| `faculty` | Faculty profile linked to a user |
| `departments` | Department codes and names |
| `years` | Academic years |
| `semesters` | Semesters linked to years |
| `courses` | Course catalogue linked to department and semester |
| `exams` | Examination definitions, schedule, duration and marks |
| `exam_questions` | Multiple-choice questions belonging to an examination |
| `exam_registrations` | Student registrations for examinations |
| `exam_attempts` | Examination attempts and submission state |
| `exam_answers` | Selected answer per question per attempt |
| `results` | Student results per examination |
| `exam_halls` | Examination rooms and capacity |
| `seating_arrangements` | Generated seating allocations |
| `attendance` | Course attendance totals |
| `exam_attendance` | Examination attendance records |
| `faculty_course_assignments` | Faculty-to-course assignments |
| `exam_faculty` | Examination-to-faculty mapping (present in schema; not used by current screens) |
| `exam_seating` | Legacy seating table (not used by current screens) |
| `faculty_courses` | Legacy faculty-course table (not used by current screens) |
| `student_courses` | Legacy student-course table (not used by current screens) |

Key constraints include unique usernames, unique student and faculty codes,
unique emails, one attempt per student per examination, one answer per question
per attempt, and one result per student per examination.

The schema is delivered without data. Reference data for departments, years,
semesters and courses is provided separately; no student, faculty or result
records are distributed.

---

## 14. Major Modules

### 14.1 Authentication and account module

- Login with username and password.
- Student self-registration with Gmail-address validation.
- Password change.
- Role resolution and dashboard routing.

### 14.2 Student module

- Dashboard and campus gallery.
- Available and registered examinations.
- Examination registration.
- Mid-term examination attempt.
- Results and attendance viewing.
- Account details.

### 14.3 Faculty module

- Faculty home and dashboard.
- Assigned examinations and examination details.
- Examination attendance.
- Marks upload and editing.

### 14.4 Administration module

- User management.
- Department, year, semester and course management.
- Examination and question management.
- Room and hall management.
- Seating generation and viewing.
- Marks verification.
- Reports.

### 14.5 Examination and attempt module

- Question display and navigation.
- Per-question answer saving.
- Mark-for-review support.
- Submission and score computation.
- Final-state protection: once submitted, answers are not editable.

### 14.6 Attendance module

- Course attendance recording.
- Examination attendance recording.

### 14.7 Seating module

- Room capacity management.
- Seating generation.
- Seating view.

### 14.8 Results and reporting module

- Result computation and storage.
- Student result view.
- Administrative reports.

### 14.9 Data-access and utility module

- JDBC connection management.
- External credential configuration.
- Email validation.
- Transaction management.

---

## 15. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | The system shall authenticate users with a username and password. |
| FR-02 | The system shall route students and faculty to their respective dashboards. |
| FR-03 | The system shall allow a student to create an account with a valid Gmail address. |
| FR-04 | The system shall prevent duplicate usernames, student codes, faculty codes and emails. |
| FR-05 | The system shall display examinations eligible for a student. |
| FR-06 | The system shall allow a student to register for an eligible examination. |
| FR-07 | The system shall prevent duplicate examination registrations. |
| FR-08 | The system shall present multiple-choice questions during an attempt. |
| FR-09 | The system shall save an answer per question and allow changes before submission. |
| FR-10 | The system shall reject answer changes after an attempt is submitted. |
| FR-11 | The system shall compute and store the result on submission. |
| FR-12 | The system shall allow faculty to view assigned examinations. |
| FR-13 | The system shall allow faculty to record examination attendance. |
| FR-14 | The system shall allow faculty to upload and edit marks. |
| FR-15 | The system shall allow an administrator to manage users, courses and examinations. |
| FR-16 | The system shall allow an administrator to manage questions and rooms. |
| FR-17 | The system shall generate seating arrangements for an examination. |
| FR-18 | The system shall allow an administrator to verify marks. |
| FR-19 | The system shall display results to students. |
| FR-20 | The system shall produce administrative reports. |

---

## 16. Non-functional Requirements

| Category | Requirement |
|---|---|
| Usability | Clear dashboards, consistent styling and descriptive error messages |
| Performance | Common queries should complete within a few seconds on a local MySQL instance |
| Reliability | Multi-table writes must be atomic; failed writes must roll back |
| Data integrity | Primary, unique and foreign keys enforced by the database |
| Maintainability | Layered packages (`ui`, `dao`, `model`, `util`) with consistent naming |
| Portability | Java and Swing are cross-platform in principle; Windows was the verified platform |
| Security | Parameterised SQL; externalised credentials; access controlled by role routing |
| Testability | Manual functional verification; automated tests are a future enhancement |
| Documentation | Architecture, installation, database and asset documentation provided |

---

## 17. Screenshots Approved for Public Use

No application screenshots are included in this public package. The interface
uses institutional branding and campus photographs that are not cleared for
public redistribution.

The diagrams included here were created by the author from the verified schema
and workflows and contain no institutional imagery:

| Diagram | File |
|---|---|
| System architecture | `diagrams/system-architecture.png` |
| Entity relationship diagram | `diagrams/er-diagram.png` |
| Student workflow | `diagrams/student-workflow.png` |
| Faculty workflow | `diagrams/faculty-workflow.png` |
| Administrator workflow | `diagrams/admin-workflow.png` |
| Examination attempt workflow | `diagrams/exam-attempt-workflow.png` |

---

## 18. Testing Methodology

Testing was performed through a combination of build verification, database
verification and manual functional checks.

### 18.1 Build verification

| Check | Result |
|---|---|
| Maven dependency resolution | Pass |
| `mvn clean compile` | Pass |
| `mvn test` | Pass — no automated tests exist |
| `mvn package` | Pass — thin JAR produced |
| Application launch | Pass — login window opens |

### 18.2 Database verification

| Check | Result |
|---|---|
| Schema import into an empty database | Pass — 22 tables |
| Reference-data import | Pass — departments, years, semesters and courses |
| JDBC connection | Pass — MySQL 8.0.46 |
| Credential exclusion from the JAR | Pass — credentials are read from an external file |

### 18.3 Manual functional checks

- Account registration and duplicate-email rejection.
- Login and role-based dashboard routing.
- Examination listing and registration.
- Examination attempt and answer persistence.
- Submission and result storage.
- Faculty marks entry and administrative verification screens.
- Seating generation.
- Validation of dates, numbers, required fields and Gmail addresses.

### 18.4 Limitations of testing

- **No automated unit or integration tests exist.**
- Not every screen was exercised end-to-end.
- Multi-user concurrency was not tested.
- The application was verified on Windows only.
- Security testing was limited to credential review and SQL-injection review of
  query construction; no penetration test was performed.

---

## 19. Known Limitations

1. Passwords are stored and compared as plain text.
2. The administrator login is disabled in the login screen.
3. The attendance-officer role has no login route.
4. There is no session or token model; frames trust the username passed to them.
5. No OTP or email verification.
6. No rate limiting or account lockout.
7. No automated test suite.
8. No service layer; business logic is split between UI and DAO.
9. No custom exception hierarchy; JDK exceptions are handled inline.
10. Diagnostics use console stack traces; no logging framework.
11. No connection pooling.
12. JDBC TLS is not configured.
13. The UI is desktop-only and several windows assume a 1400×900 display.
14. The campus gallery depends on the working directory.
15. The packaged JAR is thin and not directly runnable.
16. Full-screen examination restrictions cannot block operating-system shortcuts.
17. Institutional images are retained for demonstration but are not cleared for
    public redistribution.

---

## 20. Future Enhancements

- Password hashing with BCrypt or Argon2.
- Session management and DAO-level authorisation.
- Administrator login and complete role-based navigation.
- Service layer and custom exception hierarchy.
- Structured logging with file output and levels.
- Connection pooling.
- Automated unit and integration tests.
- Standalone runnable JAR through a shade/assembly profile.
- Classpath-based image loading.
- Email verification and password reset.
- PDF and Excel export for results and reports.
- Database migration tooling.
- Responsive layout for smaller laptop screens.
- Replacement of institutional branding with original artwork.
- Optional web client backed by a service API.

---

## 21. Conclusion

Examorra demonstrates the design and implementation of a complete desktop
examination-management system using Java, Swing, JDBC and MySQL. It covers
account management, examination scheduling, registration, attempts, attendance,
seating, marks and results, and it applies relational constraints and
transactions to protect data integrity.

The project meets its academic objectives: it models a realistic domain, applies
layered architecture, and provides a working end-to-end demonstration. Its
limitations — particularly plain-text passwords, the disabled administrator
login route and the absence of automated tests — are documented openly and form
the basis of a clear future-improvement plan.

---

## 22. Author Information

| Field | Value |
|---|---|
| Author | Anex |
| Copyright owner | Anex |
| Copyright year | 2026 |
| Project category | Educational Technology |
| Purpose | Independent educational and portfolio project |
| GitHub | [Anex77](https://github.com/Anex77) |

The project was developed independently for learning, experimentation,
demonstration and portfolio purposes.

---

## 23. Copyright Notice

Copyright © 2026 Anex. All Rights Reserved.

The original source code, documentation, diagrams and original design of
Examorra are the intellectual property of the author.

No permission is granted to modify, create derivative works from, redistribute,
republish, sell or commercially exploit the author's original work without prior
written permission.

Third-party libraries remain under their respective licences. University names,
trademarks, logos and photographs remain the property of their respective
owners. The author claims no ownership of third-party intellectual property.

---

## 24. University Independence Disclaimer

This project is an independently developed educational demonstration created
for learning, experimentation and portfolio purposes.

It is **not** an official university application, product, service or
initiative.

It is **not** affiliated with, endorsed by, sponsored by or commissioned by any
university or educational institution.

Certain design concepts may have been independently referenced from publicly
observable educational application interfaces. Such references do not imply
institutional ownership or affiliation.

All university names, trademarks, photographs, logos and third-party materials
remain the property of their respective owners. The author does not claim
ownership of third-party intellectual property.
