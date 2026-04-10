package com.example.sierra;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.repository.UserRepository;
import com.example.sierra.util.ThemePreferences;

public class SettingsActivity extends AppCompatActivity {
    private SharedPreferences prefs;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = ThemePreferences.prefs(this);
        userRepository = new UserRepository(getApplication());

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.row_edit_profile).setOnClickListener(v ->
                startActivity(new Intent(this, EditProfileActivity.class)));

        setupSwitch(R.id.switch_location_sharing, "location_sharing", true);
        setupSwitch(R.id.switch_auto_pause, "auto_pause", true);
        setupDarkModeSwitch();

        findViewById(R.id.row_activity_visibility).setOnClickListener(v -> cycleVisibility((TextView) findViewById(R.id.tv_activity_visibility_value)));
        findViewById(R.id.row_gps_sensitivity).setOnClickListener(v -> cycleGps((TextView) findViewById(R.id.tv_gps_value)));
        findViewById(R.id.row_push_notifications).setOnClickListener(v ->
                Toast.makeText(this, "Push notification settings saved", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_logout).setOnClickListener(v -> logout());

        bindProfileHeader();
        bindValues();
    }

    private void setupSwitch(int id, String key, boolean defaultValue) {
        SwitchCompat sw = findViewById(id);
        sw.setChecked(prefs.getBoolean(key, defaultValue));
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> prefs.edit().putBoolean(key, isChecked).apply());
    }

    private void setupDarkModeSwitch() {
        ThemePreferences.migrateLegacyIfNeeded(prefs);
        SwitchCompat sw = findViewById(R.id.switch_dark_mode);
        sw.setOnCheckedChangeListener(null);
        sw.setChecked(ThemePreferences.isEffectiveDarkMode(this));
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String mode = isChecked ? ThemePreferences.MODE_DARK : ThemePreferences.MODE_LIGHT;
            prefs.edit()
                    .putString(ThemePreferences.KEY_THEME_MODE, mode)
                    .putBoolean("dark_mode", isChecked)
                    .apply();
            ThemePreferences.applyNightMode(mode);
            recreate();
        });
    }

    private void bindProfileHeader() {
        TextView tvName = findViewById(R.id.tv_settings_name);
        TextView tvMeta = findViewById(R.id.tv_settings_meta);
        userRepository.getProfile().observe(this, profile -> {
            if (profile == null) return;
            tvName.setText(profile.name);
            String year = new java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault())
                    .format(new java.util.Date(profile.memberSince));
            tvMeta.setText("Pro Athlete • Member since " + year);
        });
    }

    private void bindValues() {
        ((TextView) findViewById(R.id.tv_activity_visibility_value))
                .setText(prefs.getString("activity_visibility", "Friends Only"));
        ((TextView) findViewById(R.id.tv_gps_value))
                .setText(prefs.getString("gps_sensitivity", "High Accuracy"));
    }

    private void cycleVisibility(TextView label) {
        String current = prefs.getString("activity_visibility", "Friends Only");
        String next;
        if ("Friends Only".equals(current)) next = "Private";
        else if ("Private".equals(current)) next = "Public";
        else next = "Friends Only";
        prefs.edit().putString("activity_visibility", next).apply();
        label.setText(next);
    }

    private void cycleGps(TextView label) {
        String current = prefs.getString("gps_sensitivity", "High Accuracy");
        String next = "High Accuracy".equals(current) ? "Balanced" : "High Accuracy";
        prefs.edit().putString("gps_sensitivity", next).apply();
        label.setText(next);
    }

    private void logout() {
        AuthManager.getInstance(this).logout();
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
