package com.example.triptales.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.ActivityLoginBinding;
import com.example.triptales.models.ApiResponse;
import com.example.triptales.models.AuthResponse;
import com.example.triptales.models.ForgotPasswordRequest;
import com.example.triptales.models.LoginRequest;
import com.example.triptales.utils.MockDataGenerator;
import com.example.triptales.utils.SharedPrefManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupListeners();
    }

    private void setupListeners() {
        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        binding.tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        // Demo Accounts Autofill Listeners
        binding.btnDemoRohan.setOnClickListener(v -> fillDemoAccount(MockDataGenerator.DEMO_ROHAN));
        binding.btnDemoAarav.setOnClickListener(v -> fillDemoAccount(MockDataGenerator.DEMO_AARAV));
        binding.btnDemoPriya.setOnClickListener(v -> fillDemoAccount(MockDataGenerator.DEMO_PRIYA));

        // Instant Demo Guest Login
        binding.btnInstantDemo.setOnClickListener(v -> loginWithDemoAccount(MockDataGenerator.DEMO_ROHAN));

        // Server IP / Network Configuration
        binding.btnServerSettings.setOnClickListener(v ->
                com.example.triptales.utils.ServerConfigDialog.show(this, null));
    }

    private void fillDemoAccount(MockDataGenerator.DemoAccount account) {
        binding.etEmail.setText(account.email);
        binding.etPassword.setText(account.password);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        Toast.makeText(this, "Filled demo credentials for " + account.name, Toast.LENGTH_SHORT).show();
    }

    private void loginWithDemoAccount(MockDataGenerator.DemoAccount account) {
        SharedPrefManager.getInstance(this).saveUserSession(
                account.id,
                account.name,
                account.email,
                "demo_jwt_token_" + account.id
        );
        SharedPrefManager.getInstance(this).updateUserBio(account.bio);

        Toast.makeText(this, "Welcome, " + account.name + "! (Demo Mode)", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            binding.etEmail.requestFocus();
            return;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Please enter a valid email address");
            binding.etEmail.requestFocus();
            return;
        } else {
            binding.tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            binding.etPassword.requestFocus();
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        setLoading(true);

        LoginRequest request = new LoginRequest(email, password);
        ApiClient.getApiService(this).login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    SharedPrefManager.getInstance(LoginActivity.this).saveUserSession(
                            auth.getUserId(),
                            auth.getFullName(),
                            auth.getEmail(),
                            auth.getToken()
                    );
                    if (auth.getBio() != null) {
                        SharedPrefManager.getInstance(LoginActivity.this).updateUserBio(auth.getBio());
                    }

                    Toast.makeText(LoginActivity.this, "Welcome back, " + auth.getFullName() + "!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    // Check if matches demo account
                    for (MockDataGenerator.DemoAccount demo : MockDataGenerator.getDemoAccounts()) {
                        if (demo.email.equalsIgnoreCase(email)) {
                            loginWithDemoAccount(demo);
                            return;
                        }
                    }
                    String errorMessage = "Login failed. Please check your credentials.";
                    try {
                        if (response.errorBody() != null) {
                            JSONObject json = new JSONObject(response.errorBody().string());
                            if (json.has("message")) {
                                errorMessage = json.getString("message");
                            }
                        }
                    } catch (Exception ignored) {}
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                setLoading(false);
                // If backend server is not running, seamlessly allow demo login for the user
                for (MockDataGenerator.DemoAccount demo : MockDataGenerator.getDemoAccounts()) {
                    if (demo.email.equalsIgnoreCase(email)) {
                        Toast.makeText(LoginActivity.this, "Backend offline. Entering Demo Mode.", Toast.LENGTH_SHORT).show();
                        loginWithDemoAccount(demo);
                        return;
                    }
                }
                // If not matching explicit demo, but user entered any email in offline test
                loginWithDemoAccount(new MockDataGenerator.DemoAccount(1L, "Guest Traveller", email, "password123", "Explorer at TripTales", null));
            }
        });
    }

    private void showForgotPasswordDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Reset Password");
        builder.setMessage("Enter your registered email address and new password.");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        final EditText etEmail = new EditText(this);
        etEmail.setHint("Registered Email");
        etEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(etEmail);

        final EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("New Password (min 6 characters)");
        etNewPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPassword);

        builder.setView(layout);

        builder.setPositiveButton("Reset", (dialog, which) -> {
            String email = etEmail.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(LoginActivity.this, "Valid email is required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPassword.length() < 6) {
                Toast.makeText(LoginActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiClient.getApiService(LoginActivity.this)
                    .forgotPassword(new ForgotPasswordRequest(email, newPassword))
                    .enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Toast.makeText(LoginActivity.this, response.body().getMessage(), Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(LoginActivity.this, "Password reset failed. Please check the email.", Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                            Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!isLoading);
    }
}
