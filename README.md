# Examorra — Online Assessment and Examination System

![Java](https://img.shields.io/badge/Java-25-orange)
![Maven](https://img.shields.io/badge/Maven-3.9.16-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1)
![UI](https://img.shields.io/badge/UI-Java%20Swing-6E6E6E)
![Licence](https://img.shields.io/badge/Licence-Proprietary-red)

A desktop examination-management system for educational institutions, built
with **Java 25**, **Java Swing**, **JDBC** and **MySQL 8.0**.

> **Technology note:** Examorra is a Java Swing desktop application. It does
> **not** use HTML, CSS or JavaScript as its frontend and it does not run a web
> server, browser client or REST API. It follows a three-layer architecture:
>
> **Swing UI → DAO layer → JDBC → MySQL**

---

## Repository access

Examorra uses two separate publication channels.

| Channel | Contents | Access |
|---|---|---|
| **Source code** — this repository | Java source, SQL scripts, build files, technical docs, assets | Publicly readable, **proprietary** |
| **Academic documentation** — `public-documentation/` | Abstract, architecture, database design, modules, testing, limitations, future scope | Prepared for public sharing |

> **Proprietary source code — readable, but not open source.**
> https://github.com/Anex77/Examorra
>
> The repository is publicly readable for evaluation and portfolio review.
> Reading, cloning or downloading it does **not** grant permission to modify,
> redistribute, republish, sell or commercially exploit the author's original
> work. See [`LICENSE`](LICENSE).

The public academic package is self-contained. A reader does not need access to
this repository to understand the project. See
[`public-documentation/`](public-documentation/).

---

## Table of contents

1. [Project overview](#project-overview)
2. [Project purpose](#project-purpose)
3. [Problem statement](#problem-statement)
4. [Project objectives](#project-objectives)
5. [Key features](#key-features)
6. [Technology stack](#technology-stack)
7. [System architecture](#system-architecture)
8. [Project directory structure](#project-directory-structure)
9. [Software prerequisites](#software-prerequisites)
10. [Java and JDK requirements](#java-and-jdk-requirements)
11. [Maven requirements](#maven-requirements)
12. [MySQL requirements](#mysql-requirements)
13. [IntelliJ IDEA setup](#intellij-idea-setup)
14. [Visual Studio Code setup](#visual-studio-code-setup)
15. [Database configuration](#database-configuration)
16. [Environment variable configuration](#environment-variable-configuration)
17. [Step-by-step installation](#step-by-step-installation)
18. [Application execution](#application-execution)
19. [Troubleshooting](#troubleshooting)
20. [Security considerations](#security-considerations)
21. [Known limitations](#known-limitations)
22. [Future enhancements](#future-enhancements)
23. [Documentation and diagrams](#documentation-and-diagrams)
24. [Copyright](#copyright)
25. [Licence](#licence)
26. [University independence disclaimer](#university-independence-disclaimer)

---

## Project overview

Examorra is an independently developed educational demonstration project. It
automates the administrative lifecycle of examinations in a college or
university department:

- student and faculty account management;
- departments, years, semesters and courses;
- examination creation, scheduling and question banks;
- student registration for examinations;
- examination attendance and seating arrangements;
- on-screen capture of multiple-choice answers;
- faculty marks entry and administrator verification;
- results and reports.

The application is a **single-user desktop client**. Each workstation connects
directly to MySQL; there is no application server.

| Item | Value |
|---|---|
| Project name | Examorra |
| Category | Educational Technology |
| Primary language | Java 25 |
| UI | Java Swing + FlatLaf |
| Database | MySQL 8.0 (schema `examoraa`) |
| Build | Apache Maven |
| Architecture | Swing UI → DAO → JDBC → MySQL |
| Status | Academic / portfolio project — not production-ready |

---

## Project purpose

The project was created to:

- demonstrate practical use of Java, JDBC, SQL and desktop UI engineering in a
  realistic domain;
- model a complete examination workflow rather than an isolated CRUD demo;
- practise transactional database design, validation, exception handling and
  layered desktop architecture;
- serve as a portfolio artefact and a learning reference.

It is intended for learning, experimentation, demonstration and portfolio
purposes only.

---

## Problem statement

Examination administration in a typical department is often spread across
spreadsheets, paper registers and ad-hoc messaging. This causes:

- duplicated or inconsistent student and faculty records;
- manual, error-prone examination registration;
- difficulty tracking who is eligible for which examination;
- slow seating and attendance preparation;
- lost or misplaced answer sheets and marks;
- delayed result publication and limited auditability.

Examorra addresses these problems by centralising the data in a relational
database and providing role-specific desktop screens.

---

## Project objectives

1. Provide a single source of truth for students, faculty, courses and
   examinations.
2. Allow students to register for eligible examinations and attempt mid-term
   examinations on screen.
3. Allow faculty to view assigned examinations, record attendance, upload marks
   and track examination details.
4. Allow administrators to manage users, courses, examinations, questions,
   rooms, seating and reports.
5. Enforce data integrity through database constraints and JDBC transactions.
6. Keep the system operable on a standard desktop with a local MySQL server.

---

## Key features

### Student

- Account registration with Gmail-address validation.
- Student dashboard with campus gallery and quick navigation.
- View available and registered examinations.
- Register for eligible examinations.
- Take a mid-term multiple-choice examination in a locked-down window.
- View results and attendance.
- View and update account details; change password.

### Faculty

- Faculty home page and dashboard.
- View assigned examinations and examination details.
- Record and manage examination attendance.
- Upload and edit marks.
- View student information for assigned courses.

### Administrator

- Manage users (students, faculty and other roles).
- Manage departments, years, semesters and courses.
- Create and edit examinations and question banks.
- Manage examination rooms and halls.
- Generate and view seating arrangements.
- Verify marks submitted by faculty.
- View administrative reports.

> The administrator screens exist, but the login screen currently refuses the
> `ADMIN` role. See [Known limitations](#known-limitations).

### Data and integrity

- 22-table relational schema with primary, unique and foreign keys.
- Transactions for multi-table operations.
- Parameterised SQL throughout (149 `PreparedStatement` usages).
- Validation for required fields, password length, password match, Gmail
  addresses, numeric fields and dates.
- Duplicate-key handling with rollback and user-friendly messages.

---

## Technology stack

| Area | Technology | Version |
|---|---|---|
| Language | Java | 25 |
| UI toolkit | Java Swing / AWT | JDK built-in |
| Look and feel | FlatLaf (Flat Light) | 3.7.1 |
| Build | Apache Maven | 3.9.16 |
| Database | MySQL | 8.0.46 |
| Database access | JDBC (`java.sql`) | JDK built-in |
| JDBC driver | `com.mysql:mysql-connector-j` | 9.7.0 |
| Image decoding | `org.sejda.imageio:webp-imageio` | 0.1.6 |
| Primary IDE | IntelliJ IDEA | 2024+ |
| Alternative IDE | Visual Studio Code + Extension Pack for Java | current |

**Not used:** HTML, CSS, JavaScript, Spring, Hibernate/JPA, servlets, REST,
Node.js, React, Angular, Docker, connection pooling, logging frameworks or test
frameworks.

---

## System architecture

```
Swing UI (com.examoraa.ui)
        │
        ▼
DAO layer (com.examoraa.dao)  ── JDBC ──►  MySQL 8.0 (examoraa)
        │
        ▼
Model POJOs (com.examoraa.model)
```

| Package | Files | ~Lines | Responsibility |
|---|---|---|---|
| `com.examoraa.ui` | 25 | 36,744 | 24 `JFrame` windows + 1 `JDialog`; navigation, validation, messaging |
| `com.examoraa.dao` | 9 | 3,370 | JDBC queries, transactions, result codes |
| `com.examoraa.model` | 16 | 735 | POJOs (`Student`, `Faculty`, `Exam`, `Result`, …) |
| `com.examoraa.util` | 2 | 154 | `DBConnection`, `EmailValidator` |

- Entry point: `com.examoraa.ui.LoginFrame#main`.
- No service layer, dependency injection or connection pooling.
- Transactions exist in `UserDAO`, `ExamAttemptDAO`,
  `SeatingArrangementDAO`, `AdminManageUsersFrame` and
  `AdminManageExamsFrame`.
- Authentication compares the entered password directly with the stored value
  in `users`. Passwords are **plain text** (see limitations).
- Roles: `STUDENT`, `FACULTY`, `ADMIN`, `ATTENDANCE_OFFICER`. Only student and
  faculty can log in.
- `ExamAttemptDAO.isAttemptSubmitted` fails closed: if the state cannot be
  read, edits are refused.

![System architecture](docs/screenshots/architecture.png)

The data model is documented in [`docs/architecture.md`](docs/architecture.md).

![Entity relationship diagram](docs/screenshots/er-diagram.png)

---

## Project directory structure

```
Examorra/
├── README.md
├── LICENSE
├── .gitignore
├── .env.example
├── pom.xml
│
├── config/
│   ├── db.properties          # real local credentials (ignored, not packaged)
│   └── db.properties.example  # safe template
│
├── database/
│   ├── README.md
│   ├── schema.sql             # 22 tables, no rows
│   └── seed.sql               # reference data only
│
├── docs/
│   ├── architecture.md
│   ├── installation.md
│   ├── third-party-assets.md
│   ├── audit.md
│   └── screenshots/           # six author-created diagrams
│
├── public-documentation/      # academic package, no source code
│   ├── README.md
│   └── diagrams/
│
└── src/
    └── main/
        ├── java/com/examoraa/{dao,model,ui,util}
        └── resources/images/  # banners and campus gallery
```

`target/` (build output) and `config/db.properties` are ignored by Git. There
is no `src/test` directory and no automated test suite.

---

## Software prerequisites

| Requirement | Minimum | Notes |
|---|---|---|
| JDK | 25 | Required by `pom.xml` |
| Maven | 3.9+ | IDE-bundled Maven is acceptable |
| MySQL Server | 8.0 | 8.0.46 verified |
| IntelliJ IDEA or VS Code | current | See setup sections |
| Operating system | Windows 10/11, macOS or Linux | Only Windows was verified |
| Display | 1440×900 or larger recommended | Several windows open at 1400×900 |
| RAM | 4 GB+ | 8 GB recommended |

---

## Java and JDK requirements

`pom.xml` declares:

```xml
<maven.compiler.source>25</maven.compiler.source>
<maven.compiler.target>25</maven.compiler.target>
```

Therefore:

- JDK **25** is required. JDK 17 or 21 fails with
  `invalid target release: 25`.
- The JDK must be a full JDK, not a JRE.
- Eclipse Temurin 25.0.4 was used during development.

Verify:

```bash
java -version
javac -version
```

---

## Maven requirements

The project is a standard Maven JAR project:

```xml
<groupId>com.examoraa</groupId>
<artifactId>Examoraa</artifactId>
<version>1.0-SNAPSHOT</version>
```

| GroupId | ArtifactId | Version | Scope |
|---|---|---|---|
| `com.formdev` | `flatlaf` | 3.7.1 | compile |
| `com.mysql` | `mysql-connector-j` | 9.7.0 | compile |
| `org.sejda.imageio` | `webp-imageio` | 0.1.6 | compile |

| Command | Result |
|---|---|
| `mvn clean compile` | Compiles to `target/classes` |
| `mvn test` | Runs tests; none exist yet |
| `mvn package` | Builds `target/Examoraa-1.0-SNAPSHOT.jar` |

> `mvn package` produces a **thin JAR** without dependencies. It cannot be run
> with `java -jar`. Launch the application through the IDE, or add a
> shade/assembly plugin if a standalone JAR is required.

Dependencies are cached in `%USERPROFILE%\.m2\repository` on Windows and
`~/.m2/repository` on macOS/Linux.

---

## MySQL requirements

- **MySQL Server 8.0** (8.0.46 verified).
- Schema name: `examoraa`.
- Character set: `utf8mb4`.
- 22 application tables.
- No stored procedures, views or triggers.
- A dedicated application user with `SELECT`, `INSERT`, `UPDATE`, `DELETE`
  privileges is recommended; the application performs no DDL at runtime.

The schema is in [`database/schema.sql`](database/schema.sql); reference data
is in [`database/seed.sql`](database/seed.sql).

---

## IntelliJ IDEA setup

1. Install **IntelliJ IDEA** (Community or Ultimate).
2. Install JDK 25 and note its path.
3. **File → Open** and select the folder containing `pom.xml`.
4. Choose **Trust Project**.
5. Wait for the Maven import and indexing to finish.
6. **File → Project Structure → Project**:
   - **SDK:** JDK 25;
   - **Language level:** 25.
7. Open the **Maven** tool window and click **Reload All Maven Projects**.
8. Configure database credentials (see
   [Database configuration](#database-configuration)).
9. Build:

   ```bash
   mvn clean compile
   ```

10. Run:
    - open `src/main/java/com/examoraa/ui/LoginFrame.java`;
    - click the green ▶ icon next to `main`.

Detailed instructions: [`docs/installation.md`](docs/installation.md).

---

## Visual Studio Code setup

1. Install **Visual Studio Code**.
2. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`).
3. **File → Open Folder** and select the project root.
4. Wait for the Java language server to import the Maven project.
5. Command Palette (`Ctrl+Shift+P`) → **Java: Configure Java Runtime** →
   JDK 25.
6. Use the **Maven** view to reload dependencies if needed.
7. Open `src/main/java/com/examoraa/ui/LoginFrame.java` and click **Run**.
8. For environment variables, create `.vscode/launch.json` as shown in
   [`docs/installation.md`](docs/installation.md).

If the project is not recognised, run **Java: Clean Java Language Server
Workspace** and restart VS Code.

---

## Database configuration

Create the schema and reference data:

```sql
CREATE DATABASE examoraa
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER 'examorra_app'@'localhost'
    IDENTIFIED BY 'replace_with_a_strong_password';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON examoraa.*
    TO 'examorra_app'@'localhost';

FLUSH PRIVILEGES;
```

```bash
mysql -u examorra_app -p examoraa < database/schema.sql
mysql -u examorra_app -p examoraa < database/seed.sql
```

> `schema.sql` contains `DROP TABLE IF EXISTS` statements. Import it only into
> a new or empty database.

Verify:

```sql
USE examoraa;
SELECT COUNT(*) FROM information_schema.tables
WHERE table_schema = 'examoraa' AND table_type = 'BASE TABLE';  -- 22
SELECT COUNT(*) FROM departments;  -- 2
SELECT COUNT(*) FROM semesters;    -- 4
SELECT COUNT(*) FROM courses;      -- 8
```

Then create `config/db.properties` from `config/db.properties.example`:

```properties
db.url=jdbc:mysql://localhost:3306/examoraa
db.user=examorra_app
db.password=your_password
```

`config/db.properties` is ignored by Git and is **never packaged into the
JAR** because `DBConnection` reads it from the filesystem, not the classpath.

Full database instructions: [`database/README.md`](database/README.md).

---

## Environment variable configuration

`com.examoraa.util.DBConnection` resolves credentials in this order:

1. Environment variables:
   - `EXAMORRA_DB_URL`
   - `EXAMORRA_DB_USER`
   - `EXAMORRA_DB_PASSWORD`
2. A file named by `-Dexamorra.config=/path/to/db.properties`.
3. `config/db.properties`, relative to the working directory.
4. `<user.home>/.examorra/db.properties`.
5. Built-in defaults: `jdbc:mysql://localhost:3306/examoraa`, user `root`,
   empty password.

PowerShell:

```powershell
$env:EXAMORRA_DB_URL = "jdbc:mysql://localhost:3306/examoraa"
$env:EXAMORRA_DB_USER = "examorra_app"
$env:EXAMORRA_DB_PASSWORD = "your_password"
```

Bash:

```bash
export EXAMORRA_DB_URL="jdbc:mysql://localhost:3306/examoraa"
export EXAMORRA_DB_USER="examorra_app"
export EXAMORRA_DB_PASSWORD="your_password"
```

`.env.example` documents the variable names. The application does **not**
automatically parse a `.env` file; export the variables or set them in the IDE
run configuration.

---

## Step-by-step installation

1. Install JDK 25 and verify `java -version`.
2. Install Maven 3.9+ and verify `mvn -version`.
3. Install MySQL 8.0 and start the service.
4. Create the database and application user.
5. Import `database/schema.sql` and `database/seed.sql`.
6. Clone or download this repository (authorised users only).
7. Open the project in IntelliJ IDEA or VS Code.
8. Select JDK 25 as the project SDK.
9. Reload Maven and wait for dependencies.
10. Create `config/db.properties` or set the environment variables.
11. Build: `mvn clean compile`.
12. Run `com.examoraa.ui.LoginFrame`.
13. Use **Sign Up** to create the first student account.
14. Log in and explore the student dashboard.

---

## Application execution

### IntelliJ IDEA

Open `src/main/java/com/examoraa/ui/LoginFrame.java` and run its `main` method.

### Visual Studio Code

Open the same file and click **Run** above `main`, or use the launch
configuration in `docs/installation.md`.

### Maven

The POM does not configure `exec-maven-plugin`, so there is no `mvn exec:java`
shortcut. Add the plugin if a command-line launcher is required.

### While running

- MySQL must be running.
- The schema and reference data must exist.
- Credentials must be resolvable by `DBConnection`.
- The **working directory must be the project root** for the campus gallery to
  load, because the gallery reads `src/main/resources/images` as a relative
  path.

There is **no URL to open**. Running the application opens a Swing window
titled *"Examorra - Exam Management System"*.

---

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `invalid target release: 25` | Older JDK in use | Set `JAVA_HOME` to JDK 25 and restart the IDE |
| `Communications link failure` | MySQL not running or wrong port | Start MySQL; verify `localhost:3306` |
| `Access denied for user …` | Wrong credentials | Fix `config/db.properties` or environment variables |
| `Unknown database 'examoraa'` | Database not created | Follow `database/README.md` |
| Foreign-key error on Sign Up | `departments`/`semesters` empty | Import `database/seed.sql` |
| `IllegalStateException: Background image not found` | Resources not copied | Run `mvn clean compile` |
| Campus gallery is empty | Working directory is not the project root | Run with the project root as the working directory |
| `Admin login is not available yet` | Intentional limitation | Use a student or faculty account |
| Window larger than the screen | Several screens open at 1400×900 | Use a 1440×900+ display, or resize/maximise |
| FlatLaf native-access warning on JDK 25 | JDK warning, not an error | Optionally add `--enable-native-access=ALL-UNNAMED` |

---

## Security considerations

This is an academic project and **must not be deployed as-is**.

### Implemented protections

- Database credentials are externalised, git-ignored and never packaged into
  the JAR.
- SQL is parameterised: 149 `PreparedStatement` usages; the single raw
  `Statement` executes a constant session setting, not user input.
- Multi-table writes use transactions with rollback.
- `isAttemptSubmitted` fails closed when the database state is unknown.
- Input validation covers required fields, password length, password match,
  Gmail addresses, numeric fields and dates.
- Duplicate-key and integrity violations are caught and reported without
  exposing a stack trace to the user.

### Known weaknesses

- **Plain-text passwords.** No hashing or salting.
- **No session management.** Frames trust the username passed to them.
- **Admin login disabled.**
- **No OTP or email verification.**
- **No rate limiting or lockout.**
- **Stack traces on the console.** No logging framework.
- **No connection pooling.**
- **JDBC TLS not configured.**
- **Full-screen restrictions are not enforceable.** A Swing window cannot block
  Alt+Tab, the Windows key, Task Manager, screenshots or screen recording.

### Credential handling

- Real credentials are stored in `config/db.properties`, which is ignored.
- `config/db.properties.example` contains placeholders only.
- `.env`, `.env.*`, `.idea/`, logs, dumps, private keys and archives are
  ignored.
- No credentials are present in Git history (verified with `git log -S`).
- If the local database password was ever shared, rotate it.

---

## Known limitations

1. **No automated tests.** `mvn test` runs zero tests.
2. **Plain-text passwords.**
3. **Administrator login is not wired.**
4. **Attendance officer role has no login route.**
5. **No service layer.** Business logic is split between UI and DAO.
6. **No custom exception classes.**
7. **No logging framework.**
8. **No connection pooling.**
9. **Desktop-only UI.** Windows open at fixed sizes; no mobile or tablet layout.
10. **Working-directory dependency** for the campus gallery.
11. **Thin JAR**, not standalone.
12. **University assets.** Institutional branding and campus photographs are
    retained in the repository at the owner's discretion. They are **not**
    cleared for public redistribution and remain the property of their
    respective owners; see [`docs/third-party-assets.md`](docs/third-party-assets.md).

---

## Future enhancements

- Hash passwords with BCrypt or Argon2.
- Add a session/token model and enforce authorisation in the DAO layer.
- Wire the administrator login and role-based dashboards.
- Introduce a service layer and custom exception hierarchy.
- Add a logging framework with file output and levels.
- Add connection pooling (HikariCP).
- Add JUnit and integration tests.
- Add a shade/assembly profile for a standalone JAR.
- Replace relative image paths with classpath resources.
- Add email verification and password reset.
- Add PDF/Excel export for results and reports.
- Add migration tooling (Flyway or Liquibase).
- Replace institutional branding with original, licensed artwork before any
  public release.

---

## Documentation and diagrams

| Document | Purpose |
|---|---|
| [`docs/architecture.md`](docs/architecture.md) | Layers, packages, data model, transactions, limitations |
| [`docs/installation.md`](docs/installation.md) | IntelliJ and VS Code setup, database, troubleshooting |
| [`docs/third-party-assets.md`](docs/third-party-assets.md) | Asset inventory and ownership classification |
| [`docs/audit.md`](docs/audit.md) | Security, credential and build audit |
| [`database/README.md`](database/README.md) | Database creation and first accounts |
| [`public-documentation/`](public-documentation/) | Academic package suitable for public sharing |

Diagrams (author-created):

- `docs/screenshots/architecture.png`
- `docs/screenshots/er-diagram.png`
- `docs/screenshots/workflow-student.png`
- `docs/screenshots/workflow-faculty.png`
- `docs/screenshots/workflow-admin.png`
- `docs/screenshots/workflow-exam-attempt.png`

---

## Copyright

Copyright (c) 2026 Anex. All Rights Reserved.

The original source code, documentation, diagrams and original design of
Examorra are the intellectual property of the author. The project was developed
independently.

Third-party libraries remain under their own licences. University names,
trademarks, logos and photographs remain the property of their respective
owners. The author claims no ownership of third-party material.

---

## Licence

This project uses a **custom proprietary licence**. It is **not** an
open-source licence and is not approved by the Open Source Initiative.

Authorised users may view, download and run the project locally for personal
evaluation. They may **not** modify, create derivative works from, redistribute,
republish, sell or commercially exploit the project, or claim ownership of the
author's original work, without prior written permission.

Read the full terms in [`LICENSE`](LICENSE).

---

## University independence disclaimer

This project is an independently developed educational demonstration created
for learning, experimentation and portfolio purposes.

It is **not** an official university application, product, service or
initiative. It is **not** affiliated with, endorsed by, sponsored by or
commissioned by any university or educational institution.

Certain design concepts may have been independently referenced from publicly
observable educational application interfaces. Such references do not imply
institutional ownership or affiliation.

All university names, trademarks, photographs, logos and third-party materials
remain the property of their respective owners. The author does not claim
ownership of third-party intellectual property.
