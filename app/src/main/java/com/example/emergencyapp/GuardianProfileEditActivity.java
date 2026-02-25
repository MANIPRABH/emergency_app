package com.example.emergencyapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import androidx.appcompat.app.AppCompatActivity;

public class GuardianProfileEditActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guardian_profile_edit);

        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());

        // Set up Relationship Dropdown
        String[] relationships = new String[] {"Parent", "Sibling", "Spouse", "Friend", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, relationships);
        AutoCompleteTextView spinnerRelationship = findViewById(R.id.spinnerRelationship);
        if (spinnerRelationship != null) {
            spinnerRelationship.setAdapter(adapter);
        }
    }
}
