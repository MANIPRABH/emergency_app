package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class OfflineModeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_offline_mode);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        // First Aid Guide Card Navigation
        findViewById(R.id.firstAidGuideCard).setOnClickListener(v -> {
            startActivity(new Intent(OfflineModeActivity.this, FirstAidGuideActivity.class));
        });

        // Offline Maps Card Navigation
        findViewById(R.id.offlineMapsCard).setOnClickListener(v -> {
            startActivity(new Intent(OfflineModeActivity.this, OfflineMapsActivity.class));
        });

        // Document Vault Card Navigation
        findViewById(R.id.documentVaultCard).setOnClickListener(v -> {
            startActivity(new Intent(OfflineModeActivity.this, DocumentVaultActivity.class));
        });

        // Safety Tips Card Navigation
        findViewById(R.id.safetyTipsCard).setOnClickListener(v -> {
            startActivity(new Intent(OfflineModeActivity.this, SafetyTipsActivity.class));
        });
    }
}