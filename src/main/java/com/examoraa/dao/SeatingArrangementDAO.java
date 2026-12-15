package com.examoraa.dao;

import com.examoraa.model.ExamHall;
import com.examoraa.model.SeatingArrangement;
import com.examoraa.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SeatingArrangementDAO {

    // =============================================================
    // GET ROOMS
    // =============================================================

    public List<ExamHall> getAllRooms() {

        List<ExamHall> rooms = new ArrayList<>();

        String sql = """
                SELECT
                    hall_id,
                    hall_name,
                    room_number,
                    capacity
                FROM exam_halls
                ORDER BY CAST(room_number AS UNSIGNED)
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql);
                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                rooms.add(
                        new ExamHall(
                                resultSet.getInt("hall_id"),
                                resultSet.getString("hall_name"),
                                resultSet.getString("room_number"),
                                resultSet.getInt("capacity")
                        )
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return rooms;
    }


    // =============================================================
    // COUNT REGISTERED STUDENTS
    // =============================================================

    public int getRegisteredStudentCount(int examId) {

        String sql = """
                SELECT COUNT(*) AS student_count
                FROM exam_registrations
                WHERE exam_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getInt("student_count");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }


    // =============================================================
    // COUNT CURRENT SEATING ASSIGNMENTS FOR AN EXAM
    // =============================================================

    public int getSeatingCountByExamId(int examId) {

        String sql = """
                SELECT COUNT(*) AS seating_count
                FROM seating_arrangements
                WHERE exam_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getInt("seating_count");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }


    // =============================================================
    // CHECK WHETHER STUDENT ALREADY HAS SEATING
    // =============================================================

    public boolean studentHasSeating(
            int examId,
            int studentId
    ) {

        String sql = """
                SELECT seating_id
                FROM seating_arrangements
                WHERE exam_id = ?
                AND student_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return false;
    }


    // =============================================================
    // CHECK SEAT CONFLICT
    //
    // Same room + same seat is allowed for different exams
    // only when their date/time does NOT overlap.
    // =============================================================

    public boolean isSeatOccupiedDuringOverlappingExam(
            int examId,
            String roomNumber,
            String seatNumber
    ) {

        String sql = """
                SELECT sa.seating_id
                FROM seating_arrangements sa
                JOIN exams existing_exam
                    ON sa.exam_id = existing_exam.exam_id
                JOIN exams selected_exam
                    ON selected_exam.exam_id = ?
                WHERE sa.room_number = ?
                AND sa.seat_number = ?
                AND existing_exam.exam_id <> ?
                AND TIMESTAMP(
                        existing_exam.exam_date,
                        existing_exam.start_time
                    )
                    <
                    DATE_ADD(
                        TIMESTAMP(
                            selected_exam.exam_date,
                            selected_exam.start_time
                        ),
                        INTERVAL selected_exam.duration MINUTE
                    )
                AND DATE_ADD(
                        TIMESTAMP(
                            existing_exam.exam_date,
                            existing_exam.start_time
                        ),
                        INTERVAL existing_exam.duration MINUTE
                    )
                    >
                    TIMESTAMP(
                        selected_exam.exam_date,
                        selected_exam.start_time
                    )
                LIMIT 1
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setString(2, roomNumber);
            statement.setString(3, seatNumber);
            statement.setInt(4, examId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return true;
    }


    // =============================================================
    // COUNT ASSIGNED SEATS IN A ROOM
    // =============================================================

    public int getAssignedSeatCountForRoom(
            String roomNumber
    ) {

        String sql = """
                SELECT COUNT(*) AS assigned_count
                FROM seating_arrangements
                WHERE room_number = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, roomNumber);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return resultSet.getInt("assigned_count");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }


    // =============================================================
    // DELETE ALL SEATING FOR AN EXAM
    // =============================================================

    public boolean deleteSeatingByExamId(
            int examId
    ) {

        String sql = """
                DELETE FROM seating_arrangements
                WHERE exam_id = ?
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }


    // =============================================================
    // SAVE ONE SEATING ASSIGNMENT
    // =============================================================

    public boolean saveSeating(
            int examId,
            int studentId,
            String seatNumber,
            String roomNumber
    ) {

        String sql = """
                INSERT INTO seating_arrangements (
                    exam_id,
                    student_id,
                    seat_number,
                    room_number
                )
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);
            statement.setInt(2, studentId);
            statement.setString(3, seatNumber);
            statement.setString(4, roomNumber);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }


    // =============================================================
    // SAVE MULTIPLE SEATING ASSIGNMENTS
    //
    // Used for automatic seating generation.
    // All assignments are saved as one transaction.
    // =============================================================

    public boolean saveSeatingBatch(
            List<SeatingAssignmentData> assignments
    ) {

        if (assignments == null || assignments.isEmpty()) {

            return true;
        }

        String sql = """
                INSERT INTO seating_arrangements (
                    exam_id,
                    student_id,
                    seat_number,
                    room_number
                )
                VALUES (?, ?, ?, ?)
                """;

        Connection connection = null;

        try {

            connection = DBConnection.getConnection();

            connection.setAutoCommit(false);

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                for (SeatingAssignmentData assignment :
                        assignments) {

                    statement.setInt(
                            1,
                            assignment.getExamId()
                    );

                    statement.setInt(
                            2,
                            assignment.getStudentId()
                    );

                    statement.setString(
                            3,
                            assignment.getSeatNumber()
                    );

                    statement.setString(
                            4,
                            assignment.getRoomNumber()
                    );

                    statement.addBatch();
                }

                statement.executeBatch();
            }

            connection.commit();

            return true;

        } catch (SQLException e) {

            e.printStackTrace();

            if (connection != null) {

                try {

                    connection.rollback();

                } catch (SQLException rollbackException) {

                    rollbackException.printStackTrace();
                }
            }

            return false;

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


    // =============================================================
    // GET SEATING BY EXAM
    // =============================================================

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
                    CAST(sa.room_number AS UNSIGNED),
                    CAST(sa.seat_number AS UNSIGNED)
                """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, examId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    seatingArrangements.add(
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
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return seatingArrangements;
    }


    // =============================================================
    // INNER DATA CLASS
    // =============================================================

    public static class SeatingAssignmentData {

        private final int examId;
        private final int studentId;
        private final String seatNumber;
        private final String roomNumber;

        public SeatingAssignmentData(
                int examId,
                int studentId,
                String seatNumber,
                String roomNumber
        ) {

            this.examId = examId;
            this.studentId = studentId;
            this.seatNumber = seatNumber;
            this.roomNumber = roomNumber;
        }

        public int getExamId() {
            return examId;
        }

        public int getStudentId() {
            return studentId;
        }

        public String getSeatNumber() {
            return seatNumber;
        }

        public String getRoomNumber() {
            return roomNumber;
        }
    }
}