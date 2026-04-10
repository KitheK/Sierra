package com.example.sierra;

import android.app.Application;

import com.example.sierra.util.ThemePreferences;

/**
 * Applies persisted appearance (light / dark / system) before any activity is shown.
 */
public class SierraApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemePreferences.applyPersistedTheme(this);
    }
}
