package com.examoraa.model;

public class Result {

    private int resultId;
    private int studentId;
    private int examId;
    private int score;
    private int totalQuestions;
    private String verificationStatus;

    public Result(
            int resultId,
            int studentId,
            int examId,
            int score,
            int totalQuestions,
            String verificationStatus
    ) {
        this.resultId = resultId;
        this.studentId = studentId;
        this.examId = examId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.verificationStatus = verificationStatus;
    }

    public int getResultId() {
        return resultId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getExamId() {
        return examId;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}