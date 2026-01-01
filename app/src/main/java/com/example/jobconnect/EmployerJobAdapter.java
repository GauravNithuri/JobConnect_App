package com.example.jobconnect;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.databinding.ItemJobCardBinding;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class EmployerJobAdapter
        extends RecyclerView.Adapter<EmployerJobAdapter.JobViewHolder> {

    public interface OnJobEditClickListener {
        void onEditClick(String jobKey);
    }

    private List<Job> jobList;
    private List<String> jobKeys;
    private OnJobEditClickListener editListener;

    public EmployerJobAdapter(
            List<Job> jobList,
            List<String> jobKeys,
            OnJobEditClickListener editListener) {

        this.jobList = jobList;
        this.jobKeys = jobKeys;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        ItemJobCardBinding binding = ItemJobCardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new JobViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull JobViewHolder holder, int position) {

        Job job = jobList.get(position);
        String key = jobKeys.get(position);

        holder.binding.tvJobTitle.setText("Job Title: " + job.title);
        holder.binding.tvCompany.setText("Company Name: " + job.companyName);
        holder.binding.tvDepartment.setText("Department: " + job.department);
        holder.binding.tvSkills.setText("Required Skills: " + job.requiredSkills);

        // Delete job
        holder.binding.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Job")
                    .setMessage("Are you sure?")
                    .setPositiveButton("Yes", (d, w) -> {
                        FirebaseDatabase.getInstance()
                                .getReference("Jobs")
                                .child(key)
                                .removeValue();
                        Toast.makeText(
                                v.getContext(),
                                "Job deleted",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // Edit job → delegate to fragment
        holder.binding.btnEdit.setOnClickListener(v ->
                editListener.onEditClick(key)
        );
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        ItemJobCardBinding binding;

        JobViewHolder(ItemJobCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
