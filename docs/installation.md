# Installation and setup

This guide describes how to build and run Examorra from a fresh checkout. It
was written against the versions actually used by the project:

| Component | Verified version |
|---|---|
| Java | Eclipse Temurin JDK 25.0.4 |
| Maven | Apache Maven 3.9.16 |
| MySQL | 8.0.46 |
| IntelliJ IDEA | 2024+ (Ultimate or Community) |
| Visual Studio Code | Current stable |

> Examorra is a **desktop application**. It does not start a web server and it
> has no browser URL. A successful run opens a Swing window.

---

## 1. Install Java (JDK 25)

`pom.xml` sets `maven.compiler.source` and `maven.compiler.target` to **25**, so
an older JDK will fail with an "invalid target release" error.

1. Download Eclipse Temurin JDK 25 from <https://adoptium.net/>.
2. Run the installer and enable **Set JAVA_HOME variable** and **Add to PATH**.
3. Open a new terminal and verify:

```bash
java -version
```

Expected output begins with:

```
openjdk version "25.0.4" ...
```

If `JAVA_HOME` is not set, set it manually (Windows PowerShell, current user):

```powershell
[Environment]::SetEnvironmentVariable(
    "JAVA_HOME",
    "C:\Program Files\Eclipse Adoptium\jdk-25.0.4.7-hotspot",
    "User"
)
```

---

## 2. Install Maven

1. Download Apache Maven 3.9.x from <https://maven.apache.org/download.cgi>.
2. Extract it, for example to `C:\Apache\apache-maven-3.9.16`.
3. Add `C:\Apache\apache-maven-3.9.16\bin` to `PATH`.
4. Verify:

```bash
mvn -version
```

Expected: `Apache Maven 3.9.16` and `Java version: 25...`.

> IntelliJ IDEA and Visual Studio Code both bundle a Maven runner. A separate
> Maven installation is still recommended so the commands in this guide work.

---

## 3. Install MySQL and create the database

1. Install **MySQL 8.0** and remember the `root` password.
2. Follow [`database/README.md`](../database/README.md) to:
   - create the `examoraa` database;
   - create an application user;
   - import `database/schema.sql` (22 tables, no rows);
   - import `database/seed.sql` (departments, years, semesters, courses).
3. Verify:

```sql
USE examoraa;
SHOW TABLES;              -- 22 rows
SELECT COUNT(*) FROM departments;  -- 2
SELECT COUNT(*) FROM semesters;    -- 4
```

---

## 4. Configure credentials

`com.examoraa.util.DBConnection` resolves credentials in this order:

1. Environment variables `EXAMORRA_DB_URL`, `EXAMORRA_DB_USER`,
   `EXAMORRA_DB_PASSWORD`.
2. A file named by the `-Dexamorra.config=/path/to/db.properties` system
   property.
3. `config/db.properties`, relative to the working directory.
4. `<user.home>/.examorra/db.properties`.
5. Built-in defaults (`jdbc:mysql://localhost:3306/examoraa`, user `root`,
   empty password).

The configuration file is read from the **filesystem, not the classpath**, so
it is never packaged into the built JAR.

### Option A — `config/db.properties` (recommended for a single machine)

Create `config/db.properties` from `config/db.properties.example`:

```properties
db.url=jdbc:mysql://localhost:3306/examoraa
db.user=examorra_app
db.password=your_password
```

This file is listed in `.gitignore` and must never be committed.

### Option B — environment variables

Windows PowerShell (current session):

```powershell
$env:EXAMORRA_DB_URL = "jdbc:mysql://localhost:3306/examoraa"
$env:EXAMORRA_DB_USER = "examorra_app"
$env:EXAMORRA_DB_PASSWORD = "your_password"
```

macOS / Linux:

```bash
export EXAMORRA_DB_URL="jdbc:mysql://localhost:3306/examoraa"
export EXAMORRA_DB_USER="examorra_app"
export EXAMORRA_DB_PASSWORD="your_password"
```

Environment variables set in a terminal are **not** inherited by an IDE
launched from the desktop. Set them in the run configuration as described
below, or use `db.properties`.

---

## 5. IntelliJ IDEA (primary IDE)

1. Install IntelliJ IDEA from <https://www.jetbrains.com/idea/download/>.
2. Choose **File → Open** and select the project folder that contains
   `pom.xml` (`Examoraa`).
3. When prompted, choose **Trust Project**.
4. Wait for the Maven import to finish. The status bar shows progress.
5. Check the SDK:
   - **File → Project Structure → Project**;
   - set **SDK** to JDK 25;
   - set **Language level** to 25.
6. Reload Maven if dependencies are missing:
   - open the **Maven** tool window;
   - click **Reload All Maven Projects** (circular arrows).
