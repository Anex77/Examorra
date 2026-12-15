package com.examoraa.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Exam {

    private int examId;
    private String examName;
    private String examType;
    private int courseId;
    private int totalMarks;
    private LocalDate examDate;
    private LocalTime startTime;
    private int duration;
    private LocalDate registrationDeadline;
    private String status;
    private Integer hallId;

    public Exam(
            int examId,
            String examName,
            String examType,
            int courseId,
            LocalDate examDate,
            LocalTime startTime,
            int duration,
            LocalDate registrationDeadline,
            String status,
            Integer hallId
    ) {
        this(
                examId,
                examName,
                examType,
                courseId,
                100,
                examDate,
                startTime,
                duration,
                registrationDeadline,
                status,
                hallId
        );
    }

    public Exam(
            int examId,
            String examName,
            String examType,
            int courseId,
            int totalMarks,
            LocalDate examDate,
            LocalTime startTime,
            int duration,
            LocalDate registrationDeadline,
            String status,
            Integer hallId
    ) {
        this.examId = examId;
        this.examName = examName;
        this.examType = examType;
        this.courseId = courseId;
        this.totalMarks = totalMarks;
        this.examDate = examDate;
        this.startTime = startTime;
        this.duration = duration;
        this.registrationDeadline = registrationDeadline;
        this.status = status;
        this.hallId = hallId;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamName() {
        return examName;
    }

    public String getExamType() {
        return examType;
    }

    public int getCourseId() {
        return courseId;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getDuration() {
        return duration;
    }

    public LocalDate getRegistrationDeadline() {
        return registrationDeadline;
    }

    public String getStatus() {
        return status;
    }

    public Integer getHallId() {
        return hallId;
    }
}
