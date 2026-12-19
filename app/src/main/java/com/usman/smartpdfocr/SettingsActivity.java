package com.usman.smartpdfocr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Button btnPrivacyPolicy = findViewById(R.id.btnPrivacyPolicy);
        Button btnShareApp = findViewById(R.id.btnShareApp);
        Button btnBack = findViewById(R.id.btnBack);

        btnPrivacyPolicy.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage("Smart PDF & OCR Tools processes all PDF files and OCR scans 100% offline on your device. No personal files are uploaded to any server. Google AdMob is used to display ads.")
                .setPositiveButton("OK", null)
                .show());

        btnShareApp.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, "Download Smart PDF & OCR Tools - Offline PDF & Photo to Text Converter!");
            startActivity(Intent.createChooser(share, "Share App"));
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
