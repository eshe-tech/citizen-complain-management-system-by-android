package com.example.citizencomplainmanagementsystembyandroid.ui.complaint;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.citizencomplainmanagementsystembyandroid.R;
import com.example.citizencomplainmanagementsystembyandroid.databinding.ActivityComplaintDetailBinding;
import com.example.citizencomplainmanagementsystembyandroid.model.Complaint;
import com.example.citizencomplainmanagementsystembyandroid.model.ComplaintUpdate;
import com.example.citizencomplainmanagementsystembyandroid.model.Feedback;
import com.example.citizencomplainmanagementsystembyandroid.model.User;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiClient;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiService;
import com.example.citizencomplainmanagementsystembyandroid.ui.adapter.StatusTimelineAdapter;
import com.example.citizencomplainmanagementsystembyandroid.util.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.HashMap;
import java.util.Map;

public class ComplaintDetailActivity extends AppCompatActivity {
    private ActivityComplaintDetailBinding binding;
    private SessionManager session;
    private String complaintId;
    private Complaint currentComplaint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityComplaintDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = new SessionManager(this);
        complaintId = getIntent().getStringExtra("complaint_id");

        binding.btnBack.setOnClickListener(v -> finish());

        if (complaintId == null || complaintId.isEmpty()) {
            Toast.makeText(this, "Invalid Complaint ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnAddFollowUp.setOnClickListener(v -> showFollowUpDialog());
        binding.btnOfficerUpdateStatus.setOnClickListener(v -> showOfficerStatusDialog());
        binding.btnRateService.setOnClickListener(v -> showFeedbackDialog());

        loadComplaintDetail();
    }

    private void loadComplaintDetail() {
        binding.progressBar.setVisibility(View.VISIBLE);
        ApiService api = ApiClient.getService(this);

        api.getComplaintDetail(complaintId).enqueue(new Callback<Complaint>() {
            @Override
            public void onResponse(Call<Complaint> call, Response<Complaint> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    currentComplaint = response.body();
                    populateUI(currentComplaint);
                } else {
                    Toast.makeText(ComplaintDetailActivity.this, "Failed to load complaint details", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Complaint> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(ComplaintDetailActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateUI(Complaint c) {
        binding.tvRefHeader.setText(c.getReferenceCode() != null ? c.getReferenceCode() : "");
        binding.tvCategoryName.setText(c.getCategoryName() != null ? c.getCategoryName() : "General Issue");
        binding.tvComplaintTitle.setText(c.getTitle());
        binding.tvDescription.setText(c.getDescription());
        binding.tvTargetOffice.setText("Target Office: " + (c.getTargetOffice() != null ? c.getTargetOffice() : "City Administration"));
        binding.tvLocation.setText("Location: " + (c.getLocationText() != null ? c.getLocationText() : "Not specified"));
        binding.tvSubmittedDate.setText("Submitted: " + (c.getSubmittedAt() != null ? c.getSubmittedAt() : ""));

        String status = c.getStatus() != null ? c.getStatus().toUpperCase() : "SUBMITTED";
        binding.tvStatusBadge.setText(status.replace("_", " "));

        GradientDrawable statusDrawable = new GradientDrawable();
        statusDrawable.setCornerRadius(24f);
        statusDrawable.setColor(getStatusColor(status));
        binding.tvStatusBadge.setBackground(statusDrawable);

        // Timeline
        if (c.getStatusHistory() != null) {
            StatusTimelineAdapter timelineAdapter = new StatusTimelineAdapter(this, c.getStatusHistory());
            binding.rvTimeline.setLayoutManager(new LinearLayoutManager(this));
            binding.rvTimeline.setAdapter(timelineAdapter);
        }

        // Check user role for buttons
        User user = session.getUser();
        if (user != null && user.isStaffOrAdmin()) {
            binding.btnOfficerUpdateStatus.setVisibility(View.VISIBLE);
        } else {
            binding.btnOfficerUpdateStatus.setVisibility(View.GONE);
        }

        if ("RESOLVED".equalsIgnoreCase(status) && !user.isStaffOrAdmin()) {
            binding.btnRateService.setVisibility(View.VISIBLE);
        } else {
            binding.btnRateService.setVisibility(View.GONE);
        }
    }

    private int getStatusColor(String status) {
        switch (status.toUpperCase()) {
            case "SUBMITTED": return Color.parseColor("#007AFF");
            case "UNDER_REVIEW":
            case "UNDER REVIEW": return Color.parseColor("#FF9500");
            case "ASSIGNED": return Color.parseColor("#5856D6");
            case "IN_PROGRESS":
            case "IN PROGRESS": return Color.parseColor("#17A2B8");
            case "RESOLVED": return Color.parseColor("#28A745");
            case "REJECTED": return Color.parseColor("#DC3545");
            default: return Color.parseColor("#6C757D");
        }
    }

    private void showFollowUpDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Follow-up Message");

        final EditText input = new EditText(this);
        input.setHint("Type your message or inquiry...");
        builder.setView(input);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                sendFollowUp(text);
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void sendFollowUp(String text) {
        Map<String, String> body = new HashMap<>();
        body.put("update_text", text);

        ApiService api = ApiClient.getService(this);
        api.addFollowUp(complaintId, body).enqueue(new Callback<ComplaintUpdate>() {
            @Override
            public void onResponse(Call<ComplaintUpdate> call, Response<ComplaintUpdate> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ComplaintDetailActivity.this, "Follow-up added", Toast.LENGTH_SHORT).show();
                    loadComplaintDetail();
                }
            }

            @Override
            public void onFailure(Call<ComplaintUpdate> call, Throwable t) {
                Toast.makeText(ComplaintDetailActivity.this, "Failed to send follow-up", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showOfficerStatusDialog() {
        final String[] statusOptions = new String[]{"under_review", "in_progress", "resolved", "rejected"};
        final String[] displayOptions = new String[]{"Under Review", "In Progress", "Resolved", "Rejected"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Officer: Change Case Status");
        builder.setItems(displayOptions, (dialog, which) -> {
            String chosenStatus = statusOptions[which];
            updateCaseStatus(chosenStatus);
        });
        builder.show();
    }

    private void updateCaseStatus(String newStatus) {
        Map<String, String> body = new HashMap<>();
        body.put("status", newStatus);
        body.put("reason", "Status updated by authorized officer via mobile portal");

        ApiService api = ApiClient.getService(this);
        api.updateStatus(complaintId, body).enqueue(new Callback<Complaint>() {
            @Override
            public void onResponse(Call<Complaint> call, Response<Complaint> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ComplaintDetailActivity.this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                    loadComplaintDetail();
                }
            }

            @Override
            public void onFailure(Call<Complaint> call, Throwable t) {
                Toast.makeText(ComplaintDetailActivity.this, "Failed to update status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showFeedbackDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Rate Resolution Service");

        View view = getLayoutInflater().inflate(R.layout.dialog_feedback, null);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText etFeedback = view.findViewById(R.id.etFeedbackComments);

        builder.setView(view);
        builder.setPositiveButton("Submit Rating", (dialog, which) -> {
            int rating = (int) ratingBar.getRating();
            String comments = etFeedback.getText().toString().trim();

            Feedback feedback = new Feedback(rating, rating >= 4 ? "satisfied" : "neutral", comments);
            ApiService api = ApiClient.getService(this);
            api.submitFeedback(complaintId, feedback).enqueue(new Callback<Feedback>() {
                @Override
                public void onResponse(Call<Feedback> call, Response<Feedback> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ComplaintDetailActivity.this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                        loadComplaintDetail();
                    }
                }

                @Override
                public void onFailure(Call<Feedback> call, Throwable t) {}
            });
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
