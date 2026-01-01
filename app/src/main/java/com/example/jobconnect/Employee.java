package com.example.jobconnect;

public class Employee {

    public String employeeId;
    public String email;
    public String name;
    public String phone;
    public String department;
    public String skills;

    public Employee() {
        // Required for Firebase
    }

    public Employee(String employeeId, String email) {
        this.employeeId = employeeId;
        this.email = email;
        this.name = "";
        this.phone = "";
        this.department = "";
        this.skills = "";
    }
}
