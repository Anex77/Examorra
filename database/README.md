# Database setup

Examorra uses **MySQL 8.0** (verified against MySQL 8.0.46) with the schema
name `examoraa`.

Two SQL files are provided:

| File | Purpose | Contains personal data? |
|---|---|---|
| `schema.sql` | Creates the 22 application tables, keys and foreign keys. No rows. | No |
| `seed.sql` | Inserts the reference data required by the Sign Up screen and course screens. | No |

The live development database also contained nine `*_backup_*` tables created
during a one-off data migration. They are **not** part of the application
schema and are intentionally excluded from `schema.sql`.

## 1. Create the database

```sql
CREATE DATABASE examoraa
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;
```

## 2. Create an application user (recommended)

Do not run the application as `root`. Create a dedicated account:

```sql
CREATE USER 'examorra_app'@'localhost'
    IDENTIFIED BY 'replace_with_a_strong_password';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON examoraa.*
    TO 'examorra_app'@'localhost';

FLUSH PRIVILEGES;
```

## 3. Import schema and reference data

> **Warning:** `schema.sql` begins with `DROP TABLE IF EXISTS` statements (the
> standard `mysqldump` output). Import it only into a **new or empty** database.
> Running it against a database that already contains data will delete the
> existing tables.

From the project root:

```bash
mysql -u examorra_app -p examoraa < database/schema.sql
mysql -u examorra_app -p examoraa < database/seed.sql
```

Or, with the MySQL client already open:

```sql
USE examoraa;
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

Verify the import:

```sql
SELECT COUNT(*) FROM information_schema.tables
WHERE table_schema = 'examoraa' AND table_type = 'BASE TABLE';
-- expected: 22

SELECT COUNT(*) FROM departments;  -- expected: 2
SELECT COUNT(*) FROM semesters;    -- expected: 4
SELECT COUNT(*) FROM courses;      -- expected: 8
```

## 4. Point the application at the database

Either create `config/db.properties` from
`config/db.properties.example`:

```properties
db.url=jdbc:mysql://localhost:3306/examoraa
db.user=examorra_app
db.password=replace_with_a_strong_password
```

or set the environment variables `EXAMORRA_DB_URL`, `EXAMORRA_DB_USER` and
`EXAMORRA_DB_PASSWORD`. Environment variables take precedence.

## 5. Create the first accounts

The schema is delivered **without user rows**, so a fresh installation has no
accounts.

- **Student accounts** are created through the application's **Sign Up**
  screen. It inserts a row into `users` and a matching row into `students`
  inside one transaction.
- **Faculty accounts** must currently be inserted manually into `users` and
  `faculty`. Use the same username in both rows:

  ```sql
  INSERT INTO users (username, password, role)
  VALUES ('FAC001', 'temporary-password', 'FACULTY');

  INSERT INTO faculty (faculty_code, name, email, username)
  VALUES ('FAC001', 'Faculty Name', 'faculty@example.com', 'FAC001');
  ```

- **Administrator accounts** exist in the data model, but the login screen
  deliberately refuses the `ADMIN` role with the message
  *"Admin login is not available yet."* Creating an admin row will not open
  the admin dashboard. This is a known limitation documented in the README.

> Passwords are currently stored and compared as plain text. This is a known
> limitation of the project and must be addressed before any real deployment.

## 6. Resetting

To start again:

```sql
DROP DATABASE examoraa;
```

then repeat steps 1-3. Never run this against a database whose data you need.
