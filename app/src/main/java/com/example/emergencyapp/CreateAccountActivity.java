package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreateAccountActivity extends AppCompatActivity {

    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_account);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        EditText passwordInput = findViewById(R.id.passwordInput);
        ImageView toggle = findViewById(R.id.passwordVisibilityToggle);

        toggle.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                passwordInput.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                toggle.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            } else {
                passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                toggle.setImageResource(android.R.drawable.ic_menu_view);
            }
            passwordInput.setSelection(passwordInput.getText().length());
        });

        findViewById(R.id.nextBtn).setOnClickListener(v -> {
            EditText emailInput = findViewById(R.id.emailInput);
            EditText passwordInput2 = findViewById(R.id.passwordInput);
            EditText nameInput = findViewById(R.id.nameInput);

            String email = emailInput != null ? emailInput.getText().toString().trim() : "";
            String password = passwordInput2 != null ? passwordInput2.getText().toString().trim() : "";
            String name = nameInput != null ? nameInput.getText().toString().trim() : "";

            if (email.isEmpty() || password.isEmpty())
                return;

            new UserRepository().register(email, password, email, "user", new UserRepository.OnAuthListener() {
                @Override
                public void onSuccess(String message) {
                    new UserRepository().saveUserDetail("name", name);
                    startActivity(new Intent(CreateAccountActivity.this, WelcomeActivity.class));
                    finish();
                }

                @Override
                public void onFailure(String error) {
                    android.widget.Toast.makeText(CreateAccountActivity.this, "Registration Failed: " + error,
                            android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}