package com.examoraa.dao;

import com.examoraa.model.ExamQuestion;
import com.examoraa.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExamAttemptDAO {

    // =========================================================
    // GET QUESTIONS FOR A MID-TERM EXAM
    // =========================================================

    public List<ExamQuestion> getQuestionsByExamId(int examId) {

        List<ExamQuestion> questions = new ArrayList<>();

        String sql = """
                SELECT
                    question_id,
                    exam_id,
                    question_text,
                    option_a,
                    option_b,
                    option_c,
                    option_d,
                    correct_option
                FROM exam_questions
                WHERE exam_id = ?
                ORDER BY question_id
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    questions.add(
                            new ExamQuestion(
                                    resultSet.getInt("question_id"),
                                    resultSet.getInt("exam_id"),
                                    resultSet.getString("question_text"),
                                    resultSet.getString("option_a"),
                                    resultSet.getString("option_b"),
                                    resultSet.getString("option_c"),
                                    resultSet.getString("option_d"),
                                    resultSet.getString("correct_option")
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return questions;
    }


    // =========================================================
    // CHECK WHETHER STUDENT IS REGISTERED
    // =========================================================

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
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, studentId);
            statement.setInt(2, examId);

            try (ResultSet resultSet = statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }


    // =========================================================
    // CHECK WHETHER ATTEMPT EXISTS
    // =========================================================

    public boolean attemptExists(
            int studentId,
            int examId
    ) {

        String sql = """
                SELECT attempt_id
                FROM exam_attempts
                WHERE student_id = ?
                  AND exam_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, studentId);
            statement.setInt(2, examId);

            try (ResultSet resultSet = statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }


    // =========================================================
    // GET ATTEMPT ID
    // =========================================================

    public int getAttemptId(
            int studentId,
            int examId
    ) {

        String sql = """
                SELECT attempt_id
                FROM exam_attempts
                WHERE student_id = ?
                  AND exam_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, studentId);
            statement.setInt(2, examId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getInt("attempt_id");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return -1;
    }


    // =========================================================
    // CHECK WHETHER ATTEMPT IS ALREADY SUBMITTED
    // =========================================================

    public boolean isAttemptSubmitted(
            int studentId,
            int examId
    ) {

        String sql = """
                SELECT submitted_at
                FROM exam_attempts
                WHERE student_id = ?
                  AND exam_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, studentId);
            statement.setInt(2, examId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getTimestamp(
                            "submitted_at"
                    ) != null;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }


    // =========================================================
    // CREATE NEW ATTEMPT
    // =========================================================

    public int createAttempt(
            int studentId,
            int examId
    ) {

        // Student must be registered first.

        if (!isStudentRegistered(studentId, examId)) {

            System.out.println(
                    "Student is not registered for this exam."
            );

            return -1;
        }

        // Prevent duplicate attempts.

        if (attemptExists(studentId, examId)) {

            return getAttemptId(studentId, examId);
        }

        String sql = """
                INSERT INTO exam_attempts
                    (
                        exam_id,
                        student_id
                    )
                VALUES (?, ?)
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);

            int affectedRows =
                    statement.executeUpdate();

            if (affectedRows == 0) {

                return -1;
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return -1;
    }


    // =========================================================
    // SAVE ONE ANSWER
    // =========================================================

    /*
     * Existing method kept so other parts of the project
     * that call saveAnswer(attemptId, questionId, option)
     * continue to work.
     *
     * The review flag remains unchanged.
     */

    public boolean saveAnswer(
            int attemptId,
            int questionId,
            String selectedOption
    ) {

        Boolean currentReviewState =
                getReviewState(
                        attemptId,
                        questionId
                );

        boolean markedForReview =
                currentReviewState != null
                        && currentReviewState;

        return saveAnswer(
                attemptId,
                questionId,
                selectedOption,
                markedForReview
        );
    }


    // =========================================================
    // SAVE ANSWER + REVIEW STATE
    // =========================================================

    public boolean saveAnswer(
            int attemptId,
            int questionId,
            String selectedOption,
            boolean markedForReview
    ) {

        // Once an attempt is submitted, its answers are final.

        if (isAttemptSubmitted(attemptId)) {

            return false;
        }

        if (
                selectedOption != null
                        &&
                        !selectedOption.equals("A")
                        &&
                        !selectedOption.equals("B")
                        &&
                        !selectedOption.equals("C")
                        &&
                        !selectedOption.equals("D")
        ) {

            return false;
        }

        String sql = """
                INSERT INTO exam_answers
                    (
                        attempt_id,
                        question_id,
                        selected_option,
                        marked_for_review
                    )
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    selected_option = VALUES(selected_option),
                    marked_for_review = VALUES(marked_for_review)
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, attemptId);
            statement.setInt(2, questionId);

            if (selectedOption == null) {

                statement.setNull(
                        3,
                        Types.CHAR
                );

            } else {

                statement.setString(
                        3,
                        selectedOption
                );
            }

            statement.setBoolean(
                    4,
                    markedForReview
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }


    // =========================================================
    // CHECK WHETHER ATTEMPT IS SUBMITTED (BY ATTEMPT ID)
    // =========================================================

    private boolean isAttemptSubmitted(int attemptId) {

        String sql = """
                SELECT submitted_at
                FROM exam_attempts
                WHERE attempt_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getTimestamp(
                            "submitted_at"
                    ) != null;
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            // Fail closed: never allow edits when the state is unknown.

            return true;
        }

        return false;
    }


    // =========================================================
    // GET ONE REVIEW STATE
    // =========================================================

    private Boolean getReviewState(
            int attemptId,
            int questionId
    ) {

        String sql = """
                SELECT marked_for_review
                FROM exam_answers
                WHERE attempt_id = ?
                  AND question_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, attemptId);
            statement.setInt(2, questionId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getBoolean(
                            "marked_for_review"
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }


    // =========================================================
    // GET SAVED ANSWERS
    // =========================================================

    public Map<Integer, String> getSavedAnswers(
            int attemptId
    ) {

        Map<Integer, String> answers =
                new HashMap<>();

        String sql = """
                SELECT
                    question_id,
                    selected_option
                FROM exam_answers
                WHERE attempt_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    answers.put(
                            resultSet.getInt(
                                    "question_id"
                            ),
                            resultSet.getString(
                                    "selected_option"
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return answers;
    }


    // =========================================================
    // GET SAVED REVIEW STATES
    // =========================================================

    public Map<Integer, Boolean> getSavedReviewStates(
            int attemptId
    ) {

        Map<Integer, Boolean> reviewStates =
                new HashMap<>();

        String sql = """
                SELECT
                    question_id,
                    marked_for_review
                FROM exam_answers
                WHERE attempt_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, attemptId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    reviewStates.put(
                            resultSet.getInt(
                                    "question_id"
                            ),
                            resultSet.getBoolean(
                                    "marked_for_review"
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return reviewStates;
    }


    // =========================================================
    // SUBMIT EXAM
    // =========================================================

    public int submitAttempt(
            int attemptId
    ) {

        String attemptSQL = """
                SELECT
                    attempt_id,
                    exam_id,
                    student_id,
                    submitted_at
                FROM exam_attempts
                WHERE attempt_id = ?
                """;

        String scoreSQL = """
                SELECT COUNT(*) AS correct_answers
                FROM exam_answers ea
                JOIN exam_questions eq
                    ON ea.question_id = eq.question_id
                WHERE ea.attempt_id = ?
                  AND ea.selected_option IS NOT NULL
                  AND UPPER(ea.selected_option)
                      = UPPER(eq.correct_option)
                """;

        String updateAttemptSQL = """
                UPDATE exam_attempts
                SET
                    submitted_at = CURRENT_TIMESTAMP,
                    score = ?
                WHERE attempt_id = ?
                  AND submitted_at IS NULL
                """;

        String resultSQL = """
                INSERT INTO results
                    (
                        student_id,
                        exam_id,
                        score,
                        total_questions,
                        verification_status
                    )
                VALUES (?, ?, ?, ?, 'VERIFIED')
                ON DUPLICATE KEY UPDATE
                    score = VALUES(score),
                    total_questions = VALUES(total_questions),
                    verification_status = 'VERIFIED'
                """;

        Connection connection = null;

        try {

            connection = DBConnection.getConnection();

            connection.setAutoCommit(false);

            int examId;
            int studentId;

            // -------------------------------------------------
            // GET ATTEMPT
            // -------------------------------------------------

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    attemptSQL
                            )
            ) {

                statement.setInt(1, attemptId);

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (!resultSet.next()) {

                        connection.rollback();

                        return -1;
                    }

                    if (
                            resultSet.getTimestamp(
                                    "submitted_at"
                            ) != null
                    ) {

                        connection.rollback();

                        return -2;
                    }

                    examId =
                            resultSet.getInt("exam_id");

                    studentId =
                            resultSet.getInt("student_id");
                }
            }


            // -------------------------------------------------
            // CALCULATE SCORE
            // -------------------------------------------------

            int correctAnswers = 0;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    scoreSQL
                            )
            ) {

                statement.setInt(1, attemptId);

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (resultSet.next()) {

                        correctAnswers =
                                resultSet.getInt(
                                        "correct_answers"
                                );
                    }
                }
            }


            // -------------------------------------------------
            // EVERY QUESTION = 2 MARKS
            // -------------------------------------------------

            int score =
                    correctAnswers * 2;


            // -------------------------------------------------
            // UPDATE ATTEMPT
            // -------------------------------------------------

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    updateAttemptSQL
                            )
            ) {

                statement.setInt(1, score);
                statement.setInt(2, attemptId);

                int updated =
                        statement.executeUpdate();

                if (updated == 0) {

                    connection.rollback();

                    return -2;
                }
            }


            // -------------------------------------------------
            // GET TOTAL MARKS
            // -------------------------------------------------

            int totalMarks = 0;

            String totalMarksSQL = """
                    SELECT total_marks
                    FROM exams
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    totalMarksSQL
                            )
            ) {

                statement.setInt(1, examId);

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (resultSet.next()) {

                        totalMarks =
                                resultSet.getInt(
                                        "total_marks"
                                );
                    }
                }
            }


            // -------------------------------------------------
            // SAVE RESULT
            // -------------------------------------------------

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    resultSQL
                            )
            ) {

                statement.setInt(1, studentId);
                statement.setInt(2, examId);
                statement.setInt(3, score);
                statement.setInt(4, totalMarks);

                statement.executeUpdate();
            }


            // -------------------------------------------------
            // COMMIT
            // -------------------------------------------------

            connection.commit();

            return score;

        } catch (SQLException e) {

            if (connection != null) {

                try {

                    connection.rollback();

                } catch (SQLException rollbackException) {

                    rollbackException.printStackTrace();
                }
            }

            e.printStackTrace();

            return -1;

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
}