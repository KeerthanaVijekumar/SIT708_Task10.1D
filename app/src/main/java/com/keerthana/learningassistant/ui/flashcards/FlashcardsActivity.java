package com.keerthana.learningassistant.ui.flashcards;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.api.LLMHelper;

public class FlashcardsActivity extends AppCompatActivity {

    private Spinner spinnerTopic;
    private Button btnGenerate;
    private TextView btnBack, tvPrompt;
    private LinearLayout flashcardsContainer, layoutLoading;
    private CardView cardPrompt;

    private final String[] topics = {
            "Number Patterns", "Word Problems", "Fractions",
            "Multiplication", "Logical Reasoning", "Sequences",
            "Vocabulary", "Reading Comprehension", "Grammar", "Geometry"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcards);

        spinnerTopic = findViewById(R.id.spinnerTopic);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnBack = findViewById(R.id.btnBack);
        tvPrompt = findViewById(R.id.tvPrompt);
        flashcardsContainer = findViewById(R.id.flashcardsContainer);
        layoutLoading = findViewById(R.id.layoutLoading);
        cardPrompt = findViewById(R.id.cardPrompt);

        // Set up topic spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, topics);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTopic.setAdapter(adapter);

        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        btnGenerate.setOnClickListener(v -> generateFlashcards());
    }

    private void generateFlashcards() {
        String selectedTopic = spinnerTopic.getSelectedItem().toString();

        layoutLoading.setVisibility(View.VISIBLE);
        flashcardsContainer.removeAllViews();
        btnGenerate.setEnabled(false);
        btnGenerate.setText("Generating...");

        String prompt = "You are a tutor for Australian SEAL exam preparation. "
                + "Create exactly 3 flashcards for the topic: \"" + selectedTopic + "\". "
                + "Format your response exactly like this:\n"
                + "CARD 1\nQ: [question]\nA: [answer]\n\n"
                + "CARD 2\nQ: [question]\nA: [answer]\n\n"
                + "CARD 3\nQ: [question]\nA: [answer]";

        cardPrompt.setVisibility(View.VISIBLE);
        tvPrompt.setText(prompt);

        LLMHelper.generateFlashcards(this, selectedTopic,
                new LLMHelper.LLMCallback() {
                    @Override
                    public void onSuccess(String promptUsed, String response) {
                        layoutLoading.setVisibility(View.GONE);
                        btnGenerate.setEnabled(true);
                        btnGenerate.setText("⚡ Generate Flashcards");
                        parseAndDisplayFlashcards(response);
                    }

                    @Override
                    public void onFailure(String errorMessage) {
                        layoutLoading.setVisibility(View.GONE);
                        btnGenerate.setEnabled(true);
                        btnGenerate.setText("⚡ Generate Flashcards");
                        Toast.makeText(FlashcardsActivity.this,
                                "⚠️ Failed: " + errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void parseAndDisplayFlashcards(String response) {
        // Split response by CARD keyword
        String[] cards = response.split("CARD \\d+");
        LayoutInflater inflater = LayoutInflater.from(this);

        int cardNumber = 1;
        for (String card : cards) {
            card = card.trim();
            if (card.isEmpty()) continue;

            // Extract Q and A
            String question = "";
            String answer = "";

            String[] lines = card.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("Q:")) {
                    question = line.substring(2).trim();
                } else if (line.startsWith("A:")) {
                    answer = line.substring(2).trim();
                }
            }

            if (question.isEmpty() && answer.isEmpty()) continue;

            // Inflate flashcard item
            View itemView = inflater.inflate(R.layout.item_flashcard,
                    flashcardsContainer, false);

            TextView tvCardNumber = itemView.findViewById(R.id.tvCardNumber);
            TextView tvQuestion = itemView.findViewById(R.id.tvQuestion);
            TextView tvAnswer = itemView.findViewById(R.id.tvAnswer);

            tvCardNumber.setText("CARD " + cardNumber);
            tvQuestion.setText(question.isEmpty() ? "See card content" : question);
            tvAnswer.setText(answer.isEmpty() ? card : answer);

            flashcardsContainer.addView(itemView);
            cardNumber++;
        }

        // Fallback if parsing fails
        if (flashcardsContainer.getChildCount() == 0) {
            View itemView = inflater.inflate(R.layout.item_flashcard,
                    flashcardsContainer, false);
            TextView tvCardNumber = itemView.findViewById(R.id.tvCardNumber);
            TextView tvQuestion = itemView.findViewById(R.id.tvQuestion);
            TextView tvAnswer = itemView.findViewById(R.id.tvAnswer);
            tvCardNumber.setText("CARD 1");
            tvQuestion.setText("AI Response");
            tvAnswer.setText(response);
            flashcardsContainer.addView(itemView);
        }
    }
}