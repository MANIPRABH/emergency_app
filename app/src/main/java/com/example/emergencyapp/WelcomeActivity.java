package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WelcomeActivity extends AppCompatActivity {

    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.backBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        EditText passwordInput = findViewById(R.id.passwordInput);
        ImageView toggle = findViewById(R.id.passwordVisibilityToggle);

        if (toggle != null && passwordInput != null) {
            toggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    isPasswordVisible = !isPasswordVisible;
                    if (isPasswordVisible) {
                        passwordInput.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        toggle.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
                    } else {
                        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        toggle.setImageResource(android.R.drawable.ic_menu_view);
                    }
                    passwordInput.setSelection(passwordInput.getText().length());
                }
            });
        }

        View loginBtn = findViewById(R.id.loginBtn);
        EditText emailInput = findViewById(R.id.emailInput);
        if (loginBtn != null) {
            loginBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String email = emailInput != null ? emailInput.getText().toString().trim() : "";
                    String password = passwordInput != null ? passwordInput.getText().toString().trim() : "";

                    if (email.isEmpty() || password.isEmpty())
                        return;

                    // Note: Using 'email' as username for Django if no separate field exists
                    new UserRepository().login(email, password, new UserRepository.OnAuthListener() {
                        @Override
                        public void onSuccess(String message) {
                            Intent intent = new Intent(WelcomeActivity.this, DashboardActivity.class);
                            startActivity(intent);
                            finishAffinity();
                        }

                        @Override
                        public void onFailure(String error) {
                            android.widget.Toast.makeText(WelcomeActivity.this, "Login Failed: " + error,
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        }

        TextView signUpBtn = findViewById(R.id.signUpBtn);
        if (signUpBtn != null) {
            signUpBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(WelcomeActivity.this, CreateAccountActivity.class);
                    startActivity(intent);
                }
            });
        }
    }
}