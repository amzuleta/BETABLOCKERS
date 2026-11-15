package com.example.betablockers;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        ImageButton btnBack = findViewById(R.id.btn_signup_back);
        MaterialButton btnSignup = findViewById(R.id.btn_signup);
        EditText etUsername = findViewById(R.id.et_signup_username);
        EditText etEmail = findViewById(R.id.et_signup_email);
        EditText etPassword = findViewById(R.id.et_signup_password);
        EditText etConfirmPassword = findViewById(R.id.et_signup_confirm_password);

        btnBack.setOnClickListener(v -> finish());

        btnSignup.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            boolean hasError = false;

            if (username.isEmpty()) {
                etUsername.setError("Username is required");
                hasError = true;
            }

            if (email.isEmpty()) {
                etEmail.setError("Email is required");
                hasError = true;
            } else if (!email.contains("@")) {
                etEmail.setError("Please enter a valid email address");
                hasError = true;
            }

            if (password.isEmpty()) {
                etPassword.setError("Password is required");
                hasError = true;
            }

            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                hasError = true;
            }

            if (hasError) return;

            AppDatabase db = AppDatabase.getInstance(this);
            if (db.userDao().findByUsername(username) != null) {
                etUsername.setError("Username already exists");
                return;
            }

            User newUser = new User(username, email, password);
            db.userDao().insert(newUser);

            // Save session
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            prefs.edit().clear().putString("username", username).apply();

            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(SignupActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
