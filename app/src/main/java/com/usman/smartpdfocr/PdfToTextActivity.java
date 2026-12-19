package com.usman.smartpdfocr;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream;
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle;
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class PdfToTextActivity extends AppCompatActivity {

    private TextView tvPageStatus;
    private EditText etExtractedText, etFromPage, etToPage;
    private Uri selectedPdfUri;
    private int currentPage = 1;
    private int totalPages = 0;

    private final ActivityResultLauncher<Intent> pdfPicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedPdfUri = result.getData().getData();
                    currentPage = 1;
                    loadPageText(currentPage);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_to_text);

        tvPageStatus = findViewById(R.id.tvPageStatus);
        etExtractedText = findViewById(R.id.etExtractedText);
        etFromPage = findViewById(R.id.etFromPage);
        etToPage = findViewById(R.id.etToPage);

        Button btnSelectPdf = findViewById(R.id.btnSelectPdf);
        Button btnPrevPage = findViewById(R.id.btnPrevPage);
        Button btnNextPage = findViewById(R.id.btnNextPage);
        Button btnSaveRangePdf = findViewById(R.id.btnSaveRangePdf);
        Button btnReplacePage = findViewById(R.id.btnReplacePage);
        Button btnCopyText = findViewById(R.id.btnCopyText);
        Button btnSaveTxt = findViewById(R.id.btnSaveTxt);
        Button btnBack = findViewById(R.id.btnBack);

        btnSelectPdf.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("application/pdf");
            pdfPicker.launch(intent);
        });

        btnPrevPage.setOnClickListener(v -> {
            if (selectedPdfUri != null && currentPage > 1) {
                currentPage--;
                loadPageText(currentPage);
            }
        });

        btnNextPage.setOnClickListener(v -> {
            if (selectedPdfUri != null && currentPage < totalPages) {
                currentPage++;
                loadPageText(currentPage);
            }
        });

        btnSaveRangePdf.setOnClickListener(v -> savePageRangeAsPdf());
        btnReplacePage.setOnClickListener(v -> showReplacePageDialog());

        btnCopyText.setOnClickListener(v -> {
            String text = etExtractedText.getText().toString();
            if (!text.isEmpty()) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("PDF Text", text));
                Toast.makeText(this, "Text Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnSaveTxt.setOnClickListener(v -> {
            String text = etExtractedText.getText().toString();
            if (text.isEmpty()) {
                Toast.makeText(this, "No text to save", Toast.LENGTH_SHORT).show();
                return;
            }
            AdManager.showInterstitialIfReady(this, () -> saveTextToFile(text));
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadPageText(int pageNum) {
        if (selectedPdfUri == null) return;
        try (InputStream is = getContentResolver().openInputStream(selectedPdfUri);
             PDDocument doc = PDDocument.load(is)) {
            totalPages = doc.getNumberOfPages();
            tvPageStatus.setText("Page " + pageNum + " of " + totalPages);
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(pageNum);
            stripper.setEndPage(pageNum);
            String text = stripper.getText(doc);
            if (text == null || text.trim().isEmpty()) {
                etExtractedText.setText("[No selectable text on this page. If it is a scanned image PDF, use Photo to Text OCR.]");
            } else {
                etExtractedText.setText(text.trim());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error reading PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void savePageRangeAsPdf() {
        if (selectedPdfUri == null) {
            Toast.makeText(this, "Select a PDF first", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int from = Integer.parseInt(etFromPage.getText().toString().trim());
            int to = Integer.parseInt(etToPage.getText().toString().trim());
            if (from < 1 || to > totalPages || from > to) {
                Toast.makeText(this, "Invalid range (1 to " + totalPages + ")", Toast.LENGTH_SHORT).show();
                return;
            }
            AdManager.showInterstitialIfReady(this, () -> {
                try (InputStream is = getContentResolver().openInputStream(selectedPdfUri);
                     PDDocument srcDoc = PDDocument.load(is);
                     PDDocument newDoc = new PDDocument()) {
                    for (int i = from - 1; i < to; i++) {
                        newDoc.addPage(srcDoc.getPage(i));
                    }
                    File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
                    if (!outDir.exists()) outDir.mkdirs();
                    File outFile = new File(outDir, "Range_" + from + "_to_" + to + "_" + System.currentTimeMillis() + ".pdf");
                    newDoc.save(outFile);
                    Toast.makeText(this, "Saved: " + outFile.getName(), Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid From & To page numbers", Toast.LENGTH_SHORT).show();
        }
    }

    private void showReplacePageDialog() {
        if (selectedPdfUri == null) {
            Toast.makeText(this, "Select a PDF first", Toast.LENGTH_SHORT).show();
            return;
        }
        EditText input = new EditText(this);
        input.setHint("Enter new text for Page " + currentPage);
        new AlertDialog.Builder(this)
                .setTitle("Replace Page " + currentPage)
                .setView(input)
                .setPositiveButton("Replace & Save", (dialog, which) -> {
                    String newText = input.getText().toString();
                    AdManager.showInterstitialIfReady(this, () -> replaceCurrentPage(newText));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void replaceCurrentPage(String newText) {
        try (InputStream is = getContentResolver().openInputStream(selectedPdfUri);
             PDDocument doc = PDDocument.load(is)) {
            PDPage newPage = new PDPage(PDRectangle.A4);
            try (PDPageContentStream cs = new PDPageContentStream(doc, newPage)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.setLeading(16f);
                cs.newLineAtOffset(50, 780);
                for (String line : newText.split("\n")) {
                    cs.showText(line);
                    cs.newLine();
                }
                cs.endText();
            }
            doc.removePage(currentPage - 1);
            doc.getPages().insertBefore(newPage, currentPage - 1 < doc.getNumberOfPages() ? doc.getPage(currentPage - 1) : null);
            File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
            if (!outDir.exists()) outDir.mkdirs();
            File outFile = new File(outDir, "Replaced_Page" + currentPage + "_" + System.currentTimeMillis() + ".pdf");
            doc.save(outFile);
            Toast.makeText(this, "Saved: " + outFile.getName(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Replace failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveTextToFile(String text) {
        try {
            File outDir = new File(getExternalFilesDir(null), "SmartPDFOCR");
            if (!outDir.exists()) outDir.mkdirs();
            File outFile = new File(outDir, "Extracted_Page" + currentPage + "_" + System.currentTimeMillis() + ".txt");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(text.getBytes());
            }
            Toast.makeText(this, "Saved: " + outFile.getName(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error saving TXT", Toast.LENGTH_SHORT).show();
        }
    }
}
