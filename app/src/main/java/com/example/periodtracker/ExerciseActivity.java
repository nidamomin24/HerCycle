package com.example.periodtracker;

import static androidx.core.content.ContextCompat.startActivity;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ExerciseActivity extends AppCompatActivity {

    private ImageView ivAvatar;
    private TextView tvExerciseTitle, tvExerciseDescription;
    private Button btnStartExercise, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise);

        // Initialize views
        ivAvatar = findViewById(R.id.ivAvatar);
        tvExerciseTitle = findViewById(R.id.tvExerciseTitle);
        tvExerciseDescription = findViewById(R.id.tvExerciseDescription);
        btnStartExercise = findViewById(R.id.btnStartExercise);
        btnBack = findViewById(R.id.btnBack);

        // Set exercise info
        tvExerciseTitle.setText("🔥 Recommended Exercises");
        tvExerciseDescription.setText("• Gentle yoga (20 mins)\n• Walking (30 mins)\n• Stretching\n• Light pilates\n\nFocus on gentle movements and relaxation.");

        // ========== SIMPLE ANIMATIONS ==========

        // 1. Load animation from XML (Create anim folder if not exists)
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        tvExerciseTitle.startAnimation(fadeIn);

        // 2. Button pulse animation
        ScaleAnimation pulse = new ScaleAnimation(
                1.0f, 1.05f, 1.0f, 1.05f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        pulse.setDuration(800);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        btnStartExercise.startAnimation(pulse);

        // 3. Avatar rotation
        ObjectAnimator rotate = ObjectAnimator.ofFloat(ivAvatar, "rotation", 0f, 360f);
        rotate.setDuration(3000);
        rotate.setRepeatCount(ValueAnimator.INFINITE);
        rotate.start();

        // Start exercise button
        btnStartExercise.setOnClickListener(v -> {
            // Add click effect
            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100)
                    .withEndAction(() -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                        startActivity(new Intent(this, StartWorkoutActivity.class));
                    })
                    .start();
        });

        // Back button
        btnBack.setOnClickListener(v -> onBackPressed());
    }
}