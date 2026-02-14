package com.example.sierra.ui.onboarding;
import com.example.sierra.R;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class LocationPermissionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_permission);

        findViewById(R.id.btn_close).setOnClickListener(v -> finish());
        findViewById(R.id.btn_not_now).setOnClickListener(v -> finish());
        findViewById(R.id.btn_enable).setOnClickListener(v -> {
            // Request permission
        });
    }
}
