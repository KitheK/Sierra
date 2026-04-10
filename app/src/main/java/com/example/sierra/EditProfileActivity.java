package com.example.sierra;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sierra.data.entity.UserProfileEntity;
import com.example.sierra.data.repository.UserRepository;

public class EditProfileActivity extends AppCompatActivity {
    private UserRepository userRepository;
    private UserProfileEntity loadedProfile;
    private EditText etName;
    private EditText etLocation;
    private EditText etBio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        userRepository = new UserRepository(getApplication());
        etName = findViewById(R.id.et_profile_name);
        etLocation = findViewById(R.id.et_profile_location);
        etBio = findViewById(R.id.et_profile_bio);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save_profile).setOnClickListener(v -> saveProfile());

        userRepository.getProfile().observe(this, profile -> {
            if (profile == null) return;
            loadedProfile = profile;
            etName.setText(profile.name);
            etLocation.setText(profile.location);
            etBio.setText(profile.bio);
        });
    }

    private void saveProfile() {
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }

        UserProfileEntity profileToSave = loadedProfile != null ? loadedProfile : new UserProfileEntity();
        profileToSave.name = name;
        profileToSave.location = valueOrFallback(etLocation.getText() == null ? "" : etLocation.getText().toString(), "Unknown Location");
        profileToSave.bio = valueOrFallback(etBio.getText() == null ? "" : etBio.getText().toString(), "Adventure seeker");
        if (loadedProfile == null) {
            userRepository.createOrUpdateProfile(profileToSave);
        } else {
            userRepository.updateProfile(profileToSave);
        }
        Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
        finish();
    }

    private String valueOrFallback(String value, String fallback) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }
}
