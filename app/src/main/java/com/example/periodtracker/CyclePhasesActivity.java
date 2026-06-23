package com.example.periodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class CyclePhasesActivity extends AppCompatActivity {

    private TextView tvCurrentPhase, tvPhaseDescription;
    private Button btnBack;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cycle_phases);

        // Initialize views
        tvCurrentPhase = findViewById(R.id.tvCurrentPhase);
        tvPhaseDescription = findViewById(R.id.tvPhaseDescription);
        btnBack = findViewById(R.id.btnBack);

        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Set phase information based on current cycle day
        setPhaseInformation();

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void setPhaseInformation() {
        long lastPeriodMillis = sharedPreferences.getLong("lastPeriodDate", 0);

        if (lastPeriodMillis == 0) {
            tvCurrentPhase.setText("Please Set Period Date");
            tvPhaseDescription.setText("Set your last period date in the Period Tracker to see your current phase.");
            return;
        }

        Calendar lastPeriod = Calendar.getInstance();
        lastPeriod.setTimeInMillis(lastPeriodMillis);
        Calendar today = Calendar.getInstance();

        long diff = today.getTimeInMillis() - lastPeriodMillis;
        int daysSince = (int) (diff / (1000 * 60 * 60 * 24));
        int cycleDay = (daysSince % 28) + 1;

        String phase;
        String description;

        if (cycleDay >= 1 && cycleDay <= 5) {
            phase = "Menstrual Phase";
            description = "Days 1-5: Period occurs as the uterus lining sheds. Hormone levels are low.";
        } else if (cycleDay >= 6 && cycleDay <= 13) {
            phase = "Follicular Phase";
            description = "Days 1-13: Follicles in ovaries mature preparing for ovulation. Estrogen rises.";
        } else if (cycleDay >= 14 && cycleDay <= 16) {
            phase = "Ovulation Phase";
            description = "Days 12-16: Egg is released from ovary. Highest chance of pregnancy.";
        } else {
            phase = "Luteal Phase";
            description = "Days 15-28: Uterus lining thickens. PMS symptoms may occur if no pregnancy.";
        }

        tvCurrentPhase.setText(phase);
        tvPhaseDescription.setText("Day " + cycleDay + " of cycle: " + description);
    }
}