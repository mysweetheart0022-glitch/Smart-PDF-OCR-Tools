package com.usman.smartpdfocr;

import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ImagesToPdfActivity extends AppCompatActivity {

    private final List<Uri> imageUris = new ArrayList<>();
    private TextView tvSelectedImagesCount;
    private EditText etImgPdfName;

    private final ActivityResultLauncher<Intent> multiImgPicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUris.clear();
                    ClipData clipData = result.getData().getClipData();
                    if (clipData != null) {
                        for (int i = 0; i < clipData.getItemCount(); i++) {
                            imageUris.add(clipData.getItemAt(i).getUri());
                        }
                    } else if (result.getData().getData() != null) {
                        imageUris.add(result.getData().getData());
                    }
                    tvSelectedImagesCount.setText(imageUris.size() + " Images Selected");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_images_to_pdf);

        tvSelectedImagesCount = findViewById(R.id.tvSelectedImagesCount);
        etImgPdfName = findViewById(R.id.etImgPdfName);

        Button btnSelectImages = findViewById(R.id.btnSelectImages);
        Button btnConvertImagesToPdf = findViewById(R.id.btnConvertImagesToPdf);
        Button btnBack = findViewById(R.id.btnBack);

        btnSelectImages.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            multiImgPicker.launch(intent);
        });

        btnConvertImagesToPdf.setOnClickListener(v -> {
            if (imageUris.isEmpty()) {
                Toast.makeText(this, "Select at least 1 photo", Toast.LENGTH_SHORT).show();
                return;
            }
            AdManager.showInterstitialIfReady(this, this::createPdfFromImages);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void createPdfFromImages() {
        String name = etImgPdfName.getText().toString().trim();
        if (name.isEmpty()) name = "ImagesPDF_" + System.currentTimeMillis();

        PdfDocument pdfDocument = new PdfDocument();
        int pageWidth = 595;
        int pageHeight = 842;

        try {
            for (int i = 0; i < imageUris.size(); i++) {
                try (InputStream is = getContentResolver().openInputStream(imageUris.get(i))) {
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    if (bmp == null) continue;
                    PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, i + 1).create();
                    PdfDocument.Page page = pdfDocument.startPage(info);
                    Canvas canvas = page.getCanvas();
                    Rect dest = new Rect(20, 20, pageWidth - 20, pageHeight - 20);
                    canvas.drawBitmap(bmp, null, dest, null);
                    pdfDocument.finishPage(page);
                    bmp.recycle();
                }
            }
            File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
            if (!outDir.exists()) outDir.mkdirs();
            File file = new File(outDir, name + ".pdf");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                pdfDocument.writeTo(fos);
            }
            Toast.makeText(this, "Saved: " + file.getName(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            pdfDocument.close();
        }
    }
}
