package com.example.sierra.util;

import androidx.annotation.Nullable;

import java.util.Locale;

/** Formats elevation gain (stored in meters) for UI. */
public final class ElevationFormat {

    private ElevationFormat() {}

    /** Featured card / list: "—" when unknown, else "N m gain". */
    public static String formatGainLabel(@Nullable Double meters) {
        if (meters == null || meters <= 0) {
            return "—";
        }
        if (meters < 10) {
            return String.format(Locale.US, "%.1f m gain", meters);
        }
        return String.format(Locale.US, "%.0f m gain", meters);
    }

    /** Route detail stat row: always shows meters (0 m when none). */
    public static String formatStatMeters(double meters) {
        if (meters <= 0 || Double.isNaN(meters)) {
            return "0 m";
        }
        if (meters < 10) {
            return String.format(Locale.US, "%.1f m", meters);
        }
        return String.format(Locale.US, "%.0f m", meters);
    }
}
