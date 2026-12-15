package com.examoraa.model;

public class Attendance {

    private int attendanceId;
    private int studentId;
    private int courseId;
    private int totalClasses;
    private int attendedClasses;

    public Attendance(
            int attendanceId,
            int studentId,
            int courseId,
            int totalClasses,
            int attendedClasses
    ) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.totalClasses = totalClasses;
        this.attendedClasses = attendedClasses;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getAttendedClasses() {
        return attendedClasses;
    }

    public double getAttendancePercentage() {

        if (totalClasses == 0) {
            return 0.0;
        }

        return ((double) attendedClasses / totalClasses) * 100;
    }
}