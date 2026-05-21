package com.keerthana.learningassistant.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.api.LLMHelper;
import com.keerthana.learningassistant.database.AppDatabase;
import com.keerthana.learningassistant.model.QuizResult;
import com.keerthana.learningassistant.model.User;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail, tvTotalQuestions,
            tvCorrectAnswers, tvIncorrectAnswers;
    private TextView tvSummaryPrompt, tvSummaryResponse, btnBack;
    private Button btnGetSummary, btnShare;
    private ProgressBar progressSummary;
    private CardView cardSummary;
    private AppDatabase db;
    private ExecutorService executor;
    private int userId;
    private int totalQuestions = 0, correctAnswers = 0, incorrectAnswers = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
        userId = prefs.getInt("userId", -1);

        // Bind views
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvTotalQuestions = findViewById(R.id.tvTotalQuestions);
        tvCorrectAnswers = findViewById(R.id.tvCorrectAnswers);
        tvIncorrectAnswers = findViewById(R.id.tvIncorrectAnswers);
        tvSummaryPrompt = findViewById(R.id.tvSummaryPrompt);
        tvSummaryResponse = findViewById(R.id.tvSummaryResponse);
        btnBack = findViewById(R.id.btnBack);
        btnGetSummary = findViewById(R.id.btnGetSummary);
        btnShare = findViewById(R.id.btnShare);
        progressSummary = findViewById(R.id.progressSummary);
        cardSummary = findViewById(R.id.cardSummary);

        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        btnGetSummary.setOnClickListener(v -> getAISummary());
        btnShare.setOnClickListener(v -> shareProfile());

        // Load user data and stats
        loadProfileData();
    }

    private void loadProfileData() {
        executor.execute(() -> {
            User user = db.userDao().getUserById(userId);
            List<QuizResult> results = db.quizResultDao().getResultsForUser(userId);

            // Calculate stats
            int total = 0, correct = 0;
            for (QuizResult r : results) {
                total += r.totalQuestions;
                correct += r.score;
            }

            totalQuestions = total;
            correctAnswers = correct;
            incorrectAnswers = total - correct;

            runOnUiThread(() -> {
                if (user != null) {
                    tvUsername.setText(user.username);
                    tvEmail.setText(user.email);
                }
                tvTotalQuestions.setText(String.valueOf(totalQuestions));
                tvCorrectAnswers.setText(String.valueOf(correctAnswers));
                tvIncorrectAnswers.setText(String.valueOf(incorrectAnswers));
            });
        });
    }

    private void getAISummary() {
        if (totalQuestions == 0) {
            Toast.makeText(this, "Complete some quizzes first!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        cardSummary.setVisibility(View.VISIBLE);
        progressSummary.setVisibility(View.VISIBLE);
        tvSummaryResponse.setText("");
        btnGetSummary.setEnabled(false);

        String prompt = "You are a tutor for Australian SEAL exam preparation. "
                + "A student has completed " + totalQuestions + " questions in total. "
                + "They answered " + correctAnswers + " correctly and "
                + incorrectAnswers + " incorrectly. "
                + "Give a short personalised learning summary (3-4 sentences) "
                + "suggesting what areas they should focus on to improve. "
                + "Be encouraging and specific for a Year 6 student.";

        tvSummaryPrompt.setText("Prompt: " + prompt);

        LLMHelper.ask(this, prompt, new LLMHelper.LLMCallback() {
            @Override
            public void onSuccess(String promptUsed, String response) {
                progressSummary.setVisibility(View.GONE);
                tvSummaryResponse.setText(response);
                btnGetSummary.setEnabled(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                progressSummary.setVisibility(View.GONE);
                tvSummaryResponse.setText("⚠️ Could not load summary: " + errorMessage);
                btnGetSummary.setEnabled(true);
            }
        });
    }

    private void shareProfile() {
        String shareText = "🎓 My SEAL Exam Prep Stats\n\n"
                + "👤 " + tvUsername.getText() + "\n"
                + "📊 Total Questions Attempted: " + totalQuestions + "\n"
                + "✅ Correctly Answered: " + correctAnswers + "\n"
                + "❌ Incorrect Answers: " + incorrectAnswers + "\n\n"
                + "Powered by LearningAssistant — SEAL Exam Prep App";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share your stats via"));
    }
}