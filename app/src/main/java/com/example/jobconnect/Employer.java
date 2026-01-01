package com.example.jobconnect;

public class Employer {

    public String employerId;
    public String email;
    public String companyName;

    public Employer() {
        // Required for Firebase
    }

    public Employer(String employerId, String email) {
        this.employerId = employerId;
        this.email = email;
        this.companyName = "";
    }
}
