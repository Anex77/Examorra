package com.examoraa.model;

public class Faculty extends User {

    private int facultyId;
    private String name;
    private String email;

    public Faculty(
            int id,
            String username,
            String password,
            String role,
            int facultyId,
            String name,
            String email
    ) {
        super(id, username, password, role);

        this.facultyId = facultyId;
        this.name = name;
        this.email = email;
    }

    public int getFacultyId() {
        return facultyId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}