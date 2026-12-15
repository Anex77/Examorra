package com.examoraa.model;

public class Student extends User {

    private int studentId;
    private String studentCode;
    private String name;
    private String email;
    private int departmentId;
    private int semesterId;

    private String departmentName;
    private String semesterName;


    // =====================================================
    // ORIGINAL CONSTRUCTOR
    // =====================================================

    public Student(
            int id,
            String username,
            String password,
            String role,
            int studentId,
            String name,
            String email,
            int departmentId,
            int semesterId
    ) {

        super(
                id,
                username,
                password,
                role
        );

        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
        this.semesterId = semesterId;
    }


    // =====================================================
    // STUDENT CODE CONSTRUCTOR
    // =====================================================

    public Student(
            int id,
            String username,
            String password,
            String role,
            int studentId,
            String studentCode,
            String name,
            String email,
            int departmentId,
            int semesterId
    ) {

        super(
                id,
                username,
                password,
                role
        );

        this.studentId = studentId;
        this.studentCode = studentCode;
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
        this.semesterId = semesterId;
    }


    // =====================================================
    // FULL STUDENT INFORMATION CONSTRUCTOR
    // =====================================================

    public Student(
            int id,
            String username,
            String password,
            String role,
            int studentId,
            String studentCode,
            String name,
            String email,
            int departmentId,
            int semesterId,
            String departmentName,
            String semesterName
    ) {

        super(
                id,
                username,
                password,
                role
        );

        this.studentId = studentId;
        this.studentCode = studentCode;
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
        this.semesterId = semesterId;
        this.departmentName = departmentName;
        this.semesterName = semesterName;
    }


    // =====================================================
    // GETTERS
    // =====================================================

    public int getStudentId() {

        return studentId;
    }


    public String getStudentCode() {

        return studentCode;
    }


    public String getName() {

        return name;
    }


    public String getEmail() {

        return email;
    }


    public int getDepartmentId() {

        return departmentId;
    }


    public int getSemesterId() {

        return semesterId;
    }


    public String getDepartmentName() {

        return departmentName;
    }


    public String getSemesterName() {

        return semesterName;
    }
}