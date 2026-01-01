package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.jobconnect.databinding.FragmentPostJobBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostJobFragment extends Fragment {

    private FragmentPostJobBinding binding;
    private DatabaseReference jobsRef, employerRef;
    private String uid, companyName;

    // Edit mode variables
    private boolean isEditMode = false;
    private String jobKey = null;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentPostJobBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        jobsRef = FirebaseDatabase.getInstance().getReference("Jobs");
        employerRef = FirebaseDatabase.getInstance()
                .getReference("Employers")
                .child(uid);

        // Check EDIT mode
        if (getArguments() != null && getArguments().containsKey("jobKey")) {
            isEditMode = true;
            jobKey = getArguments().getString("jobKey");
            loadJobForEdit();
        }

        employerRef.child("companyName").get()
                .addOnSuccessListener(snapshot ->
                        companyName = snapshot.exists()
                                ? snapshot.getValue(String.class)
                                : ""
                );

        binding.btnSaveJob.setOnClickListener(v -> {
            if (isEditMode) {
                updateJob();
            } else {
                saveJob();
            }
        });
    }

    // ---------------- POST JOB ----------------
    private void saveJob() {

        String title = binding.etJobTitle.getText().toString().trim();
        String department = binding.etDepartment.getText().toString().trim();
        String skills = binding.etSkills.getText().toString().trim();

        if (!validate(title, department, skills)) return;

        DatabaseReference counterRef = FirebaseDatabase.getInstance()
                .getReference("JobCounter")
                .child("lastJobNumber");

        counterRef.get().addOnSuccessListener(snapshot -> {

            long last = snapshot.exists()
                    ? snapshot.getValue(Long.class)
                    : 0;

            long next = last + 1;
            String jobId = "JOB-" + next;

            counterRef.setValue(next);

            Job job = new Job(
                    jobId,
                    title,
                    department,
                    skills,
                    uid,
                    companyName
            );

            jobsRef.push().setValue(job)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(
                                getContext(),
                                "Job posted successfully",
                                Toast.LENGTH_SHORT
                        ).show();
                        goToDashboard();
                    });
        });
    }

    // ---------------- LOAD JOB FOR EDIT ----------------
    private void loadJobForEdit() {

        binding.tvTitle.setText("Edit Job");
        binding.btnSaveJob.setText("Save Job");

        jobsRef.child(jobKey).get().addOnSuccessListener(snapshot -> {
            Job job = snapshot.getValue(Job.class);
            if (job != null) {
                binding.etJobTitle.setText(job.title);
                binding.etDepartment.setText(job.department);
                binding.etSkills.setText(job.requiredSkills);
            }
        });
    }

    // ---------------- UPDATE JOB ----------------
    private void updateJob() {

        String title = binding.etJobTitle.getText().toString().trim();
        String department = binding.etDepartment.getText().toString().trim();
        String skills = binding.etSkills.getText().toString().trim();

        if (!validate(title, department, skills)) return;

        jobsRef.child(jobKey)
                .child("title").setValue(title);
        jobsRef.child(jobKey)
                .child("department").setValue(department);
        jobsRef.child(jobKey)
                .child("requiredSkills").setValue(skills)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(
                            getContext(),
                            "Job updated successfully",
                            Toast.LENGTH_SHORT
                    ).show();
                    goToDashboard();
                });
    }

    // ---------------- VALIDATION ----------------
    private boolean validate(String title, String dept, String skills) {

        if (title.isEmpty()) {
            binding.etJobTitle.setError("Required");
            return false;
        }
        if (dept.isEmpty()) {
            binding.etDepartment.setError("Required");
            return false;
        }
        if (skills.isEmpty()) {
            binding.etSkills.setError("Required");
            return false;
        }
        return true;
    }

    // ---------------- NAVIGATION ----------------
    private void goToDashboard() {
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_PostJobFragment_to_SecondFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
