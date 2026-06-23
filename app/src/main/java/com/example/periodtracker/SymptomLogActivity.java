package com.example.periodtracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class SymptomLogActivity extends AppCompatActivity {

    private CheckBox cbMoodSwings, cbCramps, cbFatigue, cbHeadache, cbBloating, cbAcne;
    private EditText etOtherSymptoms;
    private Button btnSaveSymptoms, btnViewHistory, btnBack;
    private TextView tvDate;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptom_log);

        // Initialize views
        cbMoodSwings = findViewById(R.id.cbMoodSwings);
        cbCramps = findViewById(R.id.cbCramps);
        cbFatigue = findViewById(R.id.cbFatigue);
        cbHeadache = findViewById(R.id.cbHeadache);
        cbBloating = findViewById(R.id.cbBloating);
        cbAcne = findViewById(R.id.cbAcne);
        etOtherSymptoms = findViewById(R.id.etOtherSymptoms);
        btnSaveSymptoms = findViewById(R.id.btnSaveSymptoms);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnBack = findViewById(R.id.btnBack);
        tvDate = findViewById(R.id.tvDate);

        sharedPreferences = getSharedPreferences("PeriodTrackerPrefs", MODE_PRIVATE);

        // Set current date
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText("Today: " + sdf.format(new Date()));

        // Load today's symptoms if saved
        loadTodaySymptoms();

        // Save symptoms button
        btnSaveSymptoms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSymptoms();
            }
        });

        // View history button
        btnViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewSymptomHistory();
            }
        });

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void loadTodaySymptoms() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String symptomsJson = sharedPreferences.getString("symptoms_" + today, "");

        if (!symptomsJson.isEmpty()) {
            try {
                JSONObject json = new JSONObject(symptomsJson);
                cbMoodSwings.setChecked(json.getBoolean("moodSwings"));
                cbCramps.setChecked(json.getBoolean("cramps"));
                cbFatigue.setChecked(json.getBoolean("fatigue"));
                cbHeadache.setChecked(json.getBoolean("headache"));
                cbBloating.setChecked(json.getBoolean("bloating"));
                cbAcne.setChecked(json.getBoolean("acne"));
                etOtherSymptoms.setText(json.getString("other"));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveSymptoms() {
        try {
            JSONObject symptoms = new JSONObject();
            symptoms.put("moodSwings", cbMoodSwings.isChecked());
            symptoms.put("cramps", cbCramps.isChecked());
            symptoms.put("fatigue", cbFatigue.isChecked());
            symptoms.put("headache", cbHeadache.isChecked());
            symptoms.put("bloating", cbBloating.isChecked());
            symptoms.put("acne", cbAcne.isChecked());
            symptoms.put("other", etOtherSymptoms.getText().toString());

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("symptoms_" + today, symptoms.toString());

            // Also add to history array
            String historyJson = sharedPreferences.getString("symptom_history", "[]");
            JSONArray historyArray = new JSONArray(historyJson);

            JSONObject entry = new JSONObject();
            entry.put("date", today);
            entry.put("symptoms", symptoms);
            historyArray.put(entry);

            // Keep only last 30 entries
            if (historyArray.length() > 30) {
                JSONArray newArray = new JSONArray();
                for (int i = historyArray.length() - 30; i < historyArray.length(); i++) {
                    newArray.put(historyArray.get(i));
                }
                editor.putString("symptom_history", newArray.toString());
            } else {
                editor.putString("symptom_history", historyArray.toString());
            }

            editor.apply();

            Toast.makeText(this, "Symptoms saved successfully!", Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            Toast.makeText(this, "Error saving symptoms", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void viewSymptomHistory() {
        String historyJson = sharedPreferences.getString("symptom_history", "[]");

        try {
            JSONArray historyArray = new JSONArray(historyJson);

            if (historyArray.length() == 0) {
                Toast.makeText(this, "No symptom history found", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder history = new StringBuilder("Symptom History:\n\n");

            for (int i = 0; i < historyArray.length(); i++) {
                JSONObject entry = historyArray.getJSONObject(i);
                String date = entry.getString("date");
                JSONObject symptoms = entry.getJSONObject("symptoms");

                history.append("Date: ").append(date).append("\n");
                history.append("Symptoms: ");

                if (symptoms.getBoolean("moodSwings")) history.append("Mood Swings, ");
                if (symptoms.getBoolean("cramps")) history.append("Cramps, ");
                if (symptoms.getBoolean("fatigue")) history.append("Fatigue, ");
                if (symptoms.getBoolean("headache")) history.append("Headache, ");
                if (symptoms.getBoolean("bloating")) history.append("Bloating, ");
                if (symptoms.getBoolean("acne")) history.append("Acne, ");

                String other = symptoms.getString("other");
                if (!other.isEmpty()) history.append(other);

                history.append("\n\n");
            }

            // Show history in a dialog or new activity
            Toast.makeText(this, history.toString(), Toast.LENGTH_LONG).show();

        } catch (JSONException e) {
            Toast.makeText(this, "Error loading history", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}