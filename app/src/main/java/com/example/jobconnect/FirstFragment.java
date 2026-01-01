package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.jobconnect.databinding.FragmentFirstBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private FirebaseAuth auth;
    private DatabaseReference database;

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        // 🔹 Show company field only if Employer is selected
        binding.rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRole = binding.getRoot().findViewById(checkedId);
            if (selectedRole.getText().toString().equals("Employer")) {
                binding.etCompanyName.setVisibility(View.VISIBLE);
            } else {
                binding.etCompanyName.setVisibility(View.GONE);
            }
        });

        binding.btnSignup.setOnClickListener(v -> signUpUser());
        binding.btnLogin.setOnClickListener(v -> loginUser());
    }

    private void signUpUser() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        int selectedRoleId = binding.rgRole.getCheckedRadioButtonId();
        if (email.isEmpty() || password.isEmpty() || selectedRoleId == -1) {
            Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRole = binding.getRoot().findViewById(selectedRoleId);
        String role = selectedRole.getText().toString(); // Employee / Employer

        // 🔹 Create Firebase user
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();

                    if (role.equals("Employee")) {
                        String employeeId = "EMP" + System.currentTimeMillis();
                        database.child("Employees").child(uid)
                                .setValue(new Employee(employeeId, email));
                    } else {
                        // Employer signup
                        String companyName = binding.etCompanyName.getText().toString().trim();
                        if (companyName.isEmpty()) {
                            binding.etCompanyName.setError("Company Name is required");
                            binding.etCompanyName.requestFocus();
                            return;
                        }

                        String employerId = "EMPLOYER" + System.currentTimeMillis();
                        Employer employer = new Employer(employerId, email);
                        employer.companyName = companyName;

                        database.child("Employers").child(uid).setValue(employer);
                    }

                    Toast.makeText(getContext(), "Signup successful", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_FirstFragment_to_SecondFragment);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loginUser() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Toast.makeText(getContext(), "Login successful", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_FirstFragment_to_SecondFragment);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
