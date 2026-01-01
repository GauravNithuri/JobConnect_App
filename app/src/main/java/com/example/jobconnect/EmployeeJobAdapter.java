package com.example.jobconnect;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.databinding.ItemEmployeeJobCardBinding;

import java.util.List;

public class EmployeeJobAdapter
        extends RecyclerView.Adapter<EmployeeJobAdapter.JobViewHolder> {

    private List<Job> jobList;

    public EmployeeJobAdapter(List<Job> jobList) {
        this.jobList = jobList;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        ItemEmployeeJobCardBinding binding =
                ItemEmployeeJobCardBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false);

        return new JobViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull JobViewHolder holder, int position) {

        Job job = jobList.get(position);

        holder.binding.tvJobTitle.setText("Job Title: " + job.title);
        holder.binding.tvCompany.setText("Company Name: " + job.companyName);
        holder.binding.tvDepartment.setText("Department: " + job.department);
        holder.binding.tvSkills.setText("Required Skills: " + job.requiredSkills);
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        ItemEmployeeJobCardBinding binding;

        JobViewHolder(ItemEmployeeJobCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
