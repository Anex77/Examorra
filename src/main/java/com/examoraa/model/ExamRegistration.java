package com.examoraa.model;

import java.time.LocalDate;

public class ExamRegistration {

    private int registrationId;
    private int studentId;
    private int examId;
    private LocalDate registrationDate;

    public ExamRegistration(
            int registrationId,
            int studentId,
            int examId,
            LocalDate registrationDate
    ) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.examId = examId;
        this.registrationDate = registrationDate;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getExamId() {
        return examId;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }
}