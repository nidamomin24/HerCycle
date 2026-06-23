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
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PeriodTrackerActivity extends AppCompatActivity {

    private EditText etPeriodDate;
    private TextView tvNextPeriod, tvCycleDay;
    private Button btnSave, btnBack;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_period_tracker);

        // Initialize views
        etPeriodDate = findViewById(R.id.etPeriodDate);
        tvNextPeriod = findViewById(R.id.tvNextPeriod);
        tvCycleDay = findViewById(R.id.tvCycleDay);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Set current date as default
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        etPeriodDate.setText(sdf.format(Calendar.getInstance().getTime()));

        // Load saved period date
        long lastPeriodMillis = sharedPreferences.getLong("lastPeriodDate", 0);
        if (lastPeriodMillis > 0) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(lastPeriodMillis);
            etPeriodDate.setText(sdf.format(cal.getTime()));
            calculateNextPeriod(lastPeriodMillis);
        }

        // Save button
        btnSave.setOnClickListener(v -> {
            try {
                String dateStr = etPeriodDate.getText().toString();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Calendar cal = Calendar.getInstance();
                cal.setTime(dateFormat.parse(dateStr));

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putLong("lastPeriodDate", cal.getTimeInMillis());
                editor.apply();

                calculateNextPeriod(cal.getTimeInMillis());
                Toast.makeText(this, "Period date saved!", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button
        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });
    }

    private void calculateNextPeriod(long lastPeriodMillis) {
        Calendar lastPeriod = Calendar.getInstance();
        lastPeriod.setTimeInMillis(lastPeriodMillis);

        // Add 28 days for next period
        lastPeriod.add(Calendar.DAY_OF_YEAR, 28);

        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        tvNextPeriod.setText("Next period: " + sdf.format(lastPeriod.getTime()));

        // Calculate current cycle day
        Calendar today = Calendar.getInstance();
        long diff = today.getTimeInMillis() - lastPeriodMillis;
        int daysSince = (int) (diff / (1000 * 60 * 60 * 24));
        int cycleDay = (daysSince % 28) + 1;

        tvCycleDay.setText("Day " + cycleDay + " of cycle");
    }
}