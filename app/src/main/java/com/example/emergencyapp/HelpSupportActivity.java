package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_help_support);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        // FAQ Navigation
        findViewById(R.id.faqOfflineMode).setOnClickListener(v -> {
            startActivity(new Intent(this, HowOfflineModeWorksActivity.class));
        });

        findViewById(R.id.faqAddContacts).setOnClickListener(v -> {
            startActivity(new Intent(this, HowToAddContactsActivity.class));
        });

        findViewById(R.id.faqPressSOS).setOnClickListener(v -> {
            startActivity(new Intent(this, PressSOSActivity.class));
        });

        findViewById(R.id.faqBecomeGuardian).setOnClickListener(v -> {
            startActivity(new Intent(this, BecomeGuardianActivity.class));
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
