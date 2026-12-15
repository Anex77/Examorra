package com.examoraa.dao;

import com.examoraa.util.DBConnection;
import com.examoraa.util.EmailValidator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean userExists(String username) {

        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // VALIDATE LOGIN
    // =====================================================

    public boolean validateLogin(
            String username,
            String password
    ) {

        String sql = """
                SELECT user_id
                FROM users
                WHERE username = ?
                AND password = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // GET USER ROLE
    // =====================================================

    public String getUserRole(
            String username,
            String password
    ) {

        String sql = """
                SELECT role
                FROM users
                WHERE username = ?
                AND password = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getString("role");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }


    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    /**
     * Changes the password of an existing user.
     *
     * The current password must match before the new
     * password is saved.
     *
     * Returns:
     *
     * true  -> password changed successfully
     * false -> current password incorrect or update failed
     */
    public boolean changePassword(
            String username,
            String currentPassword,
            String newPassword
    ) {

        String verifySql = """
                SELECT user_id
                FROM users
                WHERE username = ?
                AND password = ?
                """;

        String updateSql = """
                UPDATE users
                SET password = ?
                WHERE username = ?
                """;


        try (Connection connection =
                     DBConnection.getConnection()) {

            // -------------------------------------------------
            // VERIFY CURRENT PASSWORD
            // -------------------------------------------------

            try (PreparedStatement verifyStatement =
                         connection.prepareStatement(verifySql)) {

                verifyStatement.setString(
                        1,
                        username
                );

                verifyStatement.setString(
                        2,
                        currentPassword
                );


                try (ResultSet resultSet =
                             verifyStatement.executeQuery()) {

                    if (!resultSet.next()) {

                        return false;
                    }
                }
            }


            // -------------------------------------------------
            // UPDATE PASSWORD
            // -------------------------------------------------

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateSql)) {

                updateStatement.setString(
                        1,
                        newPassword
                );

                updateStatement.setString(
                        2,
                        username
                );


                int rowsUpdated =
                        updateStatement.executeUpdate();


                return rowsUpdated > 0;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }


    // =====================================================
    // CREATE STUDENT ACCOUNT
    // =====================================================

    /**
     * Creates a complete Student account.
     *
     * The generated Student ID becomes the username.
     *
     * Example:
     * 26MCA02
     *
     * Both the users and students records are created
     * inside one database transaction.
     */
    public String createStudentAccount(
            String name,
            String email,
            String password,
            int departmentId,
            String departmentCode,
            int semesterId
    ) {

        email = EmailValidator.normalize(email);

        if (!EmailValidator.isValidGmailAddress(email)) {
            return "INVALID_EMAIL";
        }

        String prefix =
                getStudentCodePrefix(
                        departmentCode
                );

        Connection connection = null;

        try {

            connection =
                    DBConnection.getConnection();

            connection.setAutoCommit(false);


            // -------------------------------------------------
            // CHECK EMAIL
            // -------------------------------------------------

            String emailCheckSql = """
                    SELECT user_id
                    FROM users u
                    JOIN students s
                        ON s.username = u.username
                    WHERE s.email = ?
                    LIMIT 1
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 emailCheckSql
                         )) {

                statement.setString(
                        1,
                        email
                );


                try (ResultSet resultSet =
                             statement.executeQuery()) {

                    if (resultSet.next()) {

                        connection.rollback();

                        return "EMAIL_EXISTS";
                    }
                }
            }


            // -------------------------------------------------
            // GENERATE NEXT STUDENT CODE
            // -------------------------------------------------

            String studentCode =
                    generateNextStudentCode(
                            connection,
                            prefix
                    );


            // -------------------------------------------------
            // CREATE USER
            // -------------------------------------------------

            String userSql = """
                    INSERT INTO users
                        (username, password, role)
                    VALUES
                        (?, ?, 'STUDENT')
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 userSql
                         )) {

                statement.setString(
                        1,
                        studentCode
                );

                statement.setString(
                        2,
                        password
                );

                statement.executeUpdate();
            }


            // -------------------------------------------------
            // CREATE STUDENT
            // -------------------------------------------------

            String studentSql = """
                    INSERT INTO students
                        (
                            student_code,
                            name,
                            email,
                            username,
                            department_id,
                            semester_id
                        )
                    VALUES
                        (?, ?, ?, ?, ?, ?)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 studentSql
                         )) {

                statement.setString(
                        1,
                        studentCode
                );

                statement.setString(
                        2,
                        name
                );

                statement.setString(
                        3,
                        email
                );

                statement.setString(
                        4,
                        studentCode
                );

                statement.setInt(
                        5,
                        departmentId
                );

                statement.setInt(
                        6,
                        semesterId
                );

                statement.executeUpdate();
            }


            connection.commit();

            return studentCode;

        } catch (SQLException e) {

            if (connection != null) {

                try {

                    connection.rollback();

                } catch (SQLException rollbackException) {

                    rollbackException.printStackTrace();
                }
            }


            if (e.getErrorCode() == 1062) {

                return "DUPLICATE";
            }


            e.printStackTrace();

            return "ERROR";

        } finally {

            if (connection != null) {

                try {

                    connection.setAutoCommit(true);

                    connection.close();

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // =====================================================
    // GENERATE NEXT STUDENT CODE
    // =====================================================

    /**
     * Generates the next Student ID.
     *
     * Example:
     *
     * Existing:
     * 26MCA01
     * 26MCA02
     *
     * New:
     * 26MCA03
     */
    private String generateNextStudentCode(
            Connection connection,
            String prefix
    ) throws SQLException {

        String sql = """
                SELECT student_code
                FROM students
                WHERE student_code LIKE ?
                ORDER BY CAST(
                    SUBSTRING(student_code, ?) AS UNSIGNED
                ) DESC
                LIMIT 1
                FOR UPDATE
                """;


        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    prefix + "%"
            );

            statement.setInt(
                    2,
                    prefix.length() + 1
            );


            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    String lastCode =
                            resultSet.getString(
                                    "student_code"
                            );


                    String numberPart =
                            lastCode.substring(
                                    prefix.length()
                            );


                    int lastNumber =
                            Integer.parseInt(
                                    numberPart
                            );


                    int nextNumber =
                            lastNumber + 1;


                    return prefix +
                            String.format(
                                    "%02d",
                                    nextNumber
                            );
                }
            }
        }


        return prefix + "01";
    }


    // =====================================================
    // GET STUDENT CODE PREFIX
    // =====================================================

    /**
     * Converts department code into the Student ID prefix.
     *
     * Example:
     * MCA -> 26MCA
     * MBA -> 26MBA
     */
    private String getStudentCodePrefix(
            String departmentCode
    ) {

        String yearCode =
                String.valueOf(
                        java.time.Year.now()
                                .getValue()
                ).substring(2);


        return yearCode +
                departmentCode.toUpperCase();
    }
}