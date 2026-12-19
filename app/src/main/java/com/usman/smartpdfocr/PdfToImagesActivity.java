package com.usman.smartpdfocr;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;

public class PdfToImagesActivity extends AppCompatActivity {

    private TextView tvPdfToImgStatus;

    private final ActivityResultLauncher<Intent> pdfPicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        AdManager.showInterstitialIfReady(this, () -> convertPdfToJpgs(uri));
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_to_images);

        tvPdfToImgStatus = findViewById(R.id.tvPdfToImgStatus);
        Button btnPickPdfForImg = findViewById(R.id.btnPickPdfForImg);
        Button btnBack = findViewById(R.id.btnBack);

        btnPickPdfForImg.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("application/pdf");
            pdfPicker.launch(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void convertPdfToJpgs(Uri uri) {
        try (ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(uri, "r");
             PdfRenderer renderer = new PdfRenderer(pfd)) {

            File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
            if (!outDir.exists()) outDir.mkdirs();

            int count = renderer.getPageCount();
            for (int i = 0; i < count; i++) {
                PdfRenderer.Page page = renderer.openPage(i);
                Bitmap bmp = Bitmap.createBitmap(page.getWidth() * 2, page.getHeight() * 2, Bitmap.Config.ARGB_8888);
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                File imgFile = new File(outDir, "PDF_Page_" + (i + 1) + "_" + System.currentTimeMillis() + ".jpg");
                try (FileOutputStream fos = new FileOutputStream(imgFile)) {
                    bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                }
                bmp.recycle();
                page.close();
            }
            tvPdfToImgStatus.setText("Done! Saved " + count + " JPG images in My Files.");
            Toast.makeText(this, "Saved " + count + " images!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            tvPdfToImgStatus.setText("Error: " + e.getMessage());
        }
    }
}
