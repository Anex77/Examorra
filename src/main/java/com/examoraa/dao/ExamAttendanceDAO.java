package com.examoraa.dao;

import com.examoraa.model.ExamAttendance;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExamAttendanceDAO {

    // =========================================================
    // GET ALL ATTENDANCE RECORDS FOR AN EXAM
    // =========================================================

    public List<ExamAttendance> getAttendanceByExamId(
            int examId
    ) {

        List<ExamAttendance> attendanceList =
                new ArrayList<>();

        String sql = """
                SELECT
                    ea.exam_attendance_id,
                    ea.exam_id,
                    ea.student_id,
                    s.name AS student_name,
                    ea.status,
                    ea.attendance_date
                FROM exam_attendance ea
                JOIN students s
                    ON ea.student_id = s.student_id
                WHERE ea.exam_id = ?
                ORDER BY s.student_id
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    attendanceList.add(
                            new ExamAttendance(
                                    resultSet.getInt(
                                            "exam_attendance_id"
                                    ),
                                    resultSet.getInt(
                                            "exam_id"
                                    ),
                                    resultSet.getInt(
                                            "student_id"
                                    ),
                                    resultSet.getString(
                                            "student_name"
                                    ),
                                    resultSet.getString(
                                            "status"
                                    ),
                                    resultSet.getDate(
                                            "attendance_date"
                                    ).toLocalDate()
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return attendanceList;
    }


    // =========================================================
    // CHECK WHETHER ATTENDANCE EXISTS
    // =========================================================

    public boolean attendanceExists(
            int examId,
            int studentId
    ) {

        String sql = """
                SELECT exam_attendance_id
                FROM exam_attendance
                WHERE exam_id = ?
                  AND student_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);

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


    // =========================================================
    // GET ATTENDANCE FOR ONE STUDENT
    // =========================================================

    public ExamAttendance getAttendance(
            int examId,
            int studentId
    ) {

        String sql = """
                SELECT
                    ea.exam_attendance_id,
                    ea.exam_id,
                    ea.student_id,
                    s.name AS student_name,
                    ea.status,
                    ea.attendance_date
                FROM exam_attendance ea
                JOIN students s
                    ON ea.student_id = s.student_id
                WHERE ea.exam_id = ?
                  AND ea.student_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return new ExamAttendance(
                            resultSet.getInt(
                                    "exam_attendance_id"
                            ),
                            resultSet.getInt(
                                    "exam_id"
                            ),
                            resultSet.getInt(
                                    "student_id"
                            ),
                            resultSet.getString(
                                    "student_name"
                            ),
                            resultSet.getString(
                                    "status"
                            ),
                            resultSet.getDate(
                                    "attendance_date"
                            ).toLocalDate()
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }


    // =========================================================
    // GET ATTENDANCE STATUS FOR ONE STUDENT
    // =========================================================

    public String getAttendanceStatus(
            int examId,
            int studentId
    ) {

        String sql = """
                SELECT status
                FROM exam_attendance
                WHERE exam_id = ?
                  AND student_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return resultSet.getString(
                            "status"
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }


    // =========================================================
    // CHECK WHETHER ATTENDANCE IS COMPLETE
    // =========================================================

    public boolean isAttendanceComplete(
            int examId
    ) {

        String sql = """
                SELECT COUNT(*) AS missing_count
                FROM exam_registrations er
                LEFT JOIN exam_attendance ea
                    ON er.exam_id = ea.exam_id
                    AND er.student_id = ea.student_id
                WHERE er.exam_id = ?
                  AND ea.exam_attendance_id IS NULL
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return resultSet.getInt(
                            "missing_count"
                    ) == 0;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }


    // =========================================================
    // SAVE OR UPDATE ATTENDANCE
    // =========================================================

    public boolean saveAttendance(
            int examId,
            int studentId,
            String status,
            LocalDate attendanceDate
    ) {

        String sql = """
                INSERT INTO exam_attendance
                    (
                        exam_id,
                        student_id,
                        status,
                        attendance_date
                    )
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    status = VALUES(status),
                    attendance_date = VALUES(attendance_date)
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);
            statement.setString(3, status);
            statement.setDate(
                    4,
                    java.sql.Date.valueOf(
                            attendanceDate
                    )
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }
}