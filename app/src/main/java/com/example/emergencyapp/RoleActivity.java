package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RoleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_role);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.userCard).setOnClickListener(v -> {
            navigateToWelcome();
        });

        findViewById(R.id.guardianCard).setOnClickListener(v -> {
            navigateToGuardian();
        });
    }

    private void navigateToWelcome() {
        Intent intent = new Intent(RoleActivity.this, WelcomeActivity.class);
        startActivity(intent);
    }

    private void navigateToGuardian() {
        Intent intent = new Intent(RoleActivity.this, GuardianActivity.class);
        startActivity(intent);
    }
}