package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.example.jobconnect.databinding.FragmentFirstBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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

        DrawerLayout drawer = getActivity().findViewById(R.id.drawerLayout);
        if (drawer != null) {
            drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        }

        // Show company field if employer selected
        binding.rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRole = binding.getRoot().findViewById(checkedId);

            if (selectedRole.getText().toString().equals("Employer")) {
                binding.layoutCompany.setVisibility(View.VISIBLE);
            } else {
                binding.layoutCompany.setVisibility(View.GONE);
            }
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String uid = user.getUid();

            database.child("Employees").child(uid).get().addOnSuccessListener(snapshot -> {

                Bundle bundle = new Bundle();

                if (snapshot.exists()) {
                    bundle.putString("role", "Employee");
                } else {
                    bundle.putString("role", "Employer");
                }

                NavController navController = NavHostFragment.findNavController(this);

                if (navController.getCurrentDestination() != null &&
                        navController.getCurrentDestination().getId() == R.id.FirstFragment) {

                    navController.navigate(R.id.action_FirstFragment_to_SecondFragment, bundle);
                }
            });
        }

        binding.btnSignup.setOnClickListener(v -> signUpUser());
        binding.btnLogin.setOnClickListener(v -> loginUser());
    }

    private void signUpUser() {

        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        int selectedRoleId = binding.rgRole.getCheckedRadioButtonId();

        if (email.isEmpty() || password.isEmpty() || selectedRoleId == -1) {
            ToastUtils.showToast(requireContext(), "Fill all fields");
            return;
        }

        RadioButton selectedRole = binding.getRoot().findViewById(selectedRoleId);
        String role = selectedRole.getText().toString();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {

                    String uid = result.getUser().getUid();

                    if (role.equals("Employee")) {

                        String employeeId = "EMP" + System.currentTimeMillis();

                        database.child("Employees")
                                .child(uid)
                                .setValue(new Employee(employeeId, email));

                    } else {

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

                    ToastUtils.showToast(requireContext(), "Signup successful");

                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_FirstFragment_to_SecondFragment);

                })
                .addOnFailureListener(e ->
                        ToastUtils.showToast(requireContext(), e.getMessage()));
    }

    private void loginUser() {

        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            ToastUtils.showToast(requireContext(), "Enter email and password");
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {

                    String uid = authResult.getUser().getUid();

                    database.child("Employees").child(uid).get().addOnSuccessListener(snapshot -> {

                        Bundle bundle = new Bundle();

                        if (snapshot.exists()) {
                            bundle.putString("role", "Employee");
                        } else {
                            bundle.putString("role", "Employer");
                        }

                        NavController navController = NavHostFragment.findNavController(this);

                        if (navController.getCurrentDestination() != null &&
                                navController.getCurrentDestination().getId() == R.id.FirstFragment) {

                            NavOptions navOptions = new NavOptions.Builder()
                                    .setPopUpTo(R.id.FirstFragment, true)
                                    .build();

                            navController.navigate(R.id.SecondFragment, bundle, navOptions);
                        }

                        ToastUtils.showToast(requireContext(), "Login successful");

                    });

                })
                .addOnFailureListener(e ->
                        ToastUtils.showToast(requireContext(), e.getMessage()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}