package com.keerthana.learningassistant.ui.history;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.database.AppDatabase;
import com.keerthana.learningassistant.model.QuizResult;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout historyContainer;
    private LinearLayout layoutEmpty;
    private TextView btnBack;
    private AppDatabase db;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        historyContainer = findViewById(R.id.historyContainer);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });

        loadHistory();
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        executor.execute(() -> {
            List<QuizResult> results = db.quizResultDao().getResultsForUser(userId);

            runOnUiThread(() -> {
                if (results == null || results.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    findViewById(R.id.scrollHistory).setVisibility(View.GONE);
                    return;
                }

                LayoutInflater inflater = LayoutInflater.from(this);

                for (QuizResult result : results) {
                    View itemView = inflater.inflate(R.layout.item_history,
                            historyContainer, false);

                    TextView tvTopic = itemView.findViewById(R.id.tvTopic);
                    TextView tvDate = itemView.findViewById(R.id.tvDate);
                    TextView tvScore = itemView.findViewById(R.id.tvScore);
                    TextView tvCorrect = itemView.findViewById(R.id.tvCorrect);
                    TextView tvIncorrect = itemView.findViewById(R.id.tvIncorrect);
                    TextView tvPercentage = itemView.findViewById(R.id.tvPercentage);
                    TextView tvExpand = itemView.findViewById(R.id.tvExpand);
                    LinearLayout layoutHeader = itemView.findViewById(R.id.layoutHeader);
                    LinearLayout layoutDetail = itemView.findViewById(R.id.layoutDetail);

                    // Set data
                    tvTopic.setText(result.topic + " Quiz");
                    tvScore.setText(result.score + "/" + result.totalQuestions);

                    // Format date
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                    tvDate.setText(sdf.format(new Date(result.dateTaken)));

                    // Set stats
                    int incorrect = result.totalQuestions - result.score;
                    int percentage = result.totalQuestions > 0
                            ? (result.score * 100) / result.totalQuestions : 0;

                    tvCorrect.setText(String.valueOf(result.score));
                    tvIncorrect.setText(String.valueOf(incorrect));
                    tvPercentage.setText(percentage + "%");

                    // Color score badge based on performance
                    if (percentage >= 80) {
                        tvScore.setBackgroundResource(R.drawable.badge_green);
                    } else if (percentage >= 60) {
                        tvScore.setBackgroundResource(R.drawable.badge_blue);
                    } else {
                        tvScore.setBackgroundResource(R.drawable.badge_red);
                    }

                    // Expand/collapse on tap
                    layoutHeader.setOnClickListener(v -> {
                        if (layoutDetail.getVisibility() == View.GONE) {
                            layoutDetail.setVisibility(View.VISIBLE);
                            tvExpand.setText("▲");
                        } else {
                            layoutDetail.setVisibility(View.GONE);
                            tvExpand.setText("▼");
                        }
                    });

                    historyContainer.addView(itemView);
                }
            });
        });
    }
}