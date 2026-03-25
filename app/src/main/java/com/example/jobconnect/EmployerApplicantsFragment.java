package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobconnect.databinding.FragmentEmployerApplicantsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class EmployerApplicantsFragment extends Fragment {

    private FragmentEmployerApplicantsBinding binding;
    private List<Applicant> applicantList = new ArrayList<>();
    private List<String> jobKeys = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentEmployerApplicantsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.rvApplicants.setLayoutManager(new LinearLayoutManager(getContext()));

        String employerUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("Jobs");

        jobsRef.get().addOnSuccessListener(snapshot -> {
            applicantList.clear();
            jobKeys.clear();

            for (DataSnapshot jobSnap : snapshot.getChildren()) {
                if (jobSnap.child("employerUid").getValue(String.class).equals(employerUid)) {

                    if (jobSnap.hasChild("Applications")) {

                        for (DataSnapshot appSnap : jobSnap.child("Applications").getChildren()) {

                            String employeeUid = appSnap.getKey();

                            Applicant applicant = new Applicant();

                            applicant.name = appSnap.child("name").getValue(String.class);
                            applicant.phone = appSnap.child("phone").getValue(String.class);
                            applicant.skills = appSnap.child("skills").getValue(String.class);
                            applicant.jobTitle = jobSnap.child("title").getValue(String.class);

                            FirebaseDatabase.getInstance()
                                    .getReference("Employees")
                                    .child(employeeUid)
                                    .child("email")
                                    .get()
                                    .addOnSuccessListener(emailSnap -> {

                                        applicant.email = emailSnap.getValue(String.class);

                                        applicantList.add(applicant);
                                        jobKeys.add(jobSnap.getKey());

                                        binding.rvApplicants.setAdapter(
                                                new EmployerApplicantsAdapter(applicantList, jobKeys)
                                        );
                                    });
                        }
                    }
                }
            }

            if (!applicantList.isEmpty()) {

                binding.rvApplicants.setAdapter(
                        new EmployerApplicantsAdapter(applicantList, jobKeys)
                );
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public static class Applicant {
        public String name;
        public String phone;
        public String email;
        public String skills;
        public String jobTitle;
    }
}