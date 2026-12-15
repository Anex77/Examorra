# Repository audit and publication preparation

**Project:** Examorra — Online Assessment and Examination System
**Repository folder:** `Examoraa`
**Audit date:** 15 December 2026
**Scope:** source code, build configuration, database scripts, assets,
documentation, credentials and Git state
**Status:** see [Publication status](#publication-status)

---

## 1. Executive summary

Examorra is a **Java 25 Swing desktop application** backed by **MySQL 8.0**
through JDBC. It is not a web application: the repository contains no HTML,
CSS, JavaScript, servlet, REST endpoint or browser front end.

| Measure | Value |
|---|---|
| Java source files | 52 |
| Approximate lines of Java | 41,000 |
| UI classes | 25 (24 `JFrame`, 1 `JDialog`) |
| DAO classes / public methods | 9 / 68 |
| Model classes | 16 |
| Application tables | 22 |
| Maven dependencies | 3 |
| Automated tests | 0 |
| Build result | `mvn clean compile` and `mvn package` succeed |

The technical baseline is sound for an academic project. The main publication
risks are **institutional image assets**, **plain-text passwords** and the
**absent administrator login**, not the build.

---

## 2. Project structure

```
Examoraa/
├── pom.xml
├── src/main/java/com/examoraa/{dao,model,ui,util}
├── src/main/resources/{images,db.properties.example}
├── database/{schema.sql,seed.sql,README.md}
├── docs/{architecture.md,installation.md,third-party-assets.md,screenshots/}
├── README.md
├── LICENSE
├── .gitignore
└── .env.example
```

Findings:

- Package structure is clean and conventional (`dao`, `model`, `ui`, `util`).
- No `src/test` directory; the Maven test phase runs zero tests.
- No service layer; UI classes call DAOs directly.
- `src/main/java/com/examoraa.zip` is a stray archive inside the source tree.
  It is ignored by Git but should be deleted or moved by the owner.
- No `.sql` file existed before this audit; `database/schema.sql` and
  `database/seed.sql` were generated from the verified live schema.
- No licence, README or `.env.example` existed before this audit.

---

## 3. Technology stack (verified)

| Component | Version | Evidence |
|---|---|---|
| Java | 25.0.4 (Temurin) | `java -version`, `pom.xml` |
| Maven | 3.9.16 | `mvn -version` |
| MySQL | 8.0.46 | server version query |
| FlatLaf | 3.7.1 | `pom.xml` |
| mysql-connector-j | 9.7.0 | `pom.xml`, driver metadata |
| webp-imageio | 0.1.6 | `pom.xml` |
| IntelliJ IDEA | primary IDE | `.idea/` project files |
| VS Code | supported alternative | documented, not previously configured |

---

## 4. IDE compatibility

- **IntelliJ IDEA** is the original environment (`.idea/` exists). The project
  imports as a standard Maven project.
- **Visual Studio Code** with the Extension Pack for Java can open and run the
  project; no VS Code configuration files existed in the repository.
- JDK 25 is mandatory because `pom.xml` sets source/target 25.

---

## 5. Frontend and UI audit

### 5.1 Web frontend

| Check | Result |
|---|---|
| HTML files | 0 |
| CSS files | 0 |
| JavaScript files | 0 |
| JSP / servlet / PHP | 0 |
| REST or HTTP server | 0 |
| `JEditorPane` HTML rendering | 0 |

**The requested HTML5/CSS3/JavaScript and browser-responsiveness audit is not
applicable to this project.** The UI is Java Swing.

### 5.2 Swing UI

| Metric | Count |
|---|---|
| Windows using `setExtendedState(MAXIMIZED_BOTH)` | 16 |
| Non-resizable windows (`setResizable(false)`) | 17 |
| `setPreferredSize` calls | 177 |
| `setMinimumSize` calls | 123 |
| `GridBagLayout` usages | 16 |
| `BorderLayout` usages | 683 |
| `BoxLayout` usages | 193 |
| `JScrollPane` usages | 71 |
| Explicit `AccessibleContext` usage | 0 |
| Tooltips | 23 |
| Explicit keyboard accelerators (`KeyStroke`/`InputMap`) | 0 |

#### Responsiveness by device class

| Device | Result | Notes |
|---|---|---|
| Desktop (1920×1080) | Good | Layout managers expand correctly |
| Laptop (1366×768) | **Problem** | 10 windows open at 1400×900, which exceeds the screen height |
| Tablet | Not supported | Desktop-only Swing application |
| Mobile | Not supported | Desktop-only Swing application |

#### Other UI findings

- Images: 22 files, 6.43 MB total; the two PNG banners account for 4.78 MB and
  dominate the repository size.
- Navigation is button-driven from dashboards; there is no global menu or
  breadcrumb trail.
- Forms include validation for required fields, password rules, Gmail format,
  dates and numbers.
- The campus gallery reads `src/main/resources/images` as a **relative
  filesystem path**, so it is empty when the working directory is not the
  project root. This is a functional bug in packaged or differently launched
  runs.
- No unused CSS or JavaScript exists because there is no web frontend.

No UI redesign was performed.

---

## 6. University and third-party asset audit

| Asset group | Files | Classification | Concern |
|---|---|---|---|
| Login background | `Loginframe-bg.png` | University-owned / potentially university-owned | Official crest, name, tagline and campus photograph |
| Dashboard banner | `Dsbanner.png` | University-owned / potentially university-owned | Official crest, name, motto and campus photograph |
| Campus gallery | `ds1.jpg` … `ds20.jpg` | University-owned or unknown | Photographs of identifiable university buildings; no provenance metadata |
| Architecture/workflow diagrams | 6 PNG files in `docs/screenshots` | Created by the author | No third-party artwork |

Neither PNG contains a licence or copyright field. No EXIF copyright, artist or
source metadata was found in the photographs.

**Recommendation:** obtain written permission or replace all 22 institutional
images before public publication. They were not deleted or replaced because
that requires the owner's decision and may break the current visual identity.

Full inventory: [`third-party-assets.md`](third-party-assets.md).

---

## 7. Security and credential audit

### 7.1 Credentials found

| Location | Content | Tracked by Git? | Action taken |
|---|---|---|---|
| `src/main/java/com/examoraa/util/DBConnection.java` | Hard-coded MySQL password (before audit) | Was about to be tracked | Refactored to read external configuration |
| `config/db.properties` | Local MySQL password | **No** — ignored | Created for local use; never committed |
| `.idea/dataSources.local.xml` | MySQL username `root`, encrypted secret storage | **No** — `.idea/` ignored | Left untouched |
| Git history | No password found (`git log -S` returned nothing) | — | No history rewrite needed |
| Source code | No API keys, tokens, SMTP credentials or JWT secrets | — | None found |
| Source code | No personal names, email addresses or phone numbers | — | None found |

### 7.2 Credential management changes

- `DBConnection` resolves credentials from environment variables, then
  `-Dexamorra.config`, then `config/db.properties` (working directory), then
  `<user.home>/.examorra/db.properties`, then safe defaults.
- The configuration file is read from the filesystem, not the classpath, so it
  is never packaged into the JAR.
- `config/db.properties` is git-ignored; `config/db.properties.example` is
  committed.
- `.env.example` documents the environment variable names.
- `.gitignore` excludes `.env`, `.env.*`, `db.properties`, `.idea/`, build
  output, logs, crash dumps, archives, private keys and data dumps.

### 7.3 Application security findings

| Severity | Finding |
|---|---|
| High | Passwords are stored and compared as plain text |
| High | No session or token model; frames trust the username passed to them |
| Medium | Administrator login is disabled in `LoginFrame`; admin frames are reachable only by running their `main` methods |
| Medium | `ATTENDANCE_OFFICER` role has no login route |
| Medium | No OTP, email verification, rate limiting or lockout |
| Medium | Full-screen exam restrictions cannot block OS shortcuts (Alt+Tab, Win, Task Manager, screenshots) |
| Low | Diagnostics use `printStackTrace()` to the console; no logging framework |
| Low | No connection pooling; a new connection per operation |
| Low | JDBC TLS is not configured |
| Good | 149 parameterised `PreparedStatement` usages; one raw `Statement` executes a constant session setting |
| Good | Transactions with rollback for multi-table writes |
| Good | `isAttemptSubmitted` fails closed |

### 7.4 Credential rotation

The database password was present in the working tree before this audit but
**was never committed** to Git. If the project folder or source was shared with
anyone, rotate the MySQL password. If it was never shared, rotation is optional
but recommended.

---

## 8. Licence and copyright

- A custom proprietary licence was added in `LICENSE`.
- Copyright: **2026 Anex. All Rights Reserved.**
- The licence permits viewing, downloading and local personal evaluation, and
  prohibits modification, derivative works, redistribution, resale, commercial
  exploitation, ownership claims and removal of notices.
- It explicitly does not grant rights to third-party libraries, images,
  trademarks or institutional branding.
- It is not an OSI-approved open-source licence and does not override GitHub's
  terms or third-party licences.

---

## 9. Documentation produced

| File | Purpose |
|---|---|
| `README.md` | Full project documentation, setup, security, limitations, licence and disclaimer |
| `LICENSE` | Custom proprietary licence |
| `.env.example` | Environment variable template |
| `database/schema.sql` | 22-table schema, no data |
| `database/seed.sql` | Reference data only (departments, years, semesters, courses) |
| `database/README.md` | Database setup and first-account instructions |
| `docs/architecture.md` | Architecture, packages, data model, transactions |
| `docs/installation.md` | IntelliJ and VS Code setup, database, troubleshooting |
| `docs/third-party-assets.md` | Asset inventory and ownership classification |
| `docs/screenshots/*.png` | Six author-created diagrams |
| `docs/audit.md` | This document |

---

## 10. Files created or modified

### Created

- `README.md`
- `LICENSE`
- `.env.example`
- `database/schema.sql`
- `database/seed.sql`
- `database/README.md`
- `docs/architecture.md`
- `docs/installation.md`
- `docs/third-party-assets.md`
- `docs/audit.md`
- `docs/screenshots/` (6 PNG files)

### Modified

- `src/main/java/com/examoraa/util/DBConnection.java` — externalised credentials
- `.gitignore` — secrets, IDE files, logs, dumps, keys
- `config/db.properties` — real local credentials, moved outside Maven
  resources; git-ignored and never packaged
- `config/db.properties.example` — safe template outside Maven resources

### Not modified

- All UI, DAO, model and utility classes other than `DBConnection`
- `pom.xml`
- All 22 image assets
- Database schema and data
- Application behaviour

---

## 11. Verification log

| Check | Command / method | Result |
|---|---|---|
| Java version | `java -version` | 25.0.4 |
| Maven version | `mvn -version` | 3.9.16 |
| Clean compile | `mvn clean compile` | Pass |
| Tests | `mvn test` | Pass, 0 tests |
| Package | `mvn package -DskipTests` | Pass, thin JAR |
| Resources copied | `target/classes/db.properties`, `target/classes/images` | Present (22 images) |
| Database connection | JDBC smoke test through `DBConnection` | Connected to `examoraa` (MySQL 8.0.46) |
| Runtime launch | `java -cp ... com.examoraa.ui.LoginFrame` | Login window opened and stayed alive; only a harmless FlatLaf JDK 25 native-access warning |
| Schema import | Import into temporary database | Pass, 22 tables |
| Seed import | Import into temporary database | Pass, 2 departments / 4 semesters / 8 courses |
| Secret scan (working tree) | Search for the known password | Not found in tracked files |
| Secret scan (history) | `git log --all -S` | Not found |
| Ignore rules | `git check-ignore` | `db.properties`, `.idea/`, `.env`, `*.zip` ignored |
| New documentation links | Local link check | All resolve |
| README accuracy | Cross-checked against source and schema | Verified except items listed below |

Temporary test databases were dropped after verification.

---

## 12. Remaining issues and recommended actions

### Before making the repository public

1. **Resolve image ownership** — replace or obtain permission for
   `Loginframe-bg.png`, `Dsbanner.png` and `ds1.jpg`–`ds20.jpg`.
2. **Rotate the database password** if the folder was ever shared.
3. **Review the pending files** (`README.md`, `LICENSE`, `.env.example`,
   `database/`, `docs/`) and commit them yourself.
4. **Remove the stray archive** `src/main/java/com/examoraa.zip` (ignored, but
   unnecessary).

### Recommended engineering work

5. Hash passwords.
6. Wire or remove the administrator login.
7. Add a service layer and custom exceptions.
8. Add JUnit tests.
9. Add connection pooling.
10. Add a logging framework.
11. Fix the gallery to use classpath resources.
12. Reduce window sizes or add scrolling for 1366×768 laptops.
13. Optimise the two large PNG banners.

### Documentation note

The brief provided at the start of this audit described the frontend as HTML5,
CSS3 and JavaScript. That is not accurate for this repository. The README and
this audit document the actual Java Swing implementation instead of inventing a
web frontend.

---

## 13. Publication status

**READY WITH WARNINGS**

Reasons:

- The project compiles, packages, connects to MySQL, and the database scripts
  import cleanly.
- Credentials are externalised and Git history is clean.
- The licence, README, disclaimer and asset inventory are in place.
- **Warning:** the 22 institutional images are not cleared for public
  redistribution. Public visibility should wait until they are replaced or
  permission is obtained.
- **Warning:** passwords are stored in plain text and the administrator login
  is disabled; these are acceptable for a learning project only if documented,
  which they are.

No commit, push, history rewrite or visibility change was performed after the
audit instructions were received.

---

## 14. Final publication preparation (second phase)

**Date:** 15 December 2026

### Changes completed

- Moved real database configuration out of Maven resources to
  `config/db.properties` (filesystem only, git-ignored, never packaged).
- Reworked `DBConnection` to resolve credentials from environment variables,
  `-Dexamorra.config`, `config/db.properties` and
  `<user.home>/.examorra/db.properties`, in that order.
- Deleted `src/main/resources/db.properties` and
  `src/main/resources/db.properties.example` so the built JAR contains no
  configuration file.
- Rewrote `README.md` for the private-source / public-documentation split.
- Added `public-documentation/` with a self-contained academic package and six
  author-created diagrams; no UI screenshots or institutional imagery.
- Updated `.gitignore`, `.env.example`, `docs/installation.md`,
  `database/README.md` and this audit for the new configuration location.

### Verification

| Check | Result |
|---|---|
| `mvn clean compile` | Pass |
| `mvn test` | Pass, 0 tests |
| `mvn package -DskipTests` | Pass |
| JAR contains `db.properties` | No |
| JAR contains the database password | No |
| JDBC connection using external config | Pass, MySQL 8.0.46 |
| Application launch | Pass, login window opens |
| Secret in any Git commit | None |
| Real credentials tracked by Git | None |

### Publication outcome

The GitHub repository supplied by the owner,
`https://github.com/Anex77/Examorra`, reported **public** visibility with a
single initial `README.md` commit (`9989d82`). The original brief asked for a
private repository, and that conflict was raised with the owner before any push.

The owner reviewed the warning and chose to publish to the existing public
repository. The push was therefore performed with the remote kept **public**.

| Item | Value |
|---|---|
| Remote | `https://github.com/Anex77/Examorra.git` |
| Visibility | **Public** (owner decision) |
| Branch | `main` |
| Push type | Fast-forward merge, **no force-push** |
| Local commits published | `4f11f06`, `c05f103`, merge `afd4861` |
| Existing remote commit preserved | `9989d82` |
| Merge conflict | `README.md` add/add, resolved in favour of the project README |

Nothing was rewritten, deleted or force-pushed on the remote. No collaborator
was invited, no release or tag was created, and no GitHub Pages site was
enabled.

### Consequence of the public visibility

Because the repository is public:

- the Java source code is publicly readable and cloneable;
- the institutional branding and campus images are publicly accessible, even
  though they are **not** cleared for public redistribution;
- the intellectual-property protection now rests entirely on the custom
  proprietary licence, not on repository access control.

Credentials remain protected regardless of visibility: no real database
password exists in any commit, and none is packaged in the JAR.
