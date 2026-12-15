package com.examoraa.dao;

import com.examoraa.model.Exam;
import com.examoraa.model.SeatingArrangement;
import com.examoraa.model.Student;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.List;

public class ExamDAO {


    // =====================================================
    // GET ALL EXAMS
    // =====================================================

    public List<Exam> getAllExams() {

        List<Exam> exams =
                new ArrayList<>();


        String sql = """
                SELECT
                    exam_id,
                    exam_name,
                    exam_type,
                    course_id,
                    total_marks,
                    exam_date,
                    start_time,
                    duration,
                    registration_deadline,
                    status,
                    hall_id
                FROM exams
                ORDER BY exam_date, start_time
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Exam exam =
                        new Exam(

                                resultSet.getInt(
                                        "exam_id"
                                ),

                                resultSet.getString(
                                        "exam_name"
                                ),

                                resultSet.getString(
                                        "exam_type"
                                ),

                                resultSet.getInt(
                                        "course_id"
                                ),

                                resultSet.getInt(
                                        "total_marks"
                                ),

                                resultSet.getObject(
                                        "exam_date",
                                        LocalDate.class
                                ),

                                resultSet.getObject(
                                        "start_time",
                                        LocalTime.class
                                ),

                                resultSet.getInt(
                                        "duration"
                                ),

                                resultSet.getObject(
                                        "registration_deadline",
                                        LocalDate.class
                                ),

                                resultSet.getString(
                                        "status"
                                ),

                                (Integer) resultSet.getObject(
                                        "hall_id"
                                )
                        );


                exams.add(exam);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return exams;
    }


    // =====================================================
    // GET EXAM BY ID
    // =====================================================

    public Exam getExamById(
            int examId
    ) {

        String sql = """
                SELECT
                    exam_id,
                    exam_name,
                    exam_type,
                    course_id,
                    total_marks,
                    exam_date,
                    start_time,
                    duration,
                    registration_deadline,
                    status,
                    hall_id
                FROM exams
                WHERE exam_id = ?
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    examId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return new Exam(

                            resultSet.getInt(
                                    "exam_id"
                            ),

                            resultSet.getString(
                                    "exam_name"
                            ),

                            resultSet.getString(
                                    "exam_type"
                            ),

                            resultSet.getInt(
                                    "course_id"
                            ),

                            resultSet.getInt(
                                    "total_marks"
                            ),

                            resultSet.getObject(
                                    "exam_date",
                                    LocalDate.class
                            ),

                            resultSet.getObject(
                                    "start_time",
                                    LocalTime.class
                            ),

                            resultSet.getInt(
                                    "duration"
                            ),

                            resultSet.getObject(
                                    "registration_deadline",
                                    LocalDate.class
                            ),

                            resultSet.getString(
                                    "status"
                            ),

                            (Integer) resultSet.getObject(
                                    "hall_id"
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return null;
    }


    // =====================================================
    // CHECK STUDENT REGISTRATION
    // =====================================================

    public boolean isStudentRegistered(
            int studentId,
            int examId
    ) {

        String sql = """
                SELECT registration_id
                FROM exam_registrations
                WHERE student_id = ?
                AND exam_id = ?
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    studentId
            );

            statement.setInt(
                    2,
                    examId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return false;
    }


    // =====================================================
    // REGISTER STUDENT FOR EXAM
    // =====================================================

    public boolean registerStudentForExam(
            int studentId,
            int examId
    ) {

        /*
         * A student can register only when:
         *
         * Student Department = Course Department
         * AND
         * Student Semester = Course Semester
         *
         * This prevents students from another semester or
         * department from registering for the exam.
         */

        String eligibilitySql = """
                SELECT 1
                FROM students s
                JOIN exams e
                    ON e.exam_id = ?
                JOIN courses c
                    ON c.course_id = e.course_id
                WHERE s.student_id = ?
                AND s.department_id = c.department_id
                AND s.semester_id = c.semester_id
                """;


        String insertSql = """
                INSERT INTO exam_registrations (
                    student_id,
                    exam_id,
                    registration_date
                )
                VALUES (?, ?, CURDATE())
                """;


        try (
                Connection connection =
                        DBConnection.getConnection()
        ) {

            // -------------------------------------------------
            // CHECK ELIGIBILITY
            // -------------------------------------------------

            try (
                    PreparedStatement eligibilityStatement =
                            connection.prepareStatement(
                                    eligibilitySql
                            )
            ) {

                eligibilityStatement.setInt(
                        1,
                        examId
                );

                eligibilityStatement.setInt(
                        2,
                        studentId
                );


                try (
                        ResultSet resultSet =
                                eligibilityStatement
                                        .executeQuery()
                ) {

                    if (!resultSet.next()) {

                        // Student does not belong to the
                        // exam's department/semester.

                        return false;
                    }
                }
            }


            // -------------------------------------------------
            // INSERT REGISTRATION
            // -------------------------------------------------

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    insertSql
                            )
            ) {

                statement.setInt(
                        1,
                        studentId
                );

                statement.setInt(
                        2,
                        examId
                );


                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return false;
    }


    // =====================================================
    // REGISTERED EXAMS
    // =====================================================

    public List<Exam> getRegisteredExamsByStudentId(
            int studentId
    ) {

        List<Exam> exams =
                new ArrayList<>();


        String sql = """
                SELECT
                    e.exam_id,
                    e.exam_name,
                    e.exam_type,
                    e.course_id,
                    e.total_marks,
                    e.exam_date,
                    e.start_time,
                    e.duration,
                    e.registration_deadline,
                    e.status,
                    e.hall_id
                FROM exams e
                JOIN exam_registrations er
                    ON e.exam_id = er.exam_id
                WHERE er.student_id = ?
                ORDER BY
                    e.exam_date,
                    e.start_time
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    studentId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    Exam exam =
                            new Exam(

                                    resultSet.getInt(
                                            "exam_id"
                                    ),

                                    resultSet.getString(
                                            "exam_name"
                                    ),

                                    resultSet.getString(
                                            "exam_type"
                                    ),

                                    resultSet.getInt(
                                            "course_id"
                                    ),

                                    resultSet.getInt(
                                            "total_marks"
                                    ),

                                    resultSet.getObject(
                                            "exam_date",
                                            LocalDate.class
                                    ),

                                    resultSet.getObject(
                                            "start_time",
                                            LocalTime.class
                                    ),

                                    resultSet.getInt(
                                            "duration"
                                    ),

                                    resultSet.getObject(
                                            "registration_deadline",
                                            LocalDate.class
                                    ),

                                    resultSet.getString(
                                            "status"
                                    ),

                                    (Integer) resultSet.getObject(
                                            "hall_id"
                                    )
                            );


                    exams.add(exam);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return exams;
    }


    // =====================================================
    // REGISTERED STUDENTS
    // =====================================================

    public List<Student> getRegisteredStudentsByExamId(
            int examId
    ) {

        List<Student> students =
                new ArrayList<>();


        /*
         * The JOIN with courses makes the exam's academic
         * requirements explicit.
         *
         * Only students whose:
         *
         * department_id = course.department_id
         * AND
         * semester_id   = course.semester_id
         *
         * are returned.
         *
         * This also protects the Faculty screen from displaying
         * an invalid old registration if one exists in the DB.
         */

        String sql = """
                SELECT
                    s.student_id,
                    s.student_code,
                    s.name,
                    s.email,
                    s.username,
                    s.department_id,
                    s.semester_id,

                    d.department_name,

                    sem.semester_name,

                    u.user_id,
                    u.password,
                    u.role

                FROM students s

                JOIN exam_registrations er
                    ON s.student_id = er.student_id

                JOIN exams e
                    ON er.exam_id = e.exam_id

                JOIN courses c
                    ON e.course_id = c.course_id

                JOIN departments d
                    ON s.department_id = d.department_id

                JOIN semesters sem
                    ON s.semester_id = sem.semester_id

                JOIN users u
                    ON s.username = u.username

                WHERE er.exam_id = ?

                AND s.department_id = c.department_id

                AND s.semester_id = c.semester_id

                ORDER BY s.name
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    examId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    Student student =
                            new Student(

                                    resultSet.getInt(
                                            "user_id"
                                    ),

                                    resultSet.getString(
                                            "username"
                                    ),

                                    resultSet.getString(
                                            "password"
                                    ),

                                    resultSet.getString(
                                            "role"
                                    ),

                                    resultSet.getInt(
                                            "student_id"
                                    ),

                                    resultSet.getString(
                                            "student_code"
                                    ),

                                    resultSet.getString(
                                            "name"
                                    ),

                                    resultSet.getString(
                                            "email"
                                    ),

                                    resultSet.getInt(
                                            "department_id"
                                    ),

                                    resultSet.getInt(
                                            "semester_id"
                                    ),

                                    resultSet.getString(
                                            "department_name"
                                    ),

                                    resultSet.getString(
                                            "semester_name"
                                    )
                            );


                    students.add(
                            student
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return students;
    }


    // =====================================================
    // SEATING ARRANGEMENTS
    // =====================================================

    public List<SeatingArrangement>
    getSeatingArrangementsByExamId(
            int examId
    ) {

        List<SeatingArrangement>
                seatingArrangements =
                new ArrayList<>();


        String sql = """
                SELECT
                    sa.seating_id,
                    sa.exam_id,
                    sa.student_id,
                    s.name,
                    sa.seat_number,
                    sa.room_number
                FROM seating_arrangements sa
                JOIN students s
                    ON sa.student_id = s.student_id
                WHERE sa.exam_id = ?
                ORDER BY
                    sa.room_number,
                    sa.seat_number
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    examId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    SeatingArrangement
                            seatingArrangement =
                            new SeatingArrangement(

                                    resultSet.getInt(
                                            "seating_id"
                                    ),

                                    resultSet.getInt(
                                            "exam_id"
                                    ),

                                    resultSet.getInt(
                                            "student_id"
                                    ),

                                    resultSet.getString(
                                            "name"
                                    ),

                                    resultSet.getString(
                                            "seat_number"
                                    ),

                                    resultSet.getString(
                                            "room_number"
                                    )
                            );


                    seatingArrangements.add(
                            seatingArrangement
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return seatingArrangements;
    }


    // =====================================================
    // FACULTY ASSIGNED EXAMS
    // =====================================================

    public List<Exam> getAssignedExamsByFacultyId(
            int facultyId
    ) {

        List<Exam> exams =
                new ArrayList<>();


        /*
         * Faculty assignment is handled directly at the
         * exam level.
         *
         * Only Semester Examination exams are shown
         * in the Faculty module.
         *
         * Mid-Term Examination is handled by Admin
         * and the Student online-exam module.
         */

        String sql = """
                SELECT
                    e.exam_id,
                    e.exam_name,
                    e.exam_type,
                    e.course_id,
                    e.total_marks,
                    e.exam_date,
                    e.start_time,
                    e.duration,
                    e.registration_deadline,
                    e.status,
                    e.hall_id
                FROM exams e
                WHERE e.assigned_faculty_id = ?
                AND e.exam_type = 'Semester Examination'
                ORDER BY
                    e.exam_date,
                    e.start_time
                """;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    facultyId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    Exam exam =
                            new Exam(

                                    resultSet.getInt(
                                            "exam_id"
                                    ),

                                    resultSet.getString(
                                            "exam_name"
                                    ),

                                    resultSet.getString(
                                            "exam_type"
                                    ),

                                    resultSet.getInt(
                                            "course_id"
                                    ),

                                    resultSet.getInt(
                                            "total_marks"
                                    ),

                                    resultSet.getObject(
                                            "exam_date",
                                            LocalDate.class
                                    ),

                                    resultSet.getObject(
                                            "start_time",
                                            LocalTime.class
                                    ),

                                    resultSet.getInt(
                                            "duration"
                                    ),

                                    resultSet.getObject(
                                            "registration_deadline",
                                            LocalDate.class
                                    ),

                                    resultSet.getString(
                                            "status"
                                    ),

                                    (Integer) resultSet.getObject(
                                            "hall_id"
                                    )
                            );


                    exams.add(exam);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return exams;
    }
}