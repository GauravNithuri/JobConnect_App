package com.example.jobconnect;

import android.os.Bundle;
import android.view.View;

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
}
