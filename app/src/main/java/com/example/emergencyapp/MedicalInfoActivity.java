package com.example.emergencyapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MedicalInfoActivity extends AppCompatActivity {

    private android.widget.EditText etAllergies, etConditions, etMedications;
    private String selectedBloodGroup = "";
    private final android.widget.TextView[] bgButtons = new android.widget.TextView[8];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_medical_info);

        etAllergies = findViewById(R.id.etAllergies);
        etConditions = findViewById(R.id.etConditions);
        etMedications = findViewById(R.id.etMedications);

        initBloodGroupButtons();
        fetchProfile();

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            java.util.Map<String, Object> medicalInfo = new java.util.HashMap<>();
            medicalInfo.put("blood_type", selectedBloodGroup);
            medicalInfo.put("allergies", etAllergies.getText().toString());
            medicalInfo.put("medications", etMedications.getText().toString());
            // Conditions can be merged into a notes field or separate if backend allowed
            // Profile model currently has gender, blood_type, allergies, medications

            new UserRepository().saveUserDetails(medicalInfo);
            startActivity(new Intent(MedicalInfoActivity.this, PermissionsActivity.class));
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initBloodGroupButtons() {
        bgButtons[0] = findViewById(R.id.bgApositive);
        bgButtons[1] = findViewById(R.id.bgAnegative);
        bgButtons[2] = findViewById(R.id.bgBpositive);
        bgButtons[3] = findViewById(R.id.bgBnegative);
        bgButtons[4] = findViewById(R.id.bgOpositive);
        bgButtons[5] = findViewById(R.id.bgOnegative);
        bgButtons[6] = findViewById(R.id.bgABpositive);
        bgButtons[7] = findViewById(R.id.bgABnegative);

        for (android.widget.TextView btn : bgButtons) {
            btn.setOnClickListener(v -> {
                selectedBloodGroup = btn.getText().toString();
                highlightSelectedButton(btn);
            });
        }
    }

    private void highlightSelectedButton(android.widget.TextView selectedBtn) {
        for (android.widget.TextView btn : bgButtons) {
            btn.setBackgroundResource(R.drawable.edit_text_background);
            btn.setTextColor(0xFF1A1C3D);
        }
        selectedBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF673AB7));
        selectedBtn.setTextColor(android.graphics.Color.WHITE);
    }

    private void fetchProfile() {
        new UserRepository().getProfile(new UserRepository.OnDataListener<java.util.Map<String, Object>>() {
            @Override
            public void onSuccess(java.util.Map<String, Object> data) {
                if (data.containsKey("blood_type")) {
                    selectedBloodGroup = (String) data.get("blood_type");
                    for (android.widget.TextView btn : bgButtons) {
                        if (btn.getText().toString().equals(selectedBloodGroup)) {
                            highlightSelectedButton(btn);
                        }
                    }
                }
                if (data.containsKey("allergies"))
                    etAllergies.setText((String) data.get("allergies"));
                if (data.containsKey("medications"))
                    etMedications.setText((String) data.get("medications"));
            }

            @Override
            public void onFailure(String error) {
                // Ignore or log error
            }
        });
    }
}
