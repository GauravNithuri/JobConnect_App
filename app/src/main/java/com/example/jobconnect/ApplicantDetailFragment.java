package com.example.jobconnect;

import android.os.Bundle;
import android.view.View;
import android.content.Intent;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.jobconnect.databinding.FragmentApplicantDetailBinding;

public class ApplicantDetailFragment extends Fragment {

    private FragmentApplicantDetailBinding binding;

    public ApplicantDetailFragment() {
        super(R.layout.fragment_applicant_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding = FragmentApplicantDetailBinding.bind(view);

        Bundle args = getArguments();

        if (args != null) {

            String name = args.getString("name", "");
            String phone = args.getString("phone", "");
            String email = args.getString("email", "");
            String skills = args.getString("skills", "");
            String jobTitle = args.getString("jobTitle", "");

            binding.tvName.setText("Name: " + name);
            binding.tvPhone.setText("Phone: " + phone);
            binding.tvEmail.setText("Email: " + email);
            binding.tvSkills.setText("Skills: " + skills);
            binding.tvJob.setText("Applied Job: " + jobTitle);

            // 📞 Dialer
            binding.btnContact.setOnClickListener(v -> {

                if (!phone.isEmpty()) {

                    Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                    dialIntent.setData(Uri.parse("tel:" + phone));
                    startActivity(dialIntent);

                } else {

                    ToastUtils.showToast(requireContext(),"Phone number not available");

                }
            });

            // 📧 Email feature
            binding.btnAccept.setOnClickListener(v -> {

                if (email.isEmpty()) {
                    ToastUtils.showToast(requireContext(),"Applicant email not available");
                    return;
                }

                String subject = "Job Application Accepted";

                String message =
                        "Hello " + name + ",\n\n" +
                                "Congratulations! Your application for the position of "
                                + jobTitle + " has been accepted.\n\n" +
                                "Our team will contact you soon with further details.\n\n" +
                                "Regards,\nEmployer.";

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");

                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
                intent.putExtra(Intent.EXTRA_SUBJECT, subject);
                intent.putExtra(Intent.EXTRA_TEXT, message);

                intent.setPackage("com.google.android.gm");
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    ToastUtils.showToast(requireContext(), "Gmail not installed");
                }
            });
        }
    }
}