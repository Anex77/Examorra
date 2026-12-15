package com.examoraa.dao;

import com.examoraa.model.Attendance;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public List<Attendance> getAttendanceByCourseId(int courseId) {

        List<Attendance> attendanceList = new ArrayList<>();

        String sql = """
                SELECT
                    attendance_id,
                    student_id,
                    course_id,
                    total_classes,
                    attended_classes
                FROM attendance
                WHERE course_id = ?
                ORDER BY student_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    Attendance attendance =
                            new Attendance(
                                    resultSet.getInt("attendance_id"),
                                    resultSet.getInt("student_id"),
                                    resultSet.getInt("course_id"),
                                    resultSet.getInt("total_classes"),
                                    resultSet.getInt("attended_classes")
                            );

                    attendanceList.add(attendance);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return attendanceList;
    }

    public Attendance getAttendance(
            int studentId,
            int courseId
    ) {

        String sql = """
                SELECT
                    attendance_id,
                    student_id,
                    course_id,
                    total_classes,
                    attended_classes
                FROM attendance
                WHERE student_id = ?
                  AND course_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Attendance(
                            resultSet.getInt("attendance_id"),
                            resultSet.getInt("student_id"),
                            resultSet.getInt("course_id"),
                            resultSet.getInt("total_classes"),
                            resultSet.getInt("attended_classes")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean updateAttendance(
            int studentId,
            int courseId,
            int totalClasses,
            int attendedClasses
    ) {

        String sql = """
                UPDATE attendance
                SET total_classes = ?,
                    attended_classes = ?
                WHERE student_id = ?
                  AND course_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, totalClasses);
            statement.setInt(2, attendedClasses);
            statement.setInt(3, studentId);
            statement.setInt(4, courseId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}