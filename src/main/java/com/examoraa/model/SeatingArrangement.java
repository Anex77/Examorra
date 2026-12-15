package com.examoraa.model;

public class SeatingArrangement {

    private int seatingId;
    private int examId;
    private int studentId;

    private String studentName;
    private String seatNumber;
    private String roomNumber;

    public SeatingArrangement(
            int seatingId,
            int examId,
            int studentId,
            String studentName,
            String seatNumber,
            String roomNumber
    ) {

        this.seatingId = seatingId;
        this.examId = examId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.seatNumber = seatNumber;
        this.roomNumber = roomNumber;
    }

    public int getSeatingId() {
        return seatingId;
    }

    public int getExamId() {
        return examId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getFloorNumber() {

        if (roomNumber == null || roomNumber.isEmpty()) {
            return "N/A";
        }

        try {

            char firstCharacter =
                    roomNumber.charAt(0);

            if (Character.isDigit(firstCharacter)) {

                int floor =
                        Character.getNumericValue(
                                firstCharacter
                        );

                if (floor == 1) {
                    return "1st Floor";
                }

                if (floor == 2) {
                    return "2nd Floor";
                }

                if (floor == 3) {
                    return "3rd Floor";
                }

                return floor + "th Floor";
            }

        } catch (Exception e) {
            return "N/A";
        }

        return "N/A";
    }
}