package com.examoraa.model;

public class Department {

    private int departmentId;
    private String departmentCode;
    private String departmentName;

    public Department(
            int departmentId,
            String departmentCode,
            String departmentName
    ) {
        this.departmentId = departmentId;
        this.departmentCode = departmentCode;
        this.departmentName = departmentName;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }
}