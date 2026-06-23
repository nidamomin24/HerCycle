package com.example.periodtracker;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StartWorkoutActivity extends AppCompatActivity {

    private TextView tvExerciseName, tvTimer, tvCount;
    private ImageView ivAnimation;
    private ProgressBar progressBar;
    private Button btnStartPause, btnNext, btnFinish;

    private CountDownTimer timer;
    private boolean isRunning = false;
    private long timeLeft = 30000; // 30 seconds
    private int currentExercise = 1;
    private final String[] exercises = {"Jumping Jacks", "Squats", "Push-ups", "Lunges", "Plank"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_workout);

        // Initialize views
        tvExerciseName = findViewById(R.id.tvExerciseName);
        tvTimer = findViewById(R.id.tvTimer);
        tvCount = findViewById(R.id.tvCount);
        ivAnimation = findViewById(R.id.ivAnimation);
        progressBar = findViewById(R.id.progressBar);
        btnStartPause = findViewById(R.id.btnStartPause);
        btnNext = findViewById(R.id.btnNext);
        btnFinish = findViewById(R.id.btnFinish);
        Button btnBack = findViewById(R.id.btnBack);

        // Back button
        btnBack.setOnClickListener(v -> onBackPressed());

        // Update exercise info
        updateExercise();

        // Start/Pause button
        btnStartPause.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        // Next button
        btnNext.setOnClickListener(v -> {
            if (currentExercise < exercises.length) {
                currentExercise++;
                resetTimer();
                updateExercise();
                startAnimation();
            }
        });

        // Finish button
        btnFinish.setOnClickListener(v -> {
            if (timer != null) timer.cancel();
            finish();
        });

        // Start animation
        startAnimation();
    }

    private void startTimer() {
        timer = new CountDownTimer(timeLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft = millisUntilFinished;
                updateTimer();
            }

            @Override
            public void onFinish() {
                isRunning = false;
                btnStartPause.setText("Start");
                // Auto next if available
                if (currentExercise < exercises.length) {
                    currentExercise++;
                    resetTimer();
                    updateExercise();
                    startAnimation();
                }
            }
        }.start();

        isRunning = true;
        btnStartPause.setText("Pause");
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        isRunning = false;
        btnStartPause.setText("Start");
    }

    private void resetTimer() {
        timeLeft = 30000;
        updateTimer();
        if (timer != null) timer.cancel();
        isRunning = false;
        btnStartPause.setText("Start");
    }

    private void updateTimer() {
        int seconds = (int) (timeLeft / 1000);
        tvTimer.setText(String.format("%02d", seconds));
        int progress = (int) ((30000 - timeLeft) / 300);
        progressBar.setProgress(progress);
    }

    private void updateExercise() {
        tvExerciseName.setText(exercises[currentExercise - 1]);
        tvCount.setText("Exercise " + currentExercise + "/" + exercises.length);
        btnNext.setEnabled(currentExercise < exercises.length);
    }

    private void startAnimation() {
        ivAnimation.clearAnimation();

        switch (currentExercise) {
            case 1: // Jumping Jacks
                ObjectAnimator jump = ObjectAnimator.ofFloat(ivAnimation, "translationY", 0f, -50f, 0f);
                jump.setDuration(500);
                jump.setRepeatCount(ObjectAnimator.INFINITE);
                jump.start();
                break;
            case 2: // Squats
                ObjectAnimator squat = ObjectAnimator.ofFloat(ivAnimation, "rotationX", 0f, 30f, 0f);
                squat.setDuration(1000);
                squat.setRepeatCount(ObjectAnimator.INFINITE);
                squat.start();
                break;
            case 3: // Push-ups
                ObjectAnimator push = ObjectAnimator.ofFloat(ivAnimation, "translationY", 0f, 20f, 0f);
                push.setDuration(800);
                push.setRepeatCount(ObjectAnimator.INFINITE);
                push.start();
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}