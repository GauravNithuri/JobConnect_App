package com.example.jobconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobconnect.databinding.FragmentAppliedJobsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class AppliedJobsFragment extends Fragment {

    private FragmentAppliedJobsBinding binding;
    private List<Job> appliedJobs = new ArrayList<>();
    private List<String> jobKeys = new ArrayList<>();
    private String uid;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAppliedJobsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.rvAppliedJobs.setLayoutManager(new LinearLayoutManager(getContext()));
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadAppliedJobs();
    }

    private void loadAppliedJobs() {
        DatabaseReference jobsRef = FirebaseDatabase.getInstance().getReference("Jobs");

        jobsRef.get().addOnSuccessListener(snapshot -> {
            appliedJobs.clear();
            jobKeys.clear();

            if (snapshot.exists()) {
                for (DataSnapshot jobSnap : snapshot.getChildren()) {
                    if (jobSnap.child("Applications").hasChild(uid)) {
                        Job job = jobSnap.getValue(Job.class);
                        if (job != null) {
                            appliedJobs.add(job);
                            jobKeys.add(jobSnap.getKey());
                        }
                    }
                }

                if (!appliedJobs.isEmpty()) {
                    binding.rvAppliedJobs.setAdapter(new AppliedJobAdapter(appliedJobs, jobKeys));
                } else {
                    Toast.makeText(getContext(), "You have not applied to any jobs yet", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "No jobs available in database", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
