package com.example.citizencomplainmanagementsystembyandroid;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.citizencomplainmanagementsystembyandroid.databinding.ActivityMainBinding;
import com.example.citizencomplainmanagementsystembyandroid.model.Complaint;
import com.example.citizencomplainmanagementsystembyandroid.model.DashboardStats;
import com.example.citizencomplainmanagementsystembyandroid.model.User;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiClient;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiService;
import com.example.citizencomplainmanagementsystembyandroid.ui.adapter.ComplaintAdapter;
import com.example.citizencomplainmanagementsystembyandroid.ui.auth.LoginActivity;
import com.example.citizencomplainmanagementsystembyandroid.ui.complaint.ComplaintDetailActivity;
import com.example.citizencomplainmanagementsystembyandroid.ui.complaint.CreateComplaintActivity;
import com.example.citizencomplainmanagementsystembyandroid.util.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ComplaintAdapter.OnComplaintClickListener {
    private ActivityMainBinding binding;
    private SessionManager session;
    private ComplaintAdapter adapter;
    private List<Complaint> fullComplaintList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupUserHeader();
        setupRecyclerView();
        setupBottomNav();
        setupSearchFilter();

        binding.swipeRefresh.setOnRefreshListener(this::loadData);
        binding.fabNewComplaint.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CreateComplaintActivity.class));
        });

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn()) {
            loadData();
        }
    }

    private void setupUserHeader() {
        User user = session.getUser();
        if (user != null) {
            binding.tvHeaderTitle.setText("Hello, " + user.getFullName());
            if (user.isStaffOrAdmin()) {
                binding.tvRoleBadge.setText("OFFICER / STAFF");
            } else {
                binding.tvRoleBadge.setText("CITIZEN");
            }
        }
    }

    private void setupRecyclerView() {
        adapter = new ComplaintAdapter(this, new ArrayList<>(), this);
        binding.rvComplaints.setLayoutManager(new LinearLayoutManager(this));
        binding.rvComplaints.setAdapter(adapter);
    }

    private void setupSearchFilter() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterComplaints(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterComplaints(String query) {
        if (query.isEmpty()) {
            adapter.updateList(fullComplaintList);
            return;
        }
        List<Complaint> filtered = new ArrayList<>();
        for (Complaint c : fullComplaintList) {
            boolean matchRef = c.getReferenceCode() != null && c.getReferenceCode().toLowerCase().contains(query.toLowerCase());
            boolean matchTitle = c.getTitle() != null && c.getTitle().toLowerCase().contains(query.toLowerCase());
            boolean matchCategory = c.getCategoryName() != null && c.getCategoryName().toLowerCase().contains(query.toLowerCase());
            if (matchRef || matchTitle || matchCategory) {
                filtered.add(c);
            }
        }
        adapter.updateList(filtered);
    }

    private void setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                binding.tvSectionTitle.setText("Recent Complaints");
                adapter.updateList(fullComplaintList);
                return true;
            } else if (id == R.id.nav_complaints) {
                binding.tvSectionTitle.setText("All My Complaints");
                adapter.updateList(fullComplaintList);
                return true;
            } else if (id == R.id.nav_add) {
                startActivity(new Intent(MainActivity.this, CreateComplaintActivity.class));
                return false;
            } else if (id == R.id.nav_analytics) {
                showDashboardStatsDialog();
                return false;
            } else if (id == R.id.nav_profile) {
                showProfileDialog();
                return false;
            }
            return false;
        });
    }

    private void loadData() {
        binding.swipeRefresh.setRefreshing(true);
        ApiService api = ApiClient.getService(this);

        // Load stats
        api.getDashboardStats().enqueue(new Callback<DashboardStats>() {
            @Override
            public void onResponse(Call<DashboardStats> call, Response<DashboardStats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DashboardStats stats = response.body();
                    binding.tvStatTotal.setText(String.valueOf(stats.getTotalComplaints()));
                    binding.tvStatPending.setText(String.valueOf(stats.getInProgress() + stats.getPendingReview()));
                    binding.tvStatResolved.setText(String.valueOf(stats.getResolved()));
                }
            }

            @Override
            public void onFailure(Call<DashboardStats> call, Throwable t) {}
        });

        // Load complaints list
        User user = session.getUser();
        Call<List<Complaint>> complaintCall;
        if (user != null && user.isStaffOrAdmin()) {
            complaintCall = api.getIntakeQueue();
        } else {
            complaintCall = api.getMyComplaints();
        }

        complaintCall.enqueue(new Callback<List<Complaint>>() {
            @Override
            public void onResponse(Call<List<Complaint>> call, Response<List<Complaint>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    fullComplaintList = response.body();
                    adapter.updateList(fullComplaintList);
                    if (fullComplaintList.isEmpty()) {
                        binding.tvEmptyState.setVisibility(View.VISIBLE);
                    } else {
                        binding.tvEmptyState.setVisibility(View.GONE);
                    }
                } else if (response.code() == 401) {
                    session.clearSession();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                }
            }

            @Override
            public void onFailure(Call<List<Complaint>> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(MainActivity.this, "Failed to load complaints: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onComplaintClick(Complaint complaint) {
        Intent intent = new Intent(this, ComplaintDetailActivity.class);
        intent.putExtra("complaint_id", complaint.getComplaintId());
        startActivity(intent);
    }

    private void showDashboardStatsDialog() {
        ApiService api = ApiClient.getService(this);
        api.getDashboardStats().enqueue(new Callback<DashboardStats>() {
            @Override
            public void onResponse(Call<DashboardStats> call, Response<DashboardStats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DashboardStats s = response.body();
                    String msg = "Total Complaints: " + s.getTotalComplaints() +
                            "\nPending Review: " + s.getPendingReview() +
                            "\nIn Progress: " + s.getInProgress() +
                            "\nResolved: " + s.getResolved() +
                            "\nRejected: " + s.getRejected() +
                            "\nOverdue Cases: " + s.getOverdue() +
                            "\nAvg Rating: " + String.format("%.1f / 5.0", s.getAvgRating());

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Mizan-Tepi Executive Metrics")
                            .setMessage(msg)
                            .setPositiveButton("OK", null)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<DashboardStats> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Unable to fetch dashboard stats", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showProfileDialog() {
        User u = session.getUser();
        String name = u != null ? u.getFullName() : "User";
        String email = u != null ? u.getEmail() : "";
        String phone = u != null ? (u.getPhone() != null ? u.getPhone() : "N/A") : "N/A";

        new AlertDialog.Builder(this)
                .setTitle("Account Profile")
                .setMessage("Name: " + name + "\nEmail: " + email + "\nPhone: " + phone + "\nRole: " + (u != null && u.isStaffOrAdmin() ? "Staff / Officer" : "Citizen"))
                .setPositiveButton("Close", null)
                .setNegativeButton("Sign Out", (dialog, which) -> {
                    session.clearSession();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                })
                .show();
    }
}
