package com.examoraa.model;

public class Admin extends User {

    private String adminRole;

    public Admin(
            int id,
            String username,
            String password,
            String role,
            String adminRole
    ) {
        super(
                id,
                username,
                password,
                role
        );

        this.adminRole = adminRole;
    }

    public String getAdminRole() {
        return adminRole;
    }
}