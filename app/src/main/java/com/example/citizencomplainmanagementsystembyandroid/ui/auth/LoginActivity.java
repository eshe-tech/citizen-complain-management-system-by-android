package com.example.citizencomplainmanagementsystembyandroid.ui.auth;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.citizencomplainmanagementsystembyandroid.MainActivity;
import com.example.citizencomplainmanagementsystembyandroid.databinding.ActivityLoginBinding;
import com.example.citizencomplainmanagementsystembyandroid.model.AuthResponse;
import com.example.citizencomplainmanagementsystembyandroid.model.LoginRequest;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiClient;
import com.example.citizencomplainmanagementsystembyandroid.network.ApiService;
import com.example.citizencomplainmanagementsystembyandroid.util.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = new SessionManager(this);
        session.setBaseUrl("http://192.168.137.219:4000/");
        ApiClient.resetClient();

        if (session.isLoggedIn()) {
            startMainActivity();
            return;
        }

        binding.etEmail.setText("citizen@demo.local");
        binding.etPassword.setText("Demo123!");

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        binding.tvConfigServer.setOnClickListener(v -> showServerConfigDialog());
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            binding.etEmail.setError("Email is required");
            return;
        }
        if (password.isEmpty()) {
            binding.etPassword.setError("Password is required");
            return;
        }

        binding.btnLogin.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiService api = ApiClient.getService(this);
        api.login(new LoginRequest(email, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                binding.btnLogin.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    session.saveAuthSession(auth.getToken(), auth.getUser());
                    Toast.makeText(LoginActivity.this, "Welcome " + auth.getUser().getFullName(), Toast.LENGTH_SHORT).show();
                    startMainActivity();
                } else {
                    String msg = "Login failed. Please check your credentials.";
                    if (response.code() == 401) {
                        msg = "Invalid email or password.";
                    }
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                binding.btnLogin.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(LoginActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showServerConfigDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Server URL Configuration");

        final EditText input = new EditText(this);
        input.setHint("http://10.0.2.2:4000/");
        input.setText(session.getBaseUrl());
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newUrl = input.getText().toString().trim();
            if (!newUrl.isEmpty()) {
                session.setBaseUrl(newUrl);
                ApiClient.resetClient();
                Toast.makeText(this, "Server URL updated", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
