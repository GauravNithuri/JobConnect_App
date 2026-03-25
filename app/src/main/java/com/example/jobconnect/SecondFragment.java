package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.jobconnect.databinding.FragmentSecondBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        DrawerLayout drawer = getActivity().findViewById(R.id.drawerLayout);

        if (drawer != null) {
            drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseDatabase.getInstance()
                .getReference("Employees")
                .child(uid)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.exists()) {
                        showEmployeeDashboard();
                    } else {
                        showEmployerDashboard();
                    }

                });
    }

    // ---------------- EMPLOYEE DASHBOARD ----------------

    private void showEmployeeDashboard() {

        binding.layoutEmployee.setVisibility(View.VISIBLE);
        binding.layoutEmployer.setVisibility(View.GONE);

        binding.tvDashboardTitle.setText("Employee Dashboard");

        binding.btnMyProfile.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_EmployeeProfileFragment)
        );

        binding.btnViewEmployeeJobs.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_EmployeeJobsFragment)
        );

        binding.btnAppliedJobs.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_SecondFragment_to_AppliedJobsFragment)
        );
    }

    // ---------------- EMPLOYER DASHBOARD ----------------

    private void showEmployerDashboard() {

        binding.layoutEmployee.setVisibility(View.GONE);
        binding.layoutEmployer.setVisibility(View.VISIBLE);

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