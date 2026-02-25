package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GuardianSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_guardian_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onBackPressed();
                }
            });
        }

        // Edit Profile Navigation
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, GuardianProfileEditActivity.class));
        });

        // Language Navigation
        findViewById(R.id.btnLanguage).setOnClickListener(v -> {
            startActivity(new Intent(this, LanguageActivity.class));
        });

        // Help & Support Navigation
        findViewById(R.id.btnHelpSupport).setOnClickListener(v -> {
            startActivity(new Intent(this, HelpSupportActivity.class));
        });

        // About App Navigation
        findViewById(R.id.btnAboutApp).setOnClickListener(v -> {
            startActivity(new Intent(this, AboutAppActivity.class));
        });

        // Bottom Navigation Logic
        findViewById(R.id.navMonitor).setOnClickListener(v -> {
            Intent intent = new Intent(this, GuardianDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navUsers).setOnClickListener(v -> {
            Intent intent = new Intent(this, MyFamilyActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnLogout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(GuardianSettingsActivity.this, "Logging out...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(GuardianSettingsActivity.this, WelcomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
