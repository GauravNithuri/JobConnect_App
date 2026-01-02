package com.example.jobconnect;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.databinding.ItemEmployeeJobCardBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class EmployeeJobAdapter
        extends RecyclerView.Adapter<EmployeeJobAdapter.JobViewHolder> {

    private List<Job> jobList;
    private String employeeUid;

    public EmployeeJobAdapter(List<Job> jobList) {
        this.jobList = jobList;
        employeeUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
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

        checkApplicationStatus(job, holder);
    }

    // ---------------- CHECK IF ALREADY APPLIED ----------------
    private void checkApplicationStatus(Job job, JobViewHolder holder) {

        DatabaseReference jobsRef = FirebaseDatabase.getInstance()
                .getReference("Jobs");

        jobsRef.orderByChild("jobId")
                .equalTo(job.jobId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    for (var ds : snapshot.getChildren()) {

                        DatabaseReference appRef = ds.getRef()
                                .child("Applications")
                                .child(employeeUid);

                        appRef.get().addOnSuccessListener(appSnap -> {

                            if (appSnap.exists()) {
                                setAppliedState(holder);
                            } else {
                                setApplyState(job, holder);
                            }
                        });
                    }
                });
    }

    // ---------------- APPLY STATE ----------------
    private void setApplyState(Job job, JobViewHolder holder) {

        holder.binding.btnApply.setText("Apply");
        holder.binding.btnApply.setEnabled(true);

        holder.binding.btnApply.setOnClickListener(v ->
                applyForJob(job, holder)
        );
    }

    // ---------------- APPLIED STATE ----------------
    private void setAppliedState(JobViewHolder holder) {

        holder.binding.btnApply.setText("Applied");
        holder.binding.btnApply.setEnabled(false);
        holder.binding.btnApply.setBackgroundColor(Color.GRAY);
    }

    // ---------------- APPLY JOB ----------------
    private void applyForJob(Job job, JobViewHolder holder) {

        DatabaseReference jobsRef = FirebaseDatabase.getInstance()
                .getReference("Jobs");

        jobsRef.orderByChild("jobId")
                .equalTo(job.jobId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    for (var ds : snapshot.getChildren()) {

                        DatabaseReference appRef = ds.getRef()
                                .child("Applications")
                                .child(employeeUid);

                        DatabaseReference employeeRef = FirebaseDatabase.getInstance()
                                .getReference("Employees")
                                .child(employeeUid);

                        employeeRef.get().addOnSuccessListener(empSnap -> {

                            appRef.child("name").setValue(empSnap.child("name").getValue());
                            appRef.child("phone").setValue(empSnap.child("phone").getValue());
                            appRef.child("skills").setValue(empSnap.child("skills").getValue());
                            appRef.child("status").setValue("Applied");

                            // ✅ GLOBAL APPLICATION TRACKING (CORRECT PLACE)
                            FirebaseDatabase.getInstance()
                                    .getReference("Applications")
                                    .child(employeeUid)
                                    .child(ds.getKey())   // jobFirebaseKey
                                    .setValue(true);

                            Toast.makeText(holder.itemView.getContext(),
                                    "Applied successfully",
                                    Toast.LENGTH_SHORT).show();

                            // 🔥 Update UI instantly
                            setAppliedState(holder);
                        });
                    }
                });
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
