package com.example.jobconnect;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.jobconnect.databinding.FragmentEmployerJobsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class EmployerJobsFragment extends Fragment {

    private FragmentEmployerJobsBinding binding;
    private List<Job> jobList = new ArrayList<>();
    private List<String> jobKeys = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             android.view.ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentEmployerJobsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        binding.rvEmployerJobs.setLayoutManager(
                new LinearLayoutManager(getContext())
        );

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference jobsRef =
                FirebaseDatabase.getInstance().getReference("Jobs");

        jobsRef.addValueEventListener(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                jobList.clear();
                jobKeys.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Job job = ds.getValue(Job.class);
                    if (job != null && job.employerUid.equals(uid)) {
                        jobList.add(job);
                        jobKeys.add(ds.getKey());
                    }
                }

                EmployerJobAdapter adapter =
                        new EmployerJobAdapter(
                                jobList,
                                jobKeys,
                                jobKey -> {

                                    Bundle bundle = new Bundle();
                                    bundle.putString("jobKey", jobKey);

                                    androidx.navigation.fragment.NavHostFragment
                                            .findNavController(EmployerJobsFragment.this)
                                            .navigate(
                                                    R.id.action_EmployerJobsFragment_to_PostJobFragment,
                                                    bundle
                                            );
                                }
                        );

                binding.rvEmployerJobs.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
            }
        });
    }
}
