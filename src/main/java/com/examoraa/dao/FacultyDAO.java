package com.examoraa.dao;

import com.examoraa.model.Faculty;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FacultyDAO {

    public Faculty getFacultyByUsername(String username) {

        String sql = """
                SELECT
                    f.faculty_id,
                    f.name,
                    f.email,
                    f.username,
                    u.user_id,
                    u.password,
                    u.role
                FROM faculty f
                JOIN users u
                    ON f.username = u.username
                WHERE f.username = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Faculty(
                            resultSet.getInt("user_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password"),
                            resultSet.getString("role"),
                            resultSet.getInt("faculty_id"),
                            resultSet.getString("name"),
                            resultSet.getString("email")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ================= GET FACULTY ID =================

    public int getFacultyIdByUsername(String username) {

        String sql = """
                SELECT faculty_id
                FROM faculty
                WHERE username = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getInt(
                            "faculty_id"
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }
}