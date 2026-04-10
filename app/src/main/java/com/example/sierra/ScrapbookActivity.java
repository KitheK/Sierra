package com.example.sierra;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.ScrapbookAdapter;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.entity.ScrapbookEntryEntity;
import com.example.sierra.data.repository.ScrapbookRepository;

public class ScrapbookActivity extends AppCompatActivity {
    private ScrapbookRepository scrapbookRepository;
    private ScrapbookAdapter adapter;
    private Uri pendingImageUri;
    private ActivityResultLauncher<String> imagePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scrapbook);

        scrapbookRepository = new ScrapbookRepository(getApplication());
        RecyclerView recyclerView = findViewById(R.id.rv_scrapbook);
        adapter = new ScrapbookAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> pendingImageUri = uri);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_add_entry).setOnClickListener(v -> showCreateEntryDialog());

        String userId = AuthManager.getInstance(this).getCurrentUserId();
        scrapbookRepository.getByUser(userId).observe(this, entries -> {
            adapter.submitList(entries);
            findViewById(R.id.tv_empty_scrapbook).setVisibility(entries == null || entries.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
        });
    }

    private void showCreateEntryDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 16, 32, 8);

        EditText title = new EditText(this);
        title.setHint("Title");
        EditText note = new EditText(this);
        note.setHint("Memory note");
        EditText routeId = new EditText(this);
        routeId.setHint("Associated routeId (optional)");
        routeId.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText activityId = new EditText(this);
        activityId.setHint("Associated activityId (optional)");
        activityId.setInputType(InputType.TYPE_CLASS_NUMBER);

        android.widget.TextView photoHint = new android.widget.TextView(this);
        photoHint.setText("Tap here to choose photo");
        photoHint.setPadding(0, 24, 0, 0);
        photoHint.setOnClickListener(v -> imagePicker.launch("image/*"));

        container.addView(title);
        container.addView(note);
        container.addView(routeId);
        container.addView(activityId);
        container.addView(photoHint, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle("New Scrapbook Entry")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    ScrapbookEntryEntity entry = new ScrapbookEntryEntity();
                    entry.userId = AuthManager.getInstance(this).getCurrentUserId();
                    entry.title = valueOrDefault(title.getText().toString(), "Untitled memory");
                    entry.note = valueOrDefault(note.getText().toString(), "");
                    entry.imageUri = pendingImageUri == null ? "" : pendingImageUri.toString();
                    entry.routeId = parseNullableLong(routeId.getText().toString());
                    entry.activityId = parseNullableLong(activityId.getText().toString());
                    scrapbookRepository.insert(entry);
                    pendingImageUri = null;
                })
                .show();
    }

    private String valueOrDefault(String value, String fallback) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private Long parseNullableLong(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) return null;
        try {
            return Long.parseLong(trimmed);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
