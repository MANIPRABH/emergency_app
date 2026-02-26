package com.example.emergencyapp;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DocumentVaultActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> galleryLauncher;
    private int lastClickedButtonId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_document_vault);

        // Initialize ActivityResultLauncher for gallery
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null && lastClickedButtonId != -1) {
                            TextView btn = findViewById(lastClickedButtonId);
                            String fileName = "doc_" + lastClickedButtonId;

                            new UserRepository().uploadFile("vault", imageUri, fileName,
                                    new UserRepository.OnUploadListener() {
                                        @Override
                                        public void onSuccess(String url) {
                                            if (btn != null) {
                                                btn.setText("Uploaded");
                                                btn.setTextColor(ContextCompat.getColor(DocumentVaultActivity.this,
                                                        R.color.status_green_text));
                                                btn.setClickable(false);
                                            }
                                            Toast.makeText(DocumentVaultActivity.this, "File Uploaded Successfully",
                                                    Toast.LENGTH_SHORT).show();
                                        }

                                        @Override
                                        public void onFailure(String error) {
                                            Toast.makeText(DocumentVaultActivity.this, "Upload Failed: " + error,
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }
                    }
                });

        findViewById(R.id.backBtn).setOnClickListener(v -> onBackPressed());

        findViewById(R.id.btnUploadID).setOnClickListener(v -> {
            lastClickedButtonId = R.id.btnUploadID;
            openGallery();
        });

        findViewById(R.id.btnUploadMedical).setOnClickListener(v -> {
            lastClickedButtonId = R.id.btnUploadMedical;
            openGallery();
        });

        findViewById(R.id.btnUploadInsurance).setOnClickListener(v -> {
            lastClickedButtonId = R.id.btnUploadInsurance;
            openGallery();
        });

        findViewById(R.id.btnUploadNotes).setOnClickListener(v -> {
            lastClickedButtonId = R.id.btnUploadNotes;
            openGallery();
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