7. Configure the database credentials:
   - **Run → Edit Configurations…**;
   - select the `LoginFrame` configuration;
   - add environment variables under **Environment variables**, or rely on
     `config/db.properties`.
8. Build:

```bash
mvn clean compile
```

9. Run:
   - open `src/main/java/com/examoraa/ui/LoginFrame.java`;
   - click the green ▶ gutter icon next to `main`;
   - or **Run → Run 'LoginFrame.main()'**.

The login window opens. Use **Sign Up** to create the first student account.

---

## 6. Visual Studio Code (alternative IDE)

1. Install Visual Studio Code from <https://code.visualstudio.com/>.
2. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`). It
   includes:
   - Language Support for Java by Red Hat;
   - Debugger for Java;
   - Test Runner for Java;
   - Maven for Java;
   - Project Manager for Java.
3. Open the project folder (**File → Open Folder**), not a single file.
4. Wait for the Java language server to import the Maven project. The
   **Java Projects** view appears in the Explorer.
5. Select the JDK:
   - open the Command Palette (`Ctrl+Shift+P`);
   - run **Java: Configure Java Runtime**;
   - choose JDK 25.
6. If the project is not recognised:
   - Command Palette → **Java: Clean Java Language Server Workspace**;
   - restart VS Code.
7. Dependencies are resolved from `pom.xml` automatically. To force a refresh,
   open the **Maven** view and click **Reload**.

### Running in VS Code

1. Open `src/main/java/com/examoraa/ui/LoginFrame.java`.
2. Click **Run** above `public static void main`.
3. To set environment variables, create `.vscode/launch.json`:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Examorra",
      "request": "launch",
      "mainClass": "com.examoraa.ui.LoginFrame",
      "projectName": "Examoraa",
      "env": {
        "EXAMORRA_DB_USER": "examorra_app",
        "EXAMORRA_DB_PASSWORD": "your_password"
      }
    }
  ]
}
```

`.vscode/` is ignored by git.

---

## 7. Maven commands

Run from the project root (the folder containing `pom.xml`):

| Command | Purpose |
|---|---|
| `mvn clean compile` | Delete `target/`, resolve dependencies, compile |
| `mvn test` | Run tests — currently there are none |
| `mvn package` | Produce `target/Examoraa-1.0-SNAPSHOT.jar` |

> `mvn package` creates a **thin JAR**: it does not bundle FlatLaf or the MySQL
> driver. It is not directly runnable with `java -jar`. Use the IDE, or add a
> shade/assembly plugin if you need a standalone JAR. That change is not part
> of the current project.

Dependencies are downloaded to the local Maven repository
(`%USERPROFILE%\.m2\repository`) on the first build.

---

## 8. Running the application

1. Start the MySQL service.
2. Make sure the database and reference data exist.
3. Run `com.examoraa.ui.LoginFrame`.
4. Create an account with **Sign Up** (students only), then log in.

There is no frontend URL to open. The "frontend" is the Swing window itself.

---

## 9. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `invalid target release: 25` | Maven is using an older JDK | Set `JAVA_HOME` to JDK 25 and restart the IDE/terminal |
| `Communications link failure` | MySQL is not running or the port is wrong | Start the MySQL service; verify `localhost:3306` |
| `Access denied for user ...` | Wrong username/password | Fix `db.properties` or the environment variables |
| `Unknown database 'examoraa'` | Database not created | Run the steps in `database/README.md` |
| `Cannot add or update a child row: a foreign key constraint fails` on Sign Up | `departments`/`semesters` are empty | Import `database/seed.sql` |
| `IllegalStateException: Background image not found` | Resources were not copied to `target/classes` | Run `mvn clean compile`, then run again |
| Campus gallery is empty | The gallery reads `src/main/resources/images` relative to the working directory | Run with the project root as the working directory |
| `Admin login is not available yet` | Intentional limitation | Use a student or faculty account |
| Window is larger than the screen | Several screens open at 1400×900 | Use a display of at least 1440×900, or resize/maximise |
| Maven cannot download dependencies | Proxy or offline mode | Configure Maven `settings.xml` or disable offline mode |
| `WARNING: A restricted method in java.lang.System has been called` | JDK 25 native-access warning from FlatLaf | Harmless; optionally add `--enable-native-access=ALL-UNNAMED` to the VM options |

---

## 10. First-run checklist

- [ ] JDK 25 selected
- [ ] `mvn clean compile` succeeds
- [ ] MySQL running
- [ ] `examoraa` database created
- [ ] `schema.sql` imported (22 tables)
- [ ] `seed.sql` imported (2 departments, 4 semesters, 8 courses)
- [ ] `db.properties` or environment variables configured
- [ ] `LoginFrame` starts
- [ ] Student account created through Sign Up
