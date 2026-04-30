package com.keerthana.learningassistant.ui.quiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.api.LLMHelper;
import com.keerthana.learningassistant.database.AppDatabase;
import com.keerthana.learningassistant.model.Question;
import com.keerthana.learningassistant.model.QuizResult;
import com.keerthana.learningassistant.ui.dashboard.DashboardActivity;
import com.keerthana.learningassistant.utils.QuizData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResultsActivity extends AppCompatActivity {

    private TextView tvScore;
    private LinearLayout resultsContainer;
    private Button btnContinue;
    private List<Question> questions;
    private int[] studentAnswers;
    private String quizTopic;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        executor = Executors.newSingleThreadExecutor();

        quizTopic = getIntent().getStringExtra("quizTopic");
        studentAnswers = getIntent().getIntArrayExtra("studentAnswers");

        if (quizTopic == null) quizTopic = "Mathematics";
        if (quizTopic.equals("Mathematics")) {
            questions = QuizData.getMathsQuestions();
        } else {
            questions = QuizData.getReasoningQuestions();
        }

        tvScore = findViewById(R.id.tvScore);
        resultsContainer = findViewById(R.id.resultsContainer);
        btnContinue = findViewById(R.id.btnContinue);

        // Calculate score
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (studentAnswers[i] == questions.get(i).getCorrectAnswerIndex()) {
                score++;
            }
        }

        tvScore.setText("Score: " + score + "/" + questions.size());

        // Save result to database
        saveResult(score);

        // Build result cards dynamically
        buildResultCards(score);

        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void buildResultCards(int score) {
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int studentAnswerIndex = studentAnswers[i];
            boolean isCorrect = studentAnswerIndex == q.getCorrectAnswerIndex();

            View itemView = inflater.inflate(R.layout.item_result, resultsContainer, false);

            TextView tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            TextView tvCorrectness = itemView.findViewById(R.id.tvCorrectness);
            TextView tvQuestionText = itemView.findViewById(R.id.tvQuestionText);
            TextView tvStudentAnswer = itemView.findViewById(R.id.tvStudentAnswer);
            TextView tvCorrectAnswer = itemView.findViewById(R.id.tvCorrectAnswer);
            TextView tvExplainPrompt = itemView.findViewById(R.id.tvExplainPrompt);
            TextView tvExplainResponse = itemView.findViewById(R.id.tvExplainResponse);
            ProgressBar progressExplain = itemView.findViewById(R.id.progressExplain);

            tvQuestionNumber.setText("Question " + (i + 1));
            tvQuestionText.setText(q.getQuestionText());

            String studentAnswerText = studentAnswerIndex >= 0
                    ? q.getOptions()[studentAnswerIndex] : "Not answered";
            tvStudentAnswer.setText("Your answer: " + studentAnswerText);
            tvCorrectAnswer.setText("Correct answer: " + q.getCorrectAnswer());

            if (isCorrect) {
                tvCorrectness.setText("✓ Correct");
                tvCorrectness.setTextColor(0xFF00C853);
            } else {
                tvCorrectness.setText("✗ Incorrect");
                tvCorrectness.setTextColor(0xFFD32F2F);
            }

            String prompt = "Question: \"" + q.getQuestionText() + "\". "
                    + "Correct answer: \"" + q.getCorrectAnswer() + "\". "
                    + "Student answered: \"" + studentAnswerText + "\". "
                    + "Explain why the correct answer is right in 2-3 simple sentences.";
            tvExplainPrompt.setText("Prompt: " + prompt);

            final TextView finalTvResponse = tvExplainResponse;
            final ProgressBar finalProgress = progressExplain;
            final String finalStudentAnswerText = studentAnswerText;
            final int delayMillis = i * 1000;

            if (!isCorrect) {
                new android.os.Handler().postDelayed(() ->
                        LLMHelper.explainAnswer(
                                this,
                                q.getQuestionText(),
                                q.getCorrectAnswer(),
                                finalStudentAnswerText,
                                new LLMHelper.LLMCallback() {
                                    @Override
                                    public void onSuccess(String promptUsed, String response) {
                                        finalProgress.setVisibility(View.GONE);
                                        finalTvResponse.setText(response);
                                    }

                                    @Override
                                    public void onFailure(String errorMessage) {
                                        finalProgress.setVisibility(View.GONE);
                                        finalTvResponse.setText("⚠️ Could not load explanation: "
                                                + errorMessage);
                                    }
                                }), delayMillis);
            } else {
                finalProgress.setVisibility(View.GONE);
                finalTvResponse.setText("Great job! You got this one correct. "
                        + "The answer is " + q.getCorrectAnswer());
            }

            resultsContainer.addView(itemView);
        }
    }

    private void saveResult(int score) {
        SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);
        if (userId == -1) return;

        QuizResult result = new QuizResult(
                userId, quizTopic, score,
                questions.size(), System.currentTimeMillis()
        );

        executor.execute(() ->
                AppDatabase.getInstance(this).quizResultDao().insertResult(result));
    }

    // Prevent going back to quiz after submitting
    @Override
    public void onBackPressed() {
        btnContinue.performClick();
    }
}