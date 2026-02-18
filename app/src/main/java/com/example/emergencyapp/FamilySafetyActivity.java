package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class FamilySafetyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_family_safety);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        findViewById(R.id.btnAddMember).setOnClickListener(v -> {
            startActivity(new Intent(FamilySafetyActivity.this, AddMemberActivity.class));
        });

        View.OnClickListener liveTrackingListener = v -> {
            startActivity(new Intent(FamilySafetyActivity.this, FamilyLiveActivity.class));
        };

        findViewById(R.id.cardSarah).setOnClickListener(liveTrackingListener);
        findViewById(R.id.cardMike).setOnClickListener(liveTrackingListener);
        findViewById(R.id.liveMapPreview).setOnClickListener(liveTrackingListener);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
