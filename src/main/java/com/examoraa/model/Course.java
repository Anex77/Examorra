package com.examoraa.model;

public class Course {

    private int courseId;
    private String courseCode;
    private String courseName;
    private int departmentId;
    private int semesterId;

    public Course(
            int courseId,
            String courseCode,
            String courseName,
            int departmentId,
            int semesterId
    ) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.departmentId = departmentId;
        this.semesterId = semesterId;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public int getSemesterId() {
        return semesterId;
    }
}