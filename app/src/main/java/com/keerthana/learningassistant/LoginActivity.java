package com.keerthana.learningassistant;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.keerthana.learningassistant.database.AppDatabase;
import com.keerthana.learningassistant.model.User;
import com.keerthana.learningassistant.ui.auth.RegisterActivity;
import com.keerthana.learningassistant.ui.dashboard.DashboardActivity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private AppDatabase db;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Animate the card sliding up on entry
        findViewById(R.id.topSection).startAnimation(
                AnimationUtils.loadAnimation(this, android.R.anim.fade_in));

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        executor.execute(() -> {
            User user = db.userDao().login(username, password);
            runOnUiThread(() -> {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                if (user != null) {
                    // Save logged in user to SharedPreferences
                    SharedPreferences prefs = getSharedPreferences("LearningApp", MODE_PRIVATE);
                    prefs.edit()
                            .putInt("userId", user.id)
                            .putString("username", user.username)
                            .apply();

                    Toast.makeText(this, "Welcome back, " + user.username + "!",
                            Toast.LENGTH_SHORT).show();

                    // Go to dashboard
                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in,
                            android.R.anim.fade_out);
                } else {
                    Toast.makeText(this, "Invalid username or password",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}