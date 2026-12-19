package com.usman.smartpdfocr;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;

public class TextToPdfActivity extends AppCompatActivity {

    private EditText etPdfFileName, etInputText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_to_pdf);

        etPdfFileName = findViewById(R.id.etPdfFileName);
        etInputText = findViewById(R.id.etInputText);

        String incomingText = getIntent().getStringExtra("OCR_TEXT");
        if (incomingText != null) {
            etInputText.setText(incomingText);
        }

        Button btnClearText = findViewById(R.id.btnClearText);
        Button btnCreatePdf = findViewById(R.id.btnCreatePdf);
        Button btnBack = findViewById(R.id.btnBack);

        btnClearText.setOnClickListener(v -> etInputText.setText(""));
        btnCreatePdf.setOnClickListener(v -> {
            String text = etInputText.getText().toString().trim();
            if (text.isEmpty()) {
                Toast.makeText(this, "Please enter some text", Toast.LENGTH_SHORT).show();
                return;
            }
            AdManager.showInterstitialIfReady(this, () -> generateMultiPagePdf(text));
        });
        btnBack.setOnClickListener(v -> finish());
    }

    private void generateMultiPagePdf(String text) {
        String name = etPdfFileName.getText().toString().trim();
        if (name.isEmpty()) name = "TextPDF_" + System.currentTimeMillis();

        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setTextSize(14f);

        int pageWidth = 595;  // A4 width in points
        int pageHeight = 842; // A4 height in points
        int margin = 40;
        int y = margin + 20;
        int lineHeight = 20;
        int pageNumber = 1;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        String[] paragraphs = text.split("\n");
        for (String para : paragraphs) {
            String[] words = para.split(" ");
            StringBuilder line = new StringBuilder();
            for (String word : words) {
                String testLine = line.length() == 0 ? word : line + " " + word;
                if (paint.measureText(testLine) > (pageWidth - 2 * margin)) {
                    canvas.drawText(line.toString(), margin, y, paint);
                    y += lineHeight;
                    line = new StringBuilder(word);
                    if (y > pageHeight - margin) {
                        pdfDocument.finishPage(page);
                        pageNumber++;
                        pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                        page = pdfDocument.startPage(pageInfo);
                        canvas = page.getCanvas();
                        y = margin + 20;
                    }
                } else {
                    line = new StringBuilder(testLine);
                }
            }
            if (line.length() > 0) {
                canvas.drawText(line.toString(), margin, y, paint);
                y += lineHeight;
            }
        }
        pdfDocument.finishPage(page);

        try {
            File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
            if (!outDir.exists()) outDir.mkdirs();
            File file = new File(outDir, name + ".pdf");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                pdfDocument.writeTo(fos);
            }
            Toast.makeText(this, "PDF Saved: " + file.getName(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            pdfDocument.close();
        }
    }
}
