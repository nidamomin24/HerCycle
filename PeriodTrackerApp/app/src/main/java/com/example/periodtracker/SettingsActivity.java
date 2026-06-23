package com.example.periodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private EditText etCycleLength, etPeriodLength, etName, etAge;
    private Switch switchReminders;
    private Button btnSave, btnBack, btnReset;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize views
        etCycleLength = findViewById(R.id.etCycleLength);
        etPeriodLength = findViewById(R.id.etPeriodLength);
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        switchReminders = findViewById(R.id.switchReminders);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        btnReset = findViewById(R.id.btnReset);

        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Load settings
        loadSettings();

        // Save button
        btnSave.setOnClickListener(v -> saveSettings());

        // Back button
        btnBack.setOnClickListener(v -> onBackPressed());

        // Reset button
        btnReset.setOnClickListener(v -> resetData());
    }

    private void loadSettings() {
        etCycleLength.setText(String.valueOf(sharedPreferences.getInt("cycleLength", 28)));
        etPeriodLength.setText(String.valueOf(sharedPreferences.getInt("periodLength", 5)));
        etName.setText(sharedPreferences.getString("userName", ""));
        etAge.setText(String.valueOf(sharedPreferences.getInt("userAge", 0)));
        switchReminders.setChecked(sharedPreferences.getBoolean("reminders", true));
    }

    private void saveSettings() {
        try {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("cycleLength", Integer.parseInt(etCycleLength.getText().toString()));
            editor.putInt("periodLength", Integer.parseInt(etPeriodLength.getText().toString()));
            editor.putString("userName", etName.getText().toString());
            editor.putInt("userAge", Integer.parseInt(etAge.getText().toString()));
            editor.putBoolean("reminders", switchReminders.isChecked());
            editor.apply();

            Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Please enter valid values", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("lastPeriodDate");
        editor.putInt("cycleLength", 28);
        editor.putInt("periodLength", 5);
        editor.putBoolean("reminders", true);
        editor.apply();

        loadSettings();
        Toast.makeText(this, "Data reset to defaults", Toast.LENGTH_SHORT).show();
    }
}