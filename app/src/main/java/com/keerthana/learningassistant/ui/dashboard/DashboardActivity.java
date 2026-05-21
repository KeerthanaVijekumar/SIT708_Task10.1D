package com.keerthana.learningassistant.ui.dashboard;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import de.hdodenhof.circleimageview.CircleImageView;
import com.keerthana.learningassistant.LoginActivity;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.ui.flashcards.FlashcardsActivity;
import com.keerthana.learningassistant.ui.quiz.QuizActivity;
import com.keerthana.learningassistant.ui.profile.ProfileActivity;
import com.keerthana.learningassistant.ui.history.HistoryActivity;
import com.keerthana.learningassistant.ui.upgrade.UpgradeActivity;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvUsername;
    private Button btnStartMaths, btnStartReasoning, btnFlashcards;
    private TextView navHome, navHistory, navFlashcards,
            navProfile, navUpgrade, navLogout;
    private CircleImageView ivProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
        String username = prefs.getString("username", "Student");

        tvUsername = findViewById(R.id.tvUsername);
        btnStartMaths = findViewById(R.id.btnStartMaths);
        btnStartReasoning = findViewById(R.id.btnStartReasoning);
        btnFlashcards = findViewById(R.id.btnFlashcards);
        navHome = findViewById(R.id.navHome);
        navHistory = findViewById(R.id.navHistory);
        navFlashcards = findViewById(R.id.navFlashcards);
        navProfile = findViewById(R.id.navProfile);
        navUpgrade = findViewById(R.id.navUpgrade);
        navLogout = findViewById(R.id.navLogout);
        ivProfile = findViewById(R.id.ivProfile);

        tvUsername.setText(username);

        // Animate cards fading in
        findViewById(R.id.cardTask1).startAnimation(
                AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
        findViewById(R.id.cardTask2).startAnimation(
                AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
        findViewById(R.id.cardTask3).startAnimation(
                AnimationUtils.loadAnimation(this, android.R.anim.fade_in));

        // Profile picture tap
        ivProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        // Start Maths quiz
        btnStartMaths.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("quizTopic", "Mathematics");
            startActivity(intent);
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        // Start Reasoning quiz
        btnStartReasoning.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("quizTopic", "Reasoning");
            startActivity(intent);
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        // Flashcards
        btnFlashcards.setOnClickListener(v -> {
            startActivity(new Intent(this, FlashcardsActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        // Bottom nav
        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        navHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        navFlashcards.setOnClickListener(v -> {
            startActivity(new Intent(this, FlashcardsActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        navUpgrade.setOnClickListener(v -> {
            startActivity(new Intent(this, UpgradeActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        // Logout
        navLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in,
                    android.R.anim.fade_out);
        });
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }
}