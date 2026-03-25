package com.example.jobconnect;

import androidx.navigation.Navigation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.databinding.ItemEmployeeJobCardBinding;

import java.util.List;

public class EmployerApplicantsAdapter
        extends RecyclerView.Adapter<EmployerApplicantsAdapter.ApplicantViewHolder> {

    private List<EmployerApplicantsFragment.Applicant> applicantList;
    private List<String> jobKeys;

    public EmployerApplicantsAdapter(
            List<EmployerApplicantsFragment.Applicant> applicantList,
            List<String> jobKeys) {

        this.applicantList = applicantList;
        this.jobKeys = jobKeys;
    }

    @NonNull
    @Override
    public ApplicantViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        ItemEmployeeJobCardBinding binding =
                ItemEmployeeJobCardBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new ApplicantViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ApplicantViewHolder holder,
            int position) {

        EmployerApplicantsFragment.Applicant applicant =
                applicantList.get(position);

        holder.binding.tvJobTitle.setText("Job: " + applicant.jobTitle);
        holder.binding.tvCompany.setText("Applicant: " + applicant.name);
        holder.binding.tvDepartment.setText("Phone: " + applicant.phone);
        holder.binding.tvSkills.setText("Skills: " + applicant.skills);

        holder.binding.btnApply.setVisibility(android.view.View.GONE);

        holder.itemView.setOnClickListener(v -> {

            Bundle bundle = new Bundle();

            bundle.putString("name", applicant.name);
            bundle.putString("phone", applicant.phone);
            bundle.putString("email",
                    applicant.email != null ? applicant.email : "");
            bundle.putString("skills", applicant.skills);
            bundle.putString("jobTitle", applicant.jobTitle);

            Navigation.findNavController(v)
                    .navigate(R.id.ApplicantDetailFragment, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return applicantList.size();
    }

    static class ApplicantViewHolder extends RecyclerView.ViewHolder {

        ItemEmployeeJobCardBinding binding;

        ApplicantViewHolder(ItemEmployeeJobCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}