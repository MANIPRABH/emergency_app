package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutAppActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about_app);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        // Privacy Policy Navigation
        findViewById(R.id.btnPrivacyPolicy).setOnClickListener(v -> {
            startActivity(new Intent(AboutAppActivity.this, PrivacyPolicyActivity.class));
        });

        // Terms of Service Navigation
        findViewById(R.id.btnTermsOfService).setOnClickListener(v -> {
            startActivity(new Intent(AboutAppActivity.this, TermsOfServiceActivity.class));
        });

        // Open Source Licenses Navigation
        findViewById(R.id.btnOpenSource).setOnClickListener(v -> {
            startActivity(new Intent(AboutAppActivity.this, OpenSourceLicensesActivity.class));
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
