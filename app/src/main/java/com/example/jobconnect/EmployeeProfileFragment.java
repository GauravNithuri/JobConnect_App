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

import com.example.jobconnect.databinding.FragmentEmployeeProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EmployeeProfileFragment extends Fragment {

    private FragmentEmployeeProfileBinding binding;
    private DatabaseReference employeeRef;
    private String uid;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentEmployeeProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        employeeRef = FirebaseDatabase.getInstance()
                .getReference("Employees")
                .child(uid);

        // 🔹 Load existing profile data (if available)
        loadEmployeeProfile();

        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    // ---------------- LOAD PROFILE (PRE-FILL) ----------------
    private void loadEmployeeProfile() {

        employeeRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                binding.etName.setText(snapshot.child("name").getValue(String.class));
                binding.etPhone.setText(snapshot.child("phone").getValue(String.class));
                binding.etDepartment.setText(snapshot.child("department").getValue(String.class));
                binding.etSkills.setText(snapshot.child("skills").getValue(String.class));
            }
        });
    }

    // ---------------- SAVE / UPDATE PROFILE ----------------
    private void saveProfile() {

        String name = binding.etName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String department = binding.etDepartment.getText().toString().trim();
        String skills = binding.etSkills.getText().toString().trim();

        // 🔴 Validation
        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            binding.etName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            binding.etPhone.setError("Phone number is required");
            binding.etPhone.requestFocus();
            return;
        }

        if (!phone.matches("\\d{10}")) {
            binding.etPhone.setError("Enter a valid 10-digit phone number");
            binding.etPhone.requestFocus();
            return;
        }

        if (department.isEmpty()) {
            binding.etDepartment.setError("Department is required");
            binding.etDepartment.requestFocus();
            return;
        }

        // ✅ Save / Update in Firebase
        employeeRef.child("name").setValue(name);
        employeeRef.child("phone").setValue(phone);
        employeeRef.child("department").setValue(department);
        employeeRef.child("skills").setValue(skills)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(
                            getContext(),
                            "Profile saved successfully",
                            Toast.LENGTH_SHORT
                    ).show();
                    goToDashboard();
                });
    }

    // ---------------- NAVIGATION ----------------
    private void goToDashboard() {
        NavHostFragment.findNavController(this)
                .navigate(R.id.action_EmployeeProfileFragment_to_SecondFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
