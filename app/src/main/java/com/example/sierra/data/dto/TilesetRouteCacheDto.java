package com.example.sierra.data.dto;

import androidx.annotation.Nullable;

import com.example.sierra.model.TilesetRouteItem;

/**
 * Gson-friendly DTO for persisting discovery routes in Room.
 */
public class TilesetRouteCacheDto {
    public String id;
    public String name;
    public String description;
    public double distanceMeters;
    public int estimatedMinutes;
    public String difficulty;
    public String activityType;
    public float rating;
    @Nullable public String geometryGeoJson;
    @Nullable public Double elevationGainMeters;

    public static TilesetRouteCacheDto fromItem(TilesetRouteItem item) {
        TilesetRouteCacheDto d = new TilesetRouteCacheDto();
        d.id = item.id;
        d.name = item.name;
        d.description = item.description;
        d.distanceMeters = item.distanceMeters;
        d.estimatedMinutes = item.estimatedMinutes;
        d.difficulty = item.difficulty;
        d.activityType = item.activityType;
        d.rating = item.rating;
        d.geometryGeoJson = item.geometryGeoJson;
        d.elevationGainMeters = item.elevationGainMeters;
        return d;
    }

    public TilesetRouteItem toItem() {
        return new TilesetRouteItem(
                id,
                name,
                description,
                distanceMeters,
                estimatedMinutes,
                difficulty,
                activityType,
                rating,
                geometryGeoJson,
                elevationGainMeters
        );
    }
}
