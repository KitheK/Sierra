package com.example.sierra;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sierra.auth.AuthManager;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AuthManager authManager = AuthManager.getInstance(this);
        SharedPreferences prefs = getSharedPreferences("sierra_prefs", MODE_PRIVATE);
        boolean onboardingComplete = prefs.getBoolean("onboarding_complete", false);

        // If logged in and onboarding is done, go to Main directly
        if (authManager.isLoggedIn() && onboardingComplete) {
            navigateToMain();
            return;
        }

        // Otherwise, show the welcome screen
        setContentView(R.layout.activity_welcome);

        findViewById(R.id.btn_get_started).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra("sign_up", true);
            startActivity(intent);
        });

        findViewById(R.id.btn_login).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra("sign_up", false);
            startActivity(intent);
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
