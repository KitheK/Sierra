package com.example.sierra.model;

import androidx.annotation.Nullable;

/**
 * A route segment surfaced from Mapbox tilesets (Tilequery) for Discovery UI.
 */
public class TilesetRouteItem {
    public final String id;
    public final String name;
    public final String description;
    public final double distanceMeters;
    public final int estimatedMinutes;
    public final String difficulty;
    public final String activityType;
    public final float rating;
    /** LineString / MultiLineString GeoJSON for card previews. */
    @Nullable public final String geometryGeoJson;
    /** Elevation gain in meters when known (e.g. from enriched GeoJSON). */
    @Nullable public final Double elevationGainMeters;

    public TilesetRouteItem(
            String id,
            String name,
            String description,
            double distanceMeters,
            int estimatedMinutes,
            String difficulty,
            String activityType,
            float rating,
            @Nullable String geometryGeoJson,
            @Nullable Double elevationGainMeters
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.distanceMeters = distanceMeters;
        this.estimatedMinutes = estimatedMinutes;
        this.difficulty = difficulty;
        this.activityType = activityType;
        this.rating = rating;
        this.geometryGeoJson = geometryGeoJson;
        this.elevationGainMeters = elevationGainMeters;
    }
}
