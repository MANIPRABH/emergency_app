package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        View offlineModeCard = findViewById(R.id.offlineModeCard);
        if (offlineModeCard != null) {
            offlineModeCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, OfflineModeActivity.class);
                    startActivity(intent);
                }
            });
        }

        View rescuePointsCard = findViewById(R.id.rescuePointsCard);
        if (rescuePointsCard != null) {
            rescuePointsCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, NearestMapActivity.class);
                    startActivity(intent);
                }
            });
        }

        View aiGuidanceCard = findViewById(R.id.aiGuidanceCard);
        if (aiGuidanceCard != null) {
            aiGuidanceCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, GuidanceActivity.class);
                    startActivity(intent);
                }
            });
        }

        View sosButton = findViewById(R.id.sosButton);
        if (sosButton != null) {
            sosButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, SelectEmergencyActivity.class);
                    startActivity(intent);
                }
            });
        }

        View notificationButton = findViewById(R.id.notificationButton);
        if (notificationButton != null) {
            notificationButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, NotificationActivity.class);
                    startActivity(intent);
                }
            });
        }

        View offlineNav = findViewById(R.id.offlineNav);
        if (offlineNav != null) {
            offlineNav.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, OfflineModeActivity.class);
                    startActivity(intent);
                }
            });
        }

        View familyNav = findViewById(R.id.familyNav);
        if (familyNav != null) {
            familyNav.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, FamilySafetyActivity.class);
                    startActivity(intent);
                }
            });
        }

        View settingsNav = findViewById(R.id.settingsNav);
        if (settingsNav != null) {
            settingsNav.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
                    startActivity(intent);
                }
            });
        }
    }
}