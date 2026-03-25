package com.example.jobconnect;

public class Job {

    public String firebaseKey;
    public String jobId;          // JOB-1, JOB-2 (your reference ID)
    public String title;
    public String department;
    public String requiredSkills;
    public String employerUid;
    public String companyName;
    public String status;         // Open / Closed

    // Required empty constructor for Firebase
    public Job() {}

    public Job(String jobId, String title, String department,
               String requiredSkills, String employerUid,
               String companyName) {

        this.jobId = jobId;
        this.title = title;
        this.department = department;
        this.requiredSkills = requiredSkills;
        this.employerUid = employerUid;
        this.companyName = companyName;
        this.status = "Open";
    }
}
