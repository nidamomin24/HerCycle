package com.example.periodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class DietActivity extends AppCompatActivity {

    private TextView tvCurrentDietPhase, tvDietDescription;
    private Button btnBack;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diet);

        // Initialize views
        tvCurrentDietPhase = findViewById(R.id.tvCurrentDietPhase);
        tvDietDescription = findViewById(R.id.tvDietDescription);
        btnBack = findViewById(R.id.btnBack);

        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Set diet information based on current phase
        setDietBasedOnPhase();

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void setDietBasedOnPhase() {
        long lastPeriodMillis = sharedPreferences.getLong("lastPeriodDate", 0);

        if (lastPeriodMillis == 0) {
            tvCurrentDietPhase.setText("General Diet Recommendations");
            tvDietDescription.setText("Please set your last period date to get personalized diet recommendations.");
            return;
        }

        Calendar lastPeriod = Calendar.getInstance();
        lastPeriod.setTimeInMillis(lastPeriodMillis);
        Calendar today = Calendar.getInstance();

        long diff = today.getTimeInMillis() - lastPeriodMillis;
        int daysSince = (int) (diff / (1000 * 60 * 60 * 24));
        int cycleDay = (daysSince % 28) + 1;

        String phase;
        String dietTips;

        if (cycleDay >= 1 && cycleDay <= 5) {
            phase = "Menstrual Phase Diet";
            dietTips = "Focus on iron-rich foods, stay hydrated, and include warming foods.";
        } else if (cycleDay >= 6 && cycleDay <= 13) {
            phase = "Follicular Phase Diet";
            dietTips = "Include fresh vegetables, lean proteins, and foods that support estrogen.";
        } else if (cycleDay >= 14 && cycleDay <= 16) {
            phase = "Ovulation Phase Diet";
            dietTips = "Focus on foods that support energy and hormone balance during ovulation.";
        } else {
            phase = "Luteal Phase Diet";
            dietTips = "Include magnesium-rich foods, complex carbs, and foods that reduce PMS symptoms.";
        }

        tvCurrentDietPhase.setText(phase);
        tvDietDescription.setText(dietTips);
    }
}