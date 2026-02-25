package com.example.emergencyapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NearestMapActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nearest_map);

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

        // Set up call functionality for Hospital
        findViewById(R.id.btnCallHospital).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeCall("04466726618");
            }
        });

        // Set up call functionality for Police
        findViewById(R.id.btnCallPolice).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeCall("04466726618");
            }
        });

        // Set up navigation for Hospital
        findViewById(R.id.btnNavigateHospital).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGoogleMaps("Saveetha Hospitals");
            }
        });

        // Set up navigation for Police Station
        findViewById(R.id.btnNavigatePolice).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGoogleMaps("Central Police Station");
            }
        });
    }

    private void makeCall(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    private void openGoogleMaps(String locationName) {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(locationName));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // Fallback to any maps app if Google Maps is not installed
            startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
        }
    }
}
