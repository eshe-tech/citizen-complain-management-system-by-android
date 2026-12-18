package com.example.citizencomplainmanagementsystembyandroid.ui.complaint;

import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.citizencomplainmanagementsystembyandroid.databinding.ActivityCreateComplaintBinding;
import com.example.citizencomplainmanagementsystembyandroid.model.Category;
import com.example.citizencomplainmanagementsystembyandroid.model.Complaint;
import com.example.citizencomplainmanagementsystembyandroid.model.CreateComplaintRequest;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiClient;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class CreateComplaintActivity extends AppCompatActivity {
    private ActivityCreateComplaintBinding binding;
    private List<Category> categoriesList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        binding = ActivityCreateComplaintBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemBarInsets();

        binding.btnBack.setOnClickListener(v -> finish());

        setupPrioritySpinner();
        loadCategories();

        binding.btnSubmit.setOnClickListener(v -> submitComplaint());
    }

    private void applySystemBarInsets() {
        int toolbarPaddingTop = binding.toolbarHeader.getPaddingTop();
        int footerPaddingBottom = binding.actionFooter.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            binding.toolbarHeader.setPadding(
                    binding.toolbarHeader.getPaddingLeft(),
                    toolbarPaddingTop + systemBars.top,
                    binding.toolbarHeader.getPaddingRight(),
                    binding.toolbarHeader.getPaddingBottom());
                    binding.actionFooter.setPadding(
                        binding.actionFooter.getPaddingLeft(),
                        binding.actionFooter.getPaddingTop(),
                        binding.actionFooter.getPaddingRight(),
                        footerPaddingBottom + systemBars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    private void setupPrioritySpinner() {
        String[] priorities = new String[]{"low", "medium", "high", "urgent"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, priorities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerPriority.setAdapter(adapter);
        binding.spinnerPriority.setSelection(1); // Default medium
    }

    private void loadCategories() {
        ApiService api = ApiClient.getService(this);
        api.getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoriesList = response.body();
                    ArrayAdapter<Category> categoryAdapter = new ArrayAdapter<>(CreateComplaintActivity.this, android.R.layout.simple_spinner_item, categoriesList);
                    categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerCategory.setAdapter(categoryAdapter);
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                Toast.makeText(CreateComplaintActivity.this, "Unable to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void submitComplaint() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String description = binding.etDescription.getText() != null ? binding.etDescription.getText().toString().trim() : "";
        String targetOffice = binding.etTargetOffice.getText() != null ? binding.etTargetOffice.getText().toString().trim() : "";
        String location = binding.etLocation.getText() != null ? binding.etLocation.getText().toString().trim() : "";
        boolean isAnonymous = binding.switchAnonymous.isChecked();

        if (title.isEmpty()) {
            binding.etTitle.setError("Title is required");
            return;
        }
        if (description.isEmpty()) {
            binding.etDescription.setError("Description is required");
            return;
        }

        String categoryId = null;
        if (binding.spinnerCategory.getSelectedItem() instanceof Category) {
            categoryId = ((Category) binding.spinnerCategory.getSelectedItem()).getCategoryId();
        }

        String priority = binding.spinnerPriority.getSelectedItem() != null ?
                binding.spinnerPriority.getSelectedItem().toString() : "medium";

        binding.btnSubmit.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        CreateComplaintRequest request = new CreateComplaintRequest(
                title, description, categoryId, priority, targetOffice, location, isAnonymous, "email"
        );

        ApiService api = ApiClient.getService(this);
        api.createComplaint(request).enqueue(new Callback<Complaint>() {
            @Override
            public void onResponse(Call<Complaint> call, Response<Complaint> response) {
                binding.btnSubmit.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    Complaint created = response.body();
                    showSuccessDialog(created.getReferenceCode());
                } else {
                    Toast.makeText(CreateComplaintActivity.this, "Failed to submit complaint", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Complaint> call, Throwable t) {
                binding.btnSubmit.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(CreateComplaintActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showSuccessDialog(String referenceCode) {
        new AlertDialog.Builder(this)
                .setTitle("Complaint Registered!")
                .setMessage("Your official tracking reference code is:\n\n" + referenceCode + "\n\nYou can track updates and progress timeline from your dashboard.")
                .setPositiveButton("View Complaints", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
}
