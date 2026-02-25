package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GuardianDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_guardian_dashboard);

        // Navigation to User Details Activity via Call Now button
        findViewById(R.id.btnCallNow).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GuardianDashboardActivity.this, UserDetailsActivity.class);
                startActivity(intent);
            }
        });

        // Navigation to My Family Activity
        findViewById(R.id.navUsers).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GuardianDashboardActivity.this, MyFamilyActivity.class);
                startActivity(intent);
            }
        });

        // Navigation to Guardian Settings Activity
        findViewById(R.id.navSettings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GuardianDashboardActivity.this, GuardianSettingsActivity.class);
                startActivity(intent);
            }
        });

        // Navigation to Alert History
        findViewById(R.id.navAlerts).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GuardianDashboardActivity.this, AlertHistoryActivity.class);
                startActivity(intent);
            }
        });

        // Monitor button (Stays on current screen as it is the dashboard)
        findViewById(R.id.navMonitor).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Already on monitor/dashboard
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
