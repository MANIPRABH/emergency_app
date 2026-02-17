package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    private boolean isTransitioning = false;
    private final Handler handler = new Handler();
    private final Runnable runnable = this::startOnboarding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Auto transition after 2 seconds
        handler.postDelayed(runnable, 2000);

        findViewById(R.id.getStartedBtn).setOnClickListener(v -> startOnboarding());
    }

    private synchronized void startOnboarding() {
        if (isTransitioning) return;
        isTransitioning = true;
        
        handler.removeCallbacks(runnable);
        Intent intent = new Intent(SplashActivity.this, Info1Activity.class);
        startActivity(intent);
        finish();
    }
}