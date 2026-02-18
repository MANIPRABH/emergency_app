package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SelectEmergencyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_select_emergency);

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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set up click listeners for the cards to navigate to SOSSendingActivity
        View.OnClickListener sosClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SelectEmergencyActivity.this, SOSSendingActivity.class));
            }
        };

        findViewById(R.id.cardFire).setOnClickListener(sosClickListener);
        findViewById(R.id.cardMedical).setOnClickListener(sosClickListener);
        findViewById(R.id.cardAccident).setOnClickListener(sosClickListener);
        findViewById(R.id.cardDisaster).setOnClickListener(sosClickListener);
        findViewById(R.id.cardCrime).setOnClickListener(sosClickListener);
        findViewById(R.id.cardDanger).setOnClickListener(sosClickListener);
    }
}
