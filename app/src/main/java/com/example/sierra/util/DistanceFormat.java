package com.example.sierra.util;

import java.util.Locale;

/** Formats route distances for display in metric units. */
public final class DistanceFormat {

    private DistanceFormat() {}

    public static String formatKm(double meters) {
        if (meters < 0) {
            meters = 0;
        }
        double km = meters / 1000.0;
        if (km < 100) {
            return String.format(Locale.US, "%.1f km", km);
        }
        return String.format(Locale.US, "%.0f km", km);
    }
}
