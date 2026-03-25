package com.example.jobconnect;

import android.os.Bundle;
import android.view.View;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.telephony.SmsManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobconnect.databinding.FragmentEmployeeJobsBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class EmployeeJobsFragment extends Fragment {

    private FragmentEmployeeJobsBinding binding;
    private List<Job> jobList = new ArrayList<>();

    @Override
    public View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            android.view.ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentEmployeeJobsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        requestSmsPermission();
        binding.rvEmployeeJobs.setLayoutManager(
                new LinearLayoutManager(getContext()));

        DatabaseReference jobsRef =
                FirebaseDatabase.getInstance().getReference("Jobs");

        jobsRef.addValueEventListener(
                new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        jobList.clear();

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Job job = ds.getValue(Job.class);
                            if (job != null) {
                                job.firebaseKey = ds.getKey();   // ⭐ VERY IMPORTANT
                                jobList.add(job);
                            }
                        }

                        binding.rvEmployeeJobs.setAdapter(
                                new EmployeeJobAdapter(jobList));
                    }

                    @Override
                    public void onCancelled(
                            @NonNull com.google.firebase.database.DatabaseError error) {}
                });
    }
    private void requestSmsPermission() {

        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.SEND_SMS},
                    100);
        }
    }
}
