package com.example.jobconnect;

import android.os.Bundle;
import org.json.JSONObject;
import android.view.LayoutInflater;
import android.view.View;
import java.io.File;
import android.graphics.Bitmap;
import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import android.view.ViewGroup;
import android.app.DatePickerDialog;
import java.util.Calendar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import android.app.AlertDialog;
import android.content.Intent;
import android.provider.MediaStore;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.example.jobconnect.databinding.FragmentEmployeeProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class EmployeeProfileFragment extends Fragment {

    private FragmentEmployeeProfileBinding binding;
    private DatabaseReference employeeRef;
    private String uid;
    private Uri imageUri;
    private StorageReference storageRef;
    private String uploadedImageUrl = "";
    private static final int PICK_IMAGE = 1;
    private static final int CAMERA_IMAGE = 2;
    private static final int CAMERA_PERMISSION_CODE = 200;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentEmployeeProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        storageRef = FirebaseStorage.getInstance().getReference("profileImages");

        employeeRef = FirebaseDatabase.getInstance()
                .getReference("Employees")
                .child(uid);

        loadEmployeeProfile();

        binding.imgProfile.setOnClickListener(v -> {

            String[] options = {"Take Photo", "Choose from Gallery", "Remove Photo"};

            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Select Profile Picture");

            builder.setItems(options, (dialog, which) -> {

                if (which == 0) {

                    if (ContextCompat.checkSelfPermission(
                            requireContext(),
                            Manifest.permission.CAMERA
                    ) != PackageManager.PERMISSION_GRANTED) {

                        ActivityCompat.requestPermissions(
                                requireActivity(),
                                new String[]{Manifest.permission.CAMERA},
                                CAMERA_PERMISSION_CODE
                        );

                    } else {

                        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        startActivityForResult(cameraIntent, CAMERA_IMAGE);
                    }

                } else if (which == 1) {

                    Intent galleryIntent = new Intent(
                            Intent.ACTION_PICK,
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                    );

                    startActivityForResult(galleryIntent, PICK_IMAGE);

                } else if (which == 2) {

                    employeeRef.child("profileImage").removeValue();

                    binding.imgProfile.setImageResource(R.drawable.default_profile);

                    ToastUtils.showToast(requireContext(),"Profile picture removed");
                }
            });

            builder.show();
        });

        binding.etDob.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(
                    requireContext(),
                    (view1, selectedYear, selectedMonth, selectedDay) -> {

                        String dob = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        binding.etDob.setText(dob);
                    },
                    year,
                    month,
                    day
            );

            datePicker.show();
        });

        binding.btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void loadEmployeeProfile() {

        employeeRef.get().addOnSuccessListener(snapshot -> {

            if (snapshot.exists()) {

                String imageUrl = snapshot.child("profileImage").getValue(String.class);

                if (imageUrl != null && !imageUrl.isEmpty()) {

                    Glide.with(requireContext())
                            .load(imageUrl)
                            .placeholder(R.drawable.default_profile)
                            .into(binding.imgProfile);

                } else {

                    binding.imgProfile.setImageResource(R.drawable.default_profile);
                }

                binding.etName.setText(snapshot.child("name").getValue(String.class));
                binding.etPhone.setText(snapshot.child("phone").getValue(String.class));

                String dob = snapshot.child("dob").getValue(String.class);

                if (dob != null) {
                    binding.etDob.setText(dob);
                }

                binding.etDepartment.setText(snapshot.child("department").getValue(String.class));
                binding.etSkills.setText(snapshot.child("skills").getValue(String.class));
            }
        });
    }

    private void saveProfile() {

        String name = binding.etName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String dob = binding.etDob.getText().toString().trim();
        String department = binding.etDepartment.getText().toString().trim();
        String skills = binding.etSkills.getText().toString().trim();

        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            binding.etName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            binding.etPhone.setError("Phone number is required");
            binding.etPhone.requestFocus();
            return;
        }

        if (!phone.matches("\\d{10}")) {
            binding.etPhone.setError("Enter a valid 10-digit phone number");
            binding.etPhone.requestFocus();
            return;
        }

        if (department.isEmpty()) {
            binding.etDepartment.setError("Department is required");
            binding.etDepartment.requestFocus();
            return;
        }

        employeeRef.child("name").setValue(name);
        employeeRef.child("phone").setValue(phone);
        employeeRef.child("dob").setValue(dob);
        employeeRef.child("department").setValue(department);

        employeeRef.child("skills").setValue(skills)
                .addOnSuccessListener(aVoid -> {

                    if (!uploadedImageUrl.isEmpty()) {
                        employeeRef.child("profileImage").setValue(uploadedImageUrl);
                    }

                    ToastUtils.showToast(requireContext(),"Profile saved successfully");

                    goToDashboard();
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != getActivity().RESULT_OK || data == null) return;

        if (requestCode == PICK_IMAGE) {

            imageUri = data.getData();
            binding.imgProfile.setImageURI(imageUri);

            uploadProfileImage();
        }

        if (requestCode == CAMERA_IMAGE) {

            Bitmap photo = (Bitmap) data.getExtras().get("data");

            Uri tempUri = getImageUri(photo);
            imageUri = tempUri;

            binding.imgProfile.setImageBitmap(photo);

            uploadProfileImage();
        }
    }

    private void uploadProfileImage() {

        if (imageUri == null) return;

        String cloudName = "dcaxwxbmd";
        String uploadPreset = "profile_upload";
        String uploadUrl = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";

        new Thread(() -> {

            try {

                OkHttpClient client = new OkHttpClient();

                InputStream inputStream =
                        requireContext().getContentResolver().openInputStream(imageUri);

                byte[] imageBytes = inputStream.readAllBytes();

                RequestBody fileBody =
                        RequestBody.create(imageBytes, MediaType.parse("image/*"));

                MultipartBody requestBody =
                        new MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart("upload_preset", uploadPreset)
                                .addFormDataPart("file", "profile.jpg", fileBody)
                                .build();

                Request request =
                        new Request.Builder()
                                .url(uploadUrl)
                                .post(requestBody)
                                .build();

                Response response = client.newCall(request).execute();

                String responseBody = response.body().string();

                JSONObject jsonObject = new JSONObject(responseBody);

                uploadedImageUrl = jsonObject.getString("secure_url");

                employeeRef.child("profileImage").setValue(uploadedImageUrl);

                if (getActivity() != null) {

                    getActivity().runOnUiThread(() -> {

                        if (binding != null) {

                            Glide.with(requireContext())
                                    .load(uploadedImageUrl)
                                    .placeholder(R.drawable.ic_profile_placeholder)
                                    .into(binding.imgProfile);
                        }

                        ToastUtils.showToast(requireContext(),"Profile picture updated");
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).start();
    }

    private Uri getImageUri(Bitmap bitmap) {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);

        String path = MediaStore.Images.Media.insertImage(
                requireContext().getContentResolver(),
                bitmap,
                "ProfilePic",
                null
        );

        return Uri.parse(path);
    }

    private void goToDashboard() {

        NavHostFragment.findNavController(this)
                .navigate(R.id.action_EmployeeProfileFragment_to_SecondFragment);
    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();
        binding = null;
    }
}