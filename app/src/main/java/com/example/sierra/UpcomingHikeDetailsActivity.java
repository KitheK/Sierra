package com.example.sierra;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class UpcomingHikeDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_NAME = "extra_event_name";
    public static final String EXTRA_EVENT_LOCATION = "extra_event_location";
    public static final String EXTRA_EVENT_MONTH = "extra_event_month";
    public static final String EXTRA_EVENT_DAY = "extra_event_day";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upcoming_hike_details);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        TextView tvTitle = findViewById(R.id.tv_hike_title);
        TextView tvLocation = findViewById(R.id.tv_hike_location);
        TextView tvDate = findViewById(R.id.tv_hike_date);
        MaterialButton btnCta = findViewById(R.id.btn_join_hike);

        String rawName = getIntent().getStringExtra(EXTRA_EVENT_NAME);
        String rawLocation = getIntent().getStringExtra(EXTRA_EVENT_LOCATION);
        String month = getIntent().getStringExtra(EXTRA_EVENT_MONTH);
        String day = getIntent().getStringExtra(EXTRA_EVENT_DAY);

        final String displayName = (rawName == null || rawName.trim().isEmpty())
                ? "Upcoming Hike"
                : rawName.trim();
        final String displayLocation = (rawLocation == null || rawLocation.trim().isEmpty())
                ? "Location TBD"
                : rawLocation.trim();
        if (month == null) month = "";
        if (day == null) day = "";

        tvTitle.setText(displayName);
        tvLocation.setText(displayLocation);
        tvDate.setText((month + " " + day).trim());

        btnCta.setOnClickListener(v -> {
            btnCta.setEnabled(false);
            btnCta.setText("Joined");
            Toast.makeText(this, "You joined " + displayName, Toast.LENGTH_SHORT).show();
        });
    }
}
