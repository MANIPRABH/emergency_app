package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SOSSendingActivity extends AppCompatActivity {

    private TextView tvCountdown;
    private CountDownTimer countDownTimer;

    private com.google.android.gms.location.FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sos_sending);

        fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvCountdown = findViewById(R.id.tvCountdown);
        findViewById(R.id.btnCancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                finish();
            }
        });

        startCountdown();
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(4000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsRemaining = (int) (millisUntilFinished / 1000);
                if (secondsRemaining > 0) {
                    tvCountdown.setText(String.valueOf(secondsRemaining));
                }
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("0");
                sendSOS();
            }
        }.start();
    }

    private void sendSOS() {
        if (androidx.core.app.ActivityCompat.checkSelfPermission(this,
                android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                double lat = 0.0, lon = 0.0;
                if (location != null) {
                    lat = location.getLatitude();
                    lon = location.getLongitude();
                }
                new UserRepository().createAlert("SOS", "Emergency alert triggered", lat, lon);
            });
        } else {
            new UserRepository().createAlert("SOS", "Emergency alert triggered (no GPS)", 0.0, 0.0);
        }

        // Navigate to SOS Sent screen
        Intent intent = new Intent(this, SOSSentActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
