package com.keerthana.learningassistant.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.api.LLMHelper;
import com.keerthana.learningassistant.model.Question;
import com.keerthana.learningassistant.utils.QuizData;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvQuizTitle, tvQuestion, tvQuestionCount;
    private TextView tvHintPrompt, tvHintResponse, btnBack;
    private RadioGroup radioGroup;
    private RadioButton rbOption1, rbOption2, rbOption3, rbOption4;
    private Button btnHint, btnNext;
    private ProgressBar progressBar, progressHint;
    private CardView cardHint;

    private List<Question> questions;
    private int currentIndex = 0;
    private String quizTopic;

    // Stores student's answers
    private int[] studentAnswers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        quizTopic = getIntent().getStringExtra("quizTopic");
        if (quizTopic == null) quizTopic = "Mathematics";

        // Load questions based on topic
        if (quizTopic.equals("Mathematics")) {
            questions = QuizData.getMathsQuestions();
        } else {
            questions = QuizData.getReasoningQuestions();
        }

        studentAnswers = new int[questions.size()];
        for (int i = 0; i < studentAnswers.length; i++) studentAnswers[i] = -1;

        // Bind views
        tvQuizTitle = findViewById(R.id.tvQuizTitle);
        tvQuestion = findViewById(R.id.tvQuestion);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvHintPrompt = findViewById(R.id.tvHintPrompt);
        tvHintResponse = findViewById(R.id.tvHintResponse);
        btnBack = findViewById(R.id.btnBack);
        radioGroup = findViewById(R.id.radioGroup);
        rbOption1 = findViewById(R.id.rbOption1);
        rbOption2 = findViewById(R.id.rbOption2);
        rbOption3 = findViewById(R.id.rbOption3);
        rbOption4 = findViewById(R.id.rbOption4);
        btnHint = findViewById(R.id.btnHint);
        btnNext = findViewById(R.id.btnNext);
        progressBar = findViewById(R.id.progressBar);
        progressHint = findViewById(R.id.progressHint);
        cardHint = findViewById(R.id.cardHint);

        tvQuizTitle.setText(quizTopic + " Quiz");

        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        btnHint.setOnClickListener(v -> getAIHint());
        btnNext.setOnClickListener(v -> handleNext());

        loadQuestion(currentIndex);
    }

    private void loadQuestion(int index) {
        Question q = questions.get(index);

        // Update progress
        int progress = (int) (((index + 1) / (float) questions.size()) * 100);
        progressBar.setProgress(progress);
        tvQuestionCount.setText((index + 1) + "/" + questions.size());

        tvQuestion.setText(q.getQuestionText());
        rbOption1.setText(q.getOptions()[0]);
        rbOption2.setText(q.getOptions()[1]);
        rbOption3.setText(q.getOptions()[2]);
        rbOption4.setText(q.getOptions()[3]);

        // Clear previous selection
        radioGroup.clearCheck();

        // Hide hint card when moving to new question
        cardHint.setVisibility(View.GONE);
        tvHintResponse.setText("");

        // Update Next/Submit button label
        if (index == questions.size() - 1) {
            btnNext.setText("Submit");
        } else {
            btnNext.setText("Next →");
        }
    }

    private void getAIHint() {
        Question q = questions.get(currentIndex);

        cardHint.setVisibility(View.VISIBLE);
        progressHint.setVisibility(View.VISIBLE);
        tvHintResponse.setText("");
        btnHint.setEnabled(false);

        String prompt = "You are a helpful tutor for Australian SEAL exam preparation. "
                + "A student is stuck on: \"" + q.getQuestionText() + "\". "
                + "Give a short helpful hint without giving away the answer.";
        tvHintPrompt.setText("Prompt: " + prompt);

        LLMHelper.getHint(this, q.getQuestionText(), new LLMHelper.LLMCallback() {
            @Override
            public void onSuccess(String promptUsed, String response) {
                progressHint.setVisibility(View.GONE);
                tvHintResponse.setText(response);
                btnHint.setEnabled(true);
            }

            @Override
            public void onFailure(String errorMessage) {
                progressHint.setVisibility(View.GONE);
                tvHintResponse.setText("⚠️ Could not load hint: " + errorMessage);
                btnHint.setEnabled(true);
            }
        });
    }

    private void handleNext() {
        // Record selected answer
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Map radio button to index
        int selectedIndex;
        if (selectedId == R.id.rbOption1) selectedIndex = 0;
        else if (selectedId == R.id.rbOption2) selectedIndex = 1;
        else if (selectedId == R.id.rbOption3) selectedIndex = 2;
        else selectedIndex = 3;

        studentAnswers[currentIndex] = selectedIndex;

        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            loadQuestion(currentIndex);
        } else {
            // Go to results
            Intent intent = new Intent(this, ResultsActivity.class);
            intent.putExtra("quizTopic", quizTopic);
            intent.putExtra("studentAnswers", studentAnswers);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }
}