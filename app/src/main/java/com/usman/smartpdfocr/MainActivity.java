package com.usman.smartpdfocr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.card.MaterialCardView;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;

public class MainActivity extends AppCompatActivity {

    private AdView adViewBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        PDFBoxResourceLoader.init(getApplicationContext());
        MobileAds.initialize(this, initializationStatus -> {});
        AdManager.loadInterstitial(this);

        adViewBanner = findViewById(R.id.adViewBanner);
        adViewBanner.loadAd(new AdRequest.Builder().build());

        MaterialCardView cardPdfToText = findViewById(R.id.cardPdfToText);
        MaterialCardView cardTextToPdf = findViewById(R.id.cardTextToPdf);
        MaterialCardView cardOcrScan = findViewById(R.id.cardOcrScan);
        MaterialCardView cardImagesToPdf = findViewById(R.id.cardImagesToPdf);
        MaterialCardView cardPdfToImages = findViewById(R.id.cardPdfToImages);

        cardPdfToText.setOnClickListener(v -> startActivity(new Intent(this, PdfToTextActivity.class)));
        cardTextToPdf.setOnClickListener(v -> startActivity(new Intent(this, TextToPdfActivity.class)));
        cardOcrScan.setOnClickListener(v -> startActivity(new Intent(this, OcrScanActivity.class)));
        cardImagesToPdf.setOnClickListener(v -> startActivity(new Intent(this, ImagesToPdfActivity.class)));
        cardPdfToImages.setOnClickListener(v -> startActivity(new Intent(this, PdfToImagesActivity.class)));

        Button btnNavHome = findViewById(R.id.btnNavHome);
        Button btnNavOcr = findViewById(R.id.btnNavOcr);
        Button btnNavFiles = findViewById(R.id.btnNavFiles);
        Button btnNavSettings = findViewById(R.id.btnNavSettings);

        btnNavHome.setOnClickListener(v -> Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show());
        btnNavOcr.setOnClickListener(v -> startActivity(new Intent(this, OcrScanActivity.class)));
        btnNavFiles.setOnClickListener(v -> startActivity(new Intent(this, MyFilesActivity.class)));
        btnNavSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override
    protected void onDestroy() {
        if (adViewBanner != null) adViewBanner.destroy();
        super.onDestroy();
    }
}
