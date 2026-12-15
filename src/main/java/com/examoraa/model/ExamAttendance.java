package com.examoraa.model;

import java.time.LocalDate;

public class ExamAttendance {

    private int examAttendanceId;
    private int examId;
    private int studentId;
    private String studentName;
    private String status;
    private LocalDate attendanceDate;

    public ExamAttendance(
            int examAttendanceId,
            int examId,
            int studentId,
            String studentName,
            String status,
            LocalDate attendanceDate
    ) {
        this.examAttendanceId = examAttendanceId;
        this.examId = examId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.status = status;
        this.attendanceDate = attendanceDate;
    }

    public int getExamAttendanceId() {
        return examAttendanceId;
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

    public String getStatus() {
        return status;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }
}