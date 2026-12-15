package com.examoraa.dao;

import com.examoraa.model.Student;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    /**
     * Gets the internal numeric student_id using username.
     */
    public int getStudentIdByUsername(String username) {

        String sql = """
                SELECT student_id
                FROM students
                WHERE username = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("student_id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    /**
     * Gets the complete Student object using username.
     */
    public Student getStudentByUsername(String username) {

        String sql = """
                SELECT
                    s.student_id,
                    s.student_code,
                    s.name,
                    s.email,
                    s.username,
                    s.department_id,
                    s.semester_id,
                    u.user_id,
                    u.password,
                    u.role
                FROM students s
                JOIN users u
                    ON s.username = u.username
                WHERE s.username = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Student(
                            resultSet.getInt("user_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password"),
                            resultSet.getString("role"),
                            resultSet.getInt("student_id"),
                            resultSet.getString("student_code"),
                            resultSet.getString("name"),
                            resultSet.getString("email"),
                            resultSet.getInt("department_id"),
                            resultSet.getInt("semester_id")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Gets course IDs eligible for a student.
     *
     * Eligibility:
     * Student department = Course department
     * AND
     * Student semester = Course semester
     */
    public List<Integer> getEligibleCourseIds(int studentId) {

        List<Integer> courseIds = new ArrayList<>();

        String sql = """
                SELECT c.course_id
                FROM students s
                JOIN courses c
                    ON s.department_id = c.department_id
                    AND s.semester_id = c.semester_id
                WHERE s.student_id = ?
                ORDER BY c.course_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    courseIds.add(resultSet.getInt("course_id"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courseIds;
    }

    /**
     * Gets the internal numeric student_id using student_code.
     */
    public int getStudentIdByStudentCode(String studentCode) {

        String sql = """
                SELECT student_id
                FROM students
                WHERE student_code = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentCode);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("student_id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    /**
     * Gets a complete Student object using student_code.
     */
    public Student getStudentByStudentCode(String studentCode) {

        String sql = """
                SELECT
                    s.student_id,
                    s.student_code,
                    s.name,
                    s.email,
                    s.username,
                    s.department_id,
                    s.semester_id,
                    u.user_id,
                    u.password,
                    u.role
                FROM students s
                JOIN users u
                    ON s.username = u.username
                WHERE s.student_code = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentCode);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Student(
                            resultSet.getInt("user_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password"),
                            resultSet.getString("role"),
                            resultSet.getInt("student_id"),
                            resultSet.getString("student_code"),
                            resultSet.getString("name"),
                            resultSet.getString("email"),
                            resultSet.getInt("department_id"),
                            resultSet.getInt("semester_id")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Checks whether a Student ID already exists.
     */
    public boolean studentCodeExists(String studentCode) {

        String sql = """
                SELECT 1
                FROM students
                WHERE student_code = ?
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentCode);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Generates the next Student ID for a department.
     */
    public String generateNextStudentCode(String departmentCode) {

        String prefix = "26" + departmentCode.toUpperCase();

        String sql = """
                SELECT student_code
                FROM students
                WHERE student_code LIKE ?
                ORDER BY student_code DESC
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, prefix + "%");

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    String lastCode = resultSet.getString("student_code");

                    String numberPart =
                            lastCode.substring(prefix.length());

                    int lastNumber = Integer.parseInt(numberPart);

                    int nextNumber = lastNumber + 1;

                    return prefix + String.format("%02d", nextNumber);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return prefix + "01";
    }
}