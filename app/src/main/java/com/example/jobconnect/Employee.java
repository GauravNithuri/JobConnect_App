package com.example.jobconnect;

public class Employee {

    public String employeeId;
    public String email;
    public String name;
    public String phone;
    public String dob;
    public String department;
    public String skills;
    public String profileImage;

    public Employee() {
        // Required for Firebase
    }

    public Employee(String employeeId, String email) {
        this.employeeId = employeeId;
        this.email = email;
        this.name = "";
        this.phone = "";
        this.dob = "";
        this.department = "";
        this.skills = "";
        this.profileImage = "";
    }
}