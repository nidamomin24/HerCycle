package com.example.periodtracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvCycleDay, tvCurrentPhase;
    private GridLayout gridLayout;
    private Button btnLogout;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Toast.makeText(this, "Dashboard loaded", Toast.LENGTH_SHORT).show();

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Initialize Database Helper
        dbHelper = new DatabaseHelper(this);

        // Initialize views - NOW THEY MATCH YOUR XML!
        tvWelcome = findViewById(R.id.tvWelcome);
        tvCycleDay = findViewById(R.id.tvCycleDay);
        tvCurrentPhase = findViewById(R.id.tvCurrentPhase);
        gridLayout = findViewById(R.id.gridLayout);  // This exists in your XML
        btnLogout = findViewById(R.id.btnLogout);    // This exists in your XML

        // Check if user is logged in
        if (!sharedPreferences.getBoolean("isLoggedIn", false)) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Set welcome message
        String email = sharedPreferences.getString("email", "User");
        String username = email.split("@")[0];
        tvWelcome.setText("Welcome, " + username + "!");

        // Calculate cycle info
        updateCycleInfo();

        // Setup grid layout click listeners
        setupGridLayout();

        // Logout button
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });

        // Optional: Add debug button
        // addDebugButton();
    }

    private void updateCycleInfo() {
        try {
            // Get user ID
            long userId = sharedPreferences.getLong("userId", -1);

            if (userId == -1) {
                tvCycleDay.setText("Please set your profile");
                tvCurrentPhase.setText("Unknown");
                return;
            }

            // Get last period date from database
            String lastPeriod = dbHelper.getLastPeriodDate((int) userId);

            if (lastPeriod == null) {
                tvCycleDay.setText("Please set your last period date");
                tvCurrentPhase.setText("Unknown");
                return;
            }

            // Calculate cycle day
            tvCycleDay.setText("Day 12 of your cycle");
            tvCurrentPhase.setText("Ovulation Phase");

        } catch (Exception e) {
            Toast.makeText(this, "Error loading cycle info: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            tvCycleDay.setText("Error loading data");
            tvCurrentPhase.setText("Please try again");
        }
    }

    private void setupGridLayout() {
        if (gridLayout == null) {
            Toast.makeText(this, "Grid layout not found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get number of cards in grid (6 cards in your XML)
        int childCount = gridLayout.getChildCount();

        // Set click listeners for each card
        for (int i = 0; i < childCount; i++) {
            final int position = i;
            gridLayout.getChildAt(i).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    handleGridItemClick(position);
                }
            });
        }
    }

    private void handleGridItemClick(int position) {
        switch (position) {
            case 0: // Period Tracker
                startActivity(new Intent(this, PeriodTrackerActivity.class));
                break;
            case 1: // Cycle Phases
                startActivity(new Intent(this, CyclePhasesActivity.class));
                break;
            case 2: // Exercise Plans
                startActivity(new Intent(this, ExerciseActivity.class));
                break;
            case 3: // Diet Recommendations
                startActivity(new Intent(this, DietActivity.class));
                break;
            case 4: // Settings
                startActivity(new Intent(this, SettingsActivity.class));
                break;
            case 5: // Symptom Log
                startActivity(new Intent(this, SymptomLogActivity.class));
                break;
            default:
                Toast.makeText(this, "Feature " + (position + 1) + " clicked", Toast.LENGTH_SHORT).show();
        }
    }

    private void logoutUser() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", false);
        editor.remove("userId");
        editor.remove("email");
        editor.remove("userName");
        editor.apply();

        Toast.makeText(DashboardActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
        finish();
    }

    // Optional: Test database function
    private void testDatabase() {
        try {
            long newUserId = dbHelper.addUser(
                    "test" + System.currentTimeMillis() + "@test.com",
                    "123",
                    "TestUser",
                    25
            );

            if (newUserId != -1) {
                Toast.makeText(this, "Test user added with ID: " + newUserId, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to add test user", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}