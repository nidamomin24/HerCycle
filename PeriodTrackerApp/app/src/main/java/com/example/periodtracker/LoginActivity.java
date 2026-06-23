package com.example.periodtracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etConfirmPassword;
    private Button btnLogin;
    private TextView tvToggleRegister;
    private boolean isRegisterMode = false;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvToggleRegister = findViewById(R.id.tvToggleRegister);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Check if already logged in
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        // Toggle between login/register
        tvToggleRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isRegisterMode = !isRegisterMode;
                if (isRegisterMode) {
                    btnLogin.setText("Register");
                    tvToggleRegister.setText("Already have an account? Login");
                    etConfirmPassword.setVisibility(View.VISIBLE);
                } else {
                    btnLogin.setText("Login");
                    tvToggleRegister.setText("Create New Account");
                    etConfirmPassword.setVisibility(View.GONE);
                }
            }
        });

        // Login/Register button
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (isRegisterMode) {
                    // REGISTER MODE
                    String confirmPassword = etConfirmPassword.getText().toString().trim();

                    if (!password.equals(confirmPassword)) {
                        Toast.makeText(LoginActivity.this, "Passwords don't match", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Extract username from email
                    String username = email.split("@")[0];

                    // Add user to database
                    long userId = databaseHelper.addUser(email, password, username, 0);

                    if (userId != -1) {
                        // Save login state in SharedPreferences
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putBoolean("isLoggedIn", true);
                        editor.putString("email", email);
                        editor.putString("userName", username);
                        editor.putLong("userId", userId);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                        // Go to dashboard
                        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Registration failed. Email may already exist.", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    // LOGIN MODE
                    boolean isValidUser = databaseHelper.checkUser(email, password);

                    if (isValidUser) {
                        // Get user ID from database
                        long userId = databaseHelper.getUserId(email);  // FIXED: using databaseHelper
                        String username = email.split("@")[0];

                        // Save login state in SharedPreferences
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putBoolean("isLoggedIn", true);
                        editor.putString("email", email);
                        editor.putString("userName", username);
                        editor.putLong("userId", userId);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                        // Go to dashboard
                        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Forgot password
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(LoginActivity.this, "Password reset feature coming soon", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}  // END OF LoginActivity - REMOVE ANY DUPLICATE CODE BELOW THIS