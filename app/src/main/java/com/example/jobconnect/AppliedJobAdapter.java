package com.example.jobconnect;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.databinding.ItemAppliedJobBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AppliedJobAdapter extends RecyclerView.Adapter<AppliedJobAdapter.JobViewHolder> {

    private List<Job> jobList;
    private List<String> jobKeys;
    private String employeeUid;

    public AppliedJobAdapter(List<Job> jobList, List<String> jobKeys) {
        this.jobList = jobList;
        this.jobKeys = jobKeys;
        employeeUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ItemAppliedJobBinding binding =
                ItemAppliedJobBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false);

        return new JobViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {

        Job job = jobList.get(position);
        String jobKey = jobKeys.get(position);

        holder.binding.tvJobTitle.setText("Job Title: " + job.title);
        holder.binding.tvCompany.setText("Company Name: " + job.companyName);
        holder.binding.tvDepartment.setText("Department: " + job.department);
        holder.binding.tvSkills.setText("Required Skills: " + job.requiredSkills);

        // Force red color
        holder.binding.btnCancelApplication.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#EF4444")
                )
        );

        holder.binding.btnCancelApplication.setTextColor(android.graphics.Color.WHITE);

        // Cancel button click
        holder.binding.btnCancelApplication.setOnClickListener(
                v -> cancelApplication(jobKey, position, holder)
        );
    }

    private void cancelApplication(String jobKey, int position, JobViewHolder holder) {

        DatabaseReference jobAppRef = FirebaseDatabase.getInstance()
                .getReference("Jobs")
                .child(jobKey)
                .child("Applications")
                .child(employeeUid);

        DatabaseReference employeeAppRef = FirebaseDatabase.getInstance()
                .getReference("Applications")
                .child(employeeUid)
                .child(jobKey);

        jobAppRef.removeValue().addOnSuccessListener(aVoid ->
                employeeAppRef.removeValue().addOnSuccessListener(aVoid2 -> {

                    Toast.makeText(holder.itemView.getContext(),
                            "Application canceled",
                            Toast.LENGTH_SHORT).show();

                    jobList.remove(position);
                    jobKeys.remove(position);

                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, jobList.size());

                }).addOnFailureListener(e ->
                        Toast.makeText(holder.itemView.getContext(),
                                "Failed to cancel application",
                                Toast.LENGTH_SHORT).show())
        ).addOnFailureListener(e ->
                Toast.makeText(holder.itemView.getContext(),
                        "Failed to cancel application",
                        Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {

        ItemAppliedJobBinding binding;

        JobViewHolder(ItemAppliedJobBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}