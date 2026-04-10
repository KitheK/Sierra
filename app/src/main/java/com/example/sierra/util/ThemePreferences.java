package com.example.sierra.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Persists appearance (light / dark / system) and applies {@link AppCompatDelegate} night mode.
 */
public final class ThemePreferences {

    public static final String PREFS_NAME = "sierra_settings";
    public static final String KEY_THEME_MODE = "theme_mode";
    /** Legacy boolean; migrated once to {@link #KEY_THEME_MODE}. */
    private static final String KEY_LEGACY_DARK = "dark_mode";

    public static final String MODE_LIGHT = "light";
    public static final String MODE_DARK = "dark";
    public static final String MODE_SYSTEM = "system";

    private ThemePreferences() {}

    public static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Call from {@link android.app.Application#onCreate()} before any activity. */
    public static void applyPersistedTheme(Context context) {
        SharedPreferences p = prefs(context);
        migrateLegacyIfNeeded(p);
        applyNightMode(p.getString(KEY_THEME_MODE, MODE_LIGHT));
    }

    public static void migrateLegacyIfNeeded(SharedPreferences p) {
        if (p.contains(KEY_THEME_MODE)) {
            return;
        }
        boolean legacyDark = p.getBoolean(KEY_LEGACY_DARK, false);
        p.edit().putString(KEY_THEME_MODE, legacyDark ? MODE_DARK : MODE_LIGHT).apply();
    }

    public static void applyNightMode(String mode) {
        int nightMode;
        if (MODE_DARK.equals(mode)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_YES;
        } else if (MODE_SYSTEM.equals(mode)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        } else {
            nightMode = AppCompatDelegate.MODE_NIGHT_NO;
        }
        AppCompatDelegate.setDefaultNightMode(nightMode);
    }

    public static String getThemeMode(Context context) {
        SharedPreferences p = prefs(context);
        migrateLegacyIfNeeded(p);
        return p.getString(KEY_THEME_MODE, MODE_LIGHT);
    }

    /** Whether the UI is currently in night mode (explicit dark or system dark). */
    public static boolean isEffectiveDarkMode(Context context) {
        SharedPreferences p = prefs(context);
        migrateLegacyIfNeeded(p);
        String mode = p.getString(KEY_THEME_MODE, MODE_LIGHT);
        if (MODE_DARK.equals(mode)) {
            return true;
        }
        if (MODE_LIGHT.equals(mode)) {
            return false;
        }
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }
}
