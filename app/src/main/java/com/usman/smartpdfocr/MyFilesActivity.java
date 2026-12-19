package com.usman.smartpdfocr;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MyFilesActivity extends AppCompatActivity {

    private ListView listViewFiles;
    private final List<File> fileList = new ArrayList<>();
    private final List<String> fileNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_files);

        listViewFiles = findViewById(R.id.listViewFiles);
        Button btnRefreshFiles = findViewById(R.id.btnRefreshFiles);
        Button btnBack = findViewById(R.id.btnBack);

        loadFiles();

        btnRefreshFiles.setOnClickListener(v -> loadFiles());
        btnBack.setOnClickListener(v -> finish());

        listViewFiles.setOnItemClickListener((parent, view, position, id) -> {
            File selected = fileList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle(selected.getName())
                    .setItems(new String[]{"Share File", "Delete File"}, (dialog, which) -> {
                        if (which == 0) {
                            shareFile(selected);
                        } else {
                            if (selected.delete()) {
                                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                                loadFiles();
                            }
                        }
                    })
                    .show();
        });
    }

    private void loadFiles() {
        fileList.clear();
        fileNames.clear();
        File dir = new File(getExternalFilesDir(null), "SmartPDFOCR");
        if (dir.exists() && dir.listFiles() != null) {
            for (File f : dir.listFiles()) {
                fileList.add(f);
                fileNames.add(f.getName());
            }
        }
        listViewFiles.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, fileNames));
    }

    private void shareFile(File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("*/*");
        share.putExtra(Intent.EXTRA_STREAM, uri);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(share, "Share via"));
    }
}
