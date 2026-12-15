package com.examoraa.model;

public class ExamSeating {

    private int seatingId;
    private int examId;
    private int registrationId;
    private String seatNumber;

    public ExamSeating(
            int seatingId,
            int examId,
            int registrationId,
            String seatNumber
    ) {
        this.seatingId = seatingId;
        this.examId = examId;
        this.registrationId = registrationId;
        this.seatNumber = seatNumber;
    }

    public int getSeatingId() {
        return seatingId;
    }

    public int getExamId() {
        return examId;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }
}