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

public class GuidanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_guidance);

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

        View medicalCard = findViewById(R.id.medicalEmergencyCard);
        if (medicalCard != null) {
            medicalCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(GuidanceActivity.this, MedicalActivity.class);
                    startActivity(intent);
                }
            });
        }

        View fireCard = findViewById(R.id.fireEmergencyCard);
        if (fireCard != null) {
            fireCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(GuidanceActivity.this, FireActivity.class);
                    startActivity(intent);
                }
            });
        }

        View accidentCard = findViewById(R.id.accidentEmergencyCard);
        if (accidentCard != null) {
            accidentCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(GuidanceActivity.this, AccidentActivity.class);
                    startActivity(intent);
                }
            });
        }

        View naturalCard = findViewById(R.id.naturalEmergencyCard);
        if (naturalCard != null) {
            naturalCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(GuidanceActivity.this, NaturalActivity.class);
                    startActivity(intent);
                }
            });
        }
    }
}
