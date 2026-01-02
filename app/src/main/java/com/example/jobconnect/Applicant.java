package com.example.jobconnect;

public class Applicant {
    public String name;
    public String phone;
    public String skills;
    public String status;
    public String jobTitle; // to display which job this applicant applied for

    public Applicant() {} // Required for Firebase

    public Applicant(String name, String phone, String skills, String status, String jobTitle) {
        this.name = name;
        this.phone = phone;
        this.skills = skills;
        this.status = status;
        this.jobTitle = jobTitle;
    }
}
