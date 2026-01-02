package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.jobconnect.databinding.FragmentSecondBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;
    private DatabaseReference database;
    private String uid;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        database = FirebaseDatabase.getInstance().getReference();

        checkUserRole();
    }

    private void checkUserRole() {

        database.child("Employees").child(uid).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                showEmployeeDashboard();
            } else {
                showEmployerDashboard();
            }
        });
    }

    private void showEmployeeDashboard() {
        binding.layoutEmployee.setVisibility(View.VISIBLE);
        binding.layoutEmployer.setVisibility(View.GONE);
        binding.tvDashboardTitle.setText("Employee Dashboard");

        // View all jobs
        binding.btnViewEmployeeJobs.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_EmployeeJobsFragment)
        );

        // Applied jobs
        binding.btnAppliedJobs.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_AppliedJobsFragment)
        );

        // Profile
        binding.btnMyProfile.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_EmployeeProfileFragment)
        );
    }

    private void showEmployerDashboard() {
        binding.layoutEmployer.setVisibility(View.VISIBLE);
        binding.layoutEmployee.setVisibility(View.GONE);
        binding.tvDashboardTitle.setText("Employer Dashboard");

        binding.btnPostJob.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_PostJobFragment)
        );

        binding.btnViewEmployerJobs.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_EmployerJobsFragment)
        );

        binding.btnViewApplicants.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_EmployerApplicantsFragment)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
