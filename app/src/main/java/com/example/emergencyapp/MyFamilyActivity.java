package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MyFamilyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_family);

        // Back Button
        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        // FAB - Add Member
        findViewById(R.id.btnAddMember).setOnClickListener(v -> {
            startActivity(new Intent(MyFamilyActivity.this, AddMemberActivity.class));
        });

        // Bottom Navigation
        findViewById(R.id.navMonitor).setOnClickListener(v -> {
            startActivity(new Intent(MyFamilyActivity.this, GuardianDashboardActivity.class));
            finish(); // Finish current to prevent stacking dashboard multiple times
        });

        findViewById(R.id.navAlerts).setOnClickListener(v -> {
            startActivity(new Intent(MyFamilyActivity.this, NotificationActivity.class));
        });

        findViewById(R.id.navSettings).setOnClickListener(v -> {
            startActivity(new Intent(MyFamilyActivity.this, GuardianSettingsActivity.class));
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
