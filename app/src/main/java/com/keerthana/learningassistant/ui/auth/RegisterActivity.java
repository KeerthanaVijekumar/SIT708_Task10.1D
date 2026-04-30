package com.keerthana.learningassistant.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.keerthana.learningassistant.R;
import com.keerthana.learningassistant.database.AppDatabase;
import com.keerthana.learningassistant.model.User;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etEmail, etConfirmEmail,
            etPassword, etConfirmPassword, etPhone;
    private Button btnRegister;
    private TextView tvLogin;
    private AppDatabase db;
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etConfirmEmail = findViewById(R.id.etConfirmEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etPhone = findViewById(R.id.etPhone);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> attemptRegister());

        tvLogin.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.slide_in_left,
                    android.R.anim.slide_out_right);
        });
    }

    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String confirmEmail = etConfirmEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!email.equals(confirmEmail)) {
            Toast.makeText(this, "Emails do not match", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Creating account...");

        executor.execute(() -> {
            // Check if username already exists
            User existing = db.userDao().getUserByUsername(username);
            runOnUiThread(() -> {
                if (existing != null) {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("Create new Account");
                    Toast.makeText(this, "Username already taken",
                            Toast.LENGTH_SHORT).show();
                } else {
                    // Create new user with empty interests for now
                    User newUser = new User(username, email, password, phone, "");
                    executor.execute(() -> {
                        db.userDao().insertUser(newUser);
                        runOnUiThread(() -> {
                            Toast.makeText(this,
                                    "Account created! Please login.",
                                    Toast.LENGTH_SHORT).show();
                            // Go to interests screen
                            Intent intent = new Intent(this, InterestsActivity.class);
                            intent.putExtra("username", username);
                            startActivity(intent);
                            overridePendingTransition(android.R.anim.slide_in_left,
                                    android.R.anim.slide_out_right);
                        });
                    });
                }
            });
        });
    }
}