package com.usman.smartpdfocr;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.FileOutputStream;

public class OcrScanActivity extends AppCompatActivity {

    private EditText etOcrResult;
    private TextRecognizer recognizer;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) processImageUri(imageUri);
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
                    if (photo != null) processBitmap(photo);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr_scan);

        etOcrResult = findViewById(R.id.etOcrResult);
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        Button btnPickGallery = findViewById(R.id.btnPickGallery);
        Button btnOpenCamera = findViewById(R.id.btnOpenCamera);
        Button btnCopyOcr = findViewById(R.id.btnCopyOcr);
        Button btnMakePdfFromOcr = findViewById(R.id.btnMakePdfFromOcr);
        Button btnSaveOcrTxt = findViewById(R.id.btnSaveOcrTxt);
        Button btnBack = findViewById(R.id.btnBack);

        btnPickGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        btnOpenCamera.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(intent);
        });

        btnCopyOcr.setOnClickListener(v -> {
            String txt = etOcrResult.getText().toString();
            if (!txt.isEmpty()) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("OCR Text", txt));
                Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnMakePdfFromOcr.setOnClickListener(v -> {
            String txt = etOcrResult.getText().toString();
            if (!txt.isEmpty()) {
                Intent intent = new Intent(this, TextToPdfActivity.class);
                intent.putExtra("OCR_TEXT", txt);
                startActivity(intent);
            }
        });

        btnSaveOcrTxt.setOnClickListener(v -> {
            String txt = etOcrResult.getText().toString();
            if (txt.isEmpty()) return;
            AdManager.showInterstitialIfReady(this, () -> {
                try {
                    File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
                    if (!outDir.exists()) outDir.mkdirs();
                    File file = new File(outDir, "OCR_" + System.currentTimeMillis() + ".txt");
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(txt.getBytes());
                    }
                    Toast.makeText(this, "Saved: " + file.getName(), Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void processImageUri(Uri uri) {
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            runOcr(image);
        } catch (Exception e) {
            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
        }
    }

    private void processBitmap(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        runOcr(image);
    }

    private void runOcr(InputImage image) {
        etOcrResult.setText("Scanning offline...");
        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String result = visionText.getText();
                    etOcrResult.setText(result.isEmpty() ? "No text detected." : result);
                })
                .addOnFailureListener(e -> etOcrResult.setText("OCR Failed: " + e.getMessage()));
    }
}
