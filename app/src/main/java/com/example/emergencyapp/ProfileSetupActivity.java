package com.example.emergencyapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileSetupActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ImageView profileImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_setup);

        profileImage = findViewById(R.id.profileImage);

        // Initialize ActivityResultLauncher for gallery
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (profileImage != null) {
                            profileImage.setImageURI(imageUri);
                            profileImage.setPadding(0, 0, 0, 0); // Remove padding if image is set
                            profileImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }
                });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        findViewById(R.id.btnAddPhoto).setOnClickListener(v -> openGallery());

        Spinner spinner = findViewById(R.id.spinnerGender);
        String[] genders = { "Male", "Female", "Other" };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            String gender = spinner.getSelectedItem().toString();
            new UserRepository().saveUserDetail("gender", gender);
            startActivity(new Intent(ProfileSetupActivity.this, EmergencyContactsActivity.class));
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }
}
