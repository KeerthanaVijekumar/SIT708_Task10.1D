package com.keerthana.learningassistant.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.database.AppDatabase;
import com.keerthana.learningassistant.model.User;
import com.keerthana.learningassistant.ui.dashboard.DashboardActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InterestsActivity extends AppCompatActivity {

    private ChipGroup chipGroup;
    private Button btnNext;
    private AppDatabase db;
    private ExecutorService executor;
    private String username;

    // SEAL exam topics
    private final String[] topics = {
            "Mathematics", "Reasoning", "English",
            "Reading Comprehension", "Writing Skills",
            "Number Patterns", "Word Problems",
            "Vocabulary", "Grammar", "Logic Puzzles"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interests);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();
        username = getIntent().getStringExtra("username");

        chipGroup = findViewById(R.id.chipGroup);
        btnNext = findViewById(R.id.btnNext);

        // Dynamically create chips for each topic
        for (String topic : topics) {
            Chip chip = new Chip(this);
            chip.setText(topic);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_background);
            chip.setTextColor(getResources().getColorStateList(R.color.chip_text, null));
            chipGroup.addView(chip);
        }

        btnNext.setOnClickListener(v -> saveInterests());
    }

    private void saveInterests() {
        List<String> selected = new ArrayList<>();

        for (int i = 0; i < chipGroup.getChildCount(); i++) {
            Chip chip = (Chip) chipGroup.getChildAt(i);
            if (chip.isChecked()) {
                selected.add(chip.getText().toString());
            }
        }

        if (selected.isEmpty()) {
            Toast.makeText(this, "Please select at least one topic", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selected.size() > 10) {
            Toast.makeText(this, "You can select up to 10 topics only", Toast.LENGTH_SHORT).show();
            return;
        }

        String interests = String.join(",", selected);

        executor.execute(() -> {
            User user = db.userDao().getUserByUsername(username);
            if (user != null) {
                db.userDao().updateInterests(user.id, interests);

                // Save to SharedPreferences
                SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
                prefs.edit()
                        .putInt("userId", user.id)
                        .putString("username", user.username)
                        .apply();

                runOnUiThread(() -> {
                    Toast.makeText(this, "Interests saved!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                });
            }
        });
    }
}