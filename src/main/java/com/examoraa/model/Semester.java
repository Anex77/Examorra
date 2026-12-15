package com.examoraa.model;

public class Semester {

    private int semesterId;
    private String semesterName;

    public Semester(
            int semesterId,
            String semesterName
    ) {
        this.semesterId = semesterId;
        this.semesterName = semesterName;
    }

    public int getSemesterId() {
        return semesterId;
    }

    public String getSemesterName() {
        return semesterName;
    }
}