-- Examorra reference data
-- ---------------------------------------------------------------------------
-- These rows are the minimum reference data required by the application:
--   * departments  - selected on the Sign Up screen and stored on students
--   * years        - parent of semesters
--   * semesters    - selected on the Sign Up screen and stored on students
--   * courses      - used by course, attendance and faculty screens
--
-- The values below were exported from the reference database used during
-- development. They contain no personal data.
--
-- Import AFTER database/schema.sql:
--   mysql -u <user> -p examoraa < database/seed.sql
--
-- The statements are idempotent: re-running them updates the same rows
-- instead of failing on duplicate primary keys.
-- ---------------------------------------------------------------------------

INSERT INTO `departments` (`department_id`, `department_code`, `department_name`)
VALUES
    (1, 'MCA', 'Master of Computer Application'),
    (2, 'MBA', 'Master of Business Administration')
ON DUPLICATE KEY UPDATE
    `department_code` = VALUES(`department_code`),
    `department_name` = VALUES(`department_name`);

INSERT INTO `years` (`year_id`, `year_name`)
VALUES
    (1, '1st Year'),
    (2, '2nd Year')
ON DUPLICATE KEY UPDATE
    `year_name` = VALUES(`year_name`);

INSERT INTO `semesters` (`semester_id`, `semester_name`, `year_id`)
VALUES
    (1, 'Semester 1', 1),
    (2, 'Semester 2', 1),
    (3, 'Semester 3', 2),
    (4, 'Semester 4', 2)
ON DUPLICATE KEY UPDATE
    `semester_name` = VALUES(`semester_name`),
    `year_id` = VALUES(`year_id`);

INSERT INTO `courses` (`course_id`, `course_code`, `course_name`, `department_id`, `semester_id`)
VALUES
    (1, 'MCA501', 'Advanced Database Management Systems', 1, 2),
    (2, 'MCA502', 'Java Programming', 1, 2),
    (3, 'MCA601', 'Cloud Computing', 1, 4),
    (4, 'MCA602', 'Software Engineering', 1, 4),
    (5, 'MBA501', 'Financial Management', 2, 2),
    (6, 'MBA502', 'Marketing Management', 2, 2),
    (7, 'MBA601', 'Strategic Management', 2, 4),
    (8, 'MBA602', 'Business Analytics', 2, 4)
ON DUPLICATE KEY UPDATE
    `course_code` = VALUES(`course_code`),
    `course_name` = VALUES(`course_name`),
    `department_id` = VALUES(`department_id`),
    `semester_id` = VALUES(`semester_id`);
