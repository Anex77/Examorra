package com.examoraa.dao;

import com.examoraa.model.Result;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultDAO {

    private final ExamAttendanceDAO attendanceDAO;

    public ResultDAO() {

        attendanceDAO =
                new ExamAttendanceDAO();
    }

    // =========================================================
    // GET RESULT FOR ONE STUDENT AND ONE EXAM
    // =========================================================

    public Result getResult(
            int studentId,
            int examId
    ) {

        String sql = """
                SELECT
                    result_id,
                    student_id,
                    exam_id,
                    score,
                    total_questions,
                    verification_status
                FROM results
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

                if (resultSet.next()) {

                    return createResult(
                            resultSet
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // GET ALL RESULTS FOR AN EXAM
    // =========================================================

    public List<Result> getResultsByExamId(
            int examId
    ) {

        List<Result> results =
                new ArrayList<>();

        String sql = """
                SELECT
                    result_id,
                    student_id,
                    exam_id,
                    score,
                    total_questions,
                    verification_status
                FROM results
                WHERE exam_id = ?
                ORDER BY student_id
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

                    results.add(
                            createResult(
                                    resultSet
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return results;
    }

    // =========================================================
    // GET ALL RESULTS FOR A STUDENT
    // =========================================================

    public List<Result> getResultsByStudentId(
            int studentId
    ) {

        List<Result> results =
                new ArrayList<>();

        String sql = """
                SELECT
                    result_id,
                    student_id,
                    exam_id,
                    score,
                    total_questions,
                    verification_status
                FROM results
                WHERE student_id = ?
                ORDER BY exam_id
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

                    results.add(
                            createResult(
                                    resultSet
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return results;
    }

    // =========================================================
    // SAVE OR UPDATE MARKS
    // =========================================================

    public boolean saveResult(
            int studentId,
            int examId,
            int score,
            int totalMarks
    ) {

        // -----------------------------------------------------
        // CHECK WHETHER ATTENDANCE EXISTS
        // -----------------------------------------------------

        if (
                !attendanceDAO.attendanceExists(
                        examId,
                        studentId
                )
        ) {

            System.out.println(
                    "Marks cannot be saved: attendance has not been recorded."
            );

            return false;
        }

        // -----------------------------------------------------
        // CHECK ATTENDANCE STATUS
        // -----------------------------------------------------

        String attendanceStatus =
                attendanceDAO.getAttendanceStatus(
                        examId,
                        studentId
                );

        if (
                !"PRESENT".equalsIgnoreCase(
                        attendanceStatus
                )
        ) {

            System.out.println(
                    "Marks cannot be saved: student is absent."
            );

            return false;
        }

        // -----------------------------------------------------
        // VALIDATE MARKS
        // -----------------------------------------------------

        if (
                score < 0
                        || totalMarks <= 0
                        || score > totalMarks
        ) {

            return false;
        }

        // -----------------------------------------------------
        // INSERT OR UPDATE RESULT
        // -----------------------------------------------------

        String sql = """
                INSERT INTO results
                    (
                        student_id,
                        exam_id,
                        score,
                        total_questions,
                        verification_status
                    )
                VALUES (?, ?, ?, ?, 'PENDING')
                ON DUPLICATE KEY UPDATE
                    score = VALUES(score),
                    total_questions = VALUES(total_questions),
                    verification_status = 'PENDING'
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

            statement.setInt(
                    3,
                    score
            );

            statement.setInt(
                    4,
                    totalMarks
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // GET NUMBER OF MARKS WAITING FOR ADMIN APPROVAL
    // =========================================================

    public int getPendingResultsCount() {

        String sql = """
                SELECT COUNT(*)
                FROM results r
                JOIN exam_attendance ea
                    ON r.exam_id = ea.exam_id
                    AND r.student_id = ea.student_id
                WHERE r.verification_status = 'PENDING'
                  AND ea.status = 'PRESENT'
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            if (resultSet.next()) {

                return resultSet.getInt(1);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }

    // =========================================================
    // VERIFY ONE RESULT
    // =========================================================

    public boolean verifyResult(
            int resultId
    ) {

        String sql = """
                UPDATE results r
                SET r.verification_status = 'VERIFIED'
                WHERE r.result_id = ?
                  AND r.verification_status = 'PENDING'
                  AND EXISTS (
                      SELECT 1
                      FROM exam_attendance ea
                      WHERE ea.exam_id = r.exam_id
                        AND ea.student_id = r.student_id
                        AND ea.status = 'PRESENT'
                  )
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    resultId
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // VERIFY SELECTED RESULTS
    // =========================================================

    public int verifyResults(
            List<Integer> resultIds
    ) {

        if (
                resultIds == null
                        || resultIds.isEmpty()
        ) {

            return 0;
        }

        String sql = """
                UPDATE results r
                SET r.verification_status = 'VERIFIED'
                WHERE r.result_id = ?
                  AND r.verification_status = 'PENDING'
                  AND EXISTS (
                      SELECT 1
                      FROM exam_attendance ea
                      WHERE ea.exam_id = r.exam_id
                        AND ea.student_id = r.student_id
                        AND ea.status = 'PRESENT'
                  )
                """;

        int verifiedCount = 0;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            for (
                    Integer resultId :
                    resultIds
            ) {

                if (resultId == null) {
                    continue;
                }

                statement.setInt(
                        1,
                        resultId
                );

                if (
                        statement.executeUpdate()
                                > 0
                ) {

                    verifiedCount++;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return verifiedCount;
    }

    // =========================================================
    // VERIFY ALL RESULTS FOR AN EXAM
    // =========================================================

    public int verifyResultsForExam(
            int examId
    ) {

        String sql = """
                UPDATE results r
                SET r.verification_status = 'VERIFIED'
                WHERE r.exam_id = ?
                  AND r.verification_status = 'PENDING'
                  AND EXISTS (
                      SELECT 1
                      FROM exam_attendance ea
                      WHERE ea.exam_id = r.exam_id
                        AND ea.student_id = r.student_id
                        AND ea.status = 'PRESENT'
                  )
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

            return statement.executeUpdate();

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }

    // =========================================================
    // CHECK WHETHER RESULT EXISTS
    // =========================================================

    public boolean resultExists(
            int studentId,
            int examId
    ) {

        String sql = """
                SELECT result_id
                FROM results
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

    // =========================================================
    // CREATE RESULT OBJECT
    // =========================================================

    private Result createResult(
            ResultSet resultSet
    ) throws SQLException {

        return new Result(
                resultSet.getInt(
                        "result_id"
                ),
                resultSet.getInt(
                        "student_id"
                ),
                resultSet.getInt(
                        "exam_id"
                ),
                resultSet.getInt(
                        "score"
                ),
                resultSet.getInt(
                        "total_questions"
                ),
                resultSet.getString(
                        "verification_status"
                )
        );
    }
}