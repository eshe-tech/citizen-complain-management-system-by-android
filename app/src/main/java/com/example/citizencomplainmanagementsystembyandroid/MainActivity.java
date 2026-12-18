package com.example.citizencomplainmanagementsystembyandroid;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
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
import com.example.citizencomplainmanagementsystembyandroid.util.ThemePreferences;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ComplaintAdapter.OnComplaintClickListener {
    private static final String STATE_SHOWING_PROFILE = "showing_profile";
    private static final String STATE_SHOWING_METRICS = "showing_metrics";

    private ActivityMainBinding binding;
    private SessionManager session;
    private ComplaintAdapter adapter;
    private boolean showingProfile;
    private boolean showingMetrics;
    private List<Complaint> fullComplaintList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applySystemBarInsets();
        showingProfile = savedInstanceState != null
            && savedInstanceState.getBoolean(STATE_SHOWING_PROFILE, false);
        showingMetrics = savedInstanceState != null
            && savedInstanceState.getBoolean(STATE_SHOWING_METRICS, false);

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
        setupProfileScreen();
        binding.btnRetryMetrics.setOnClickListener(v -> loadDashboardStats());
        binding.btnRetryDashboard.setOnClickListener(v -> loadData());

        if (showingProfile) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        } else if (showingMetrics) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_analytics);
        }

        binding.swipeRefresh.setOnRefreshListener(this::loadData);
        binding.fabNewComplaint.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CreateComplaintActivity.class));
        });

        loadData();
    }

    private void applySystemBarInsets() {
        int topBarPaddingTop = binding.topBar.getPaddingTop();
        int bottomNavigationPaddingBottom = binding.bottomNavigation.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            binding.topBar.setPadding(
                    binding.topBar.getPaddingLeft(),
                    topBarPaddingTop + systemBars.top,
                    binding.topBar.getPaddingRight(),
                    binding.topBar.getPaddingBottom());
            binding.bottomNavigation.setPadding(
                    binding.bottomNavigation.getPaddingLeft(),
                    binding.bottomNavigation.getPaddingTop(),
                    binding.bottomNavigation.getPaddingRight(),
                    bottomNavigationPaddingBottom + systemBars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn()) {
            loadData();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(STATE_SHOWING_PROFILE, showingProfile);
        outState.putBoolean(STATE_SHOWING_METRICS, showingMetrics);
        super.onSaveInstanceState(outState);
    }

    private void setupUserHeader() {
        User user = session.getUser();
        binding.tvHeaderSubtitle.setText("Mizan-Tepi City Services");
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
            if (fullComplaintList.isEmpty()) {
                showEmptyState("No reports yet", false);
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
            }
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
        if (filtered.isEmpty()) {
            showEmptyState("No matching reports", false);
        } else {
            binding.layoutEmptyState.setVisibility(View.GONE);
        }
    }

    private void setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showHomeScreen("Recent Complaints");
                adapter.updateList(fullComplaintList);
                return true;
            } else if (id == R.id.nav_complaints) {
                showHomeScreen("All My Complaints");
                adapter.updateList(fullComplaintList);
                return true;
            } else if (id == R.id.nav_add) {
                startActivity(new Intent(MainActivity.this, CreateComplaintActivity.class));
                return false;
            } else if (id == R.id.nav_analytics) {
                showMetricsScreen();
                return true;
            } else if (id == R.id.nav_profile) {
                showProfileScreen();
                return true;
            }
            return false;
        });
    }

    private void loadData() {
        binding.swipeRefresh.setRefreshing(true);
        binding.layoutEmptyState.setVisibility(View.GONE);
        binding.btnRetryDashboard.setVisibility(View.GONE);
        ApiService api = ApiClient.getService(this);

        loadDashboardStats();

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
                    filterComplaints(binding.etSearch.getText().toString().trim());
                } else if (response.code() == 401) {
                    session.clearSession();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                } else if (fullComplaintList.isEmpty()) {
                    showEmptyState("Couldn't load reports", true);
                }
            }

            @Override
            public void onFailure(Call<List<Complaint>> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                if (fullComplaintList.isEmpty()) {
                    showEmptyState("Couldn't load reports", true);
                } else {
                    Toast.makeText(MainActivity.this, "Couldn't refresh reports", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadDashboardStats() {
        binding.tvMetricsError.setVisibility(View.GONE);
        binding.btnRetryMetrics.setVisibility(View.GONE);
        ApiService api = ApiClient.getService(this);
        api.getDashboardStats().enqueue(new Callback<DashboardStats>() {
            @Override
            public void onResponse(Call<DashboardStats> call, Response<DashboardStats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateDashboardStats(response.body());
                } else {
                    showMetricsLoadError();
                }
            }

            @Override
            public void onFailure(Call<DashboardStats> call, Throwable t) {
                showMetricsLoadError();
            }
        });
    }

    private void updateDashboardStats(DashboardStats stats) {
        binding.tvStatTotal.setText(String.valueOf(stats.getTotalComplaints()));
        binding.tvStatPending.setText(String.valueOf(stats.getInProgress() + stats.getPendingReview()));
        binding.tvStatResolved.setText(String.valueOf(stats.getResolved()));
        binding.tvMetricTotal.setText(String.valueOf(stats.getTotalComplaints()));
        binding.tvMetricPendingReview.setText(String.valueOf(stats.getPendingReview()));
        binding.tvMetricInProgress.setText(String.valueOf(stats.getInProgress()));
        binding.tvMetricResolved.setText(String.valueOf(stats.getResolved()));
        binding.tvMetricRejected.setText(String.valueOf(stats.getRejected()));
        binding.tvMetricOverdue.setText(String.valueOf(stats.getOverdue()));
        binding.tvMetricRating.setText(String.format(Locale.getDefault(), "%.1f", stats.getAvgRating()));
    }

    private void showMetricsLoadError() {
        setStatsUnavailable();
        binding.tvMetricsError.setVisibility(View.VISIBLE);
        binding.btnRetryMetrics.setVisibility(View.VISIBLE);
    }

    private void showMetricsScreen() {
        showingProfile = false;
        showingMetrics = true;
        binding.layoutHomeView.setVisibility(View.GONE);
        binding.layoutProfileView.setVisibility(View.GONE);
        binding.layoutMetricsView.setVisibility(View.VISIBLE);
        binding.swipeRefresh.setEnabled(false);
        binding.fabNewComplaint.setVisibility(View.GONE);
        binding.tvHeaderTitle.setText("Metrics");
        binding.tvHeaderSubtitle.setText("Complaint status overview");
        loadDashboardStats();
    }

    private void showEmptyState(String message, boolean showRetry) {
        binding.tvEmptyState.setText(message);
        binding.btnRetryDashboard.setVisibility(showRetry ? View.VISIBLE : View.GONE);
        binding.layoutEmptyState.setVisibility(View.VISIBLE);
    }

    private void setStatsUnavailable() {
        binding.tvStatTotal.setText("--");
        binding.tvStatPending.setText("--");
        binding.tvStatResolved.setText("--");
        binding.tvMetricTotal.setText("--");
        binding.tvMetricPendingReview.setText("--");
        binding.tvMetricInProgress.setText("--");
        binding.tvMetricResolved.setText("--");
        binding.tvMetricRejected.setText("--");
        binding.tvMetricOverdue.setText("--");
        binding.tvMetricRating.setText("--");
    }

    @Override
    public void onComplaintClick(Complaint complaint) {
        Intent intent = new Intent(this, ComplaintDetailActivity.class);
        intent.putExtra("complaint_id", complaint.getComplaintId());
        startActivity(intent);
    }

    private void setupProfileScreen() {
        User u = session.getUser();
        String name = u != null && u.getFullName() != null ? u.getFullName() : "User";
        binding.tvProfileName.setText(name);
        binding.tvProfileInitials.setText(getInitials(name));
        binding.tvProfileRole.setText(u != null && u.isStaffOrAdmin() ? "Staff / Officer" : "Citizen account");
        binding.tvProfileEmail.setText(u != null && u.getEmail() != null ? u.getEmail() : "Not provided");
        binding.tvProfilePhone.setText(u != null && u.getPhone() != null ? u.getPhone() : "Not provided");
        binding.switchDarkMode.setChecked(ThemePreferences.isDarkMode(this));
        binding.switchDarkMode.setOnCheckedChangeListener((button, checked) ->
                ThemePreferences.setDarkMode(this, checked));
        binding.btnSignOut.setOnClickListener(v -> {
            session.clearSession();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void showProfileScreen() {
        showingProfile = true;
        showingMetrics = false;
        binding.layoutHomeView.setVisibility(View.GONE);
        binding.layoutProfileView.setVisibility(View.VISIBLE);
        binding.layoutMetricsView.setVisibility(View.GONE);
        binding.swipeRefresh.setEnabled(false);
        binding.fabNewComplaint.setVisibility(View.GONE);
        binding.tvHeaderTitle.setText("Your profile");
        binding.tvHeaderSubtitle.setText("Account and preferences");
    }

    private void showHomeScreen(String sectionTitle) {
        showingProfile = false;
        showingMetrics = false;
        binding.layoutProfileView.setVisibility(View.GONE);
        binding.layoutMetricsView.setVisibility(View.GONE);
        binding.layoutHomeView.setVisibility(View.VISIBLE);
        binding.swipeRefresh.setEnabled(true);
        binding.fabNewComplaint.setVisibility(View.VISIBLE);
        binding.tvSectionTitle.setText(sectionTitle);
        setupUserHeader();
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "U";
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
