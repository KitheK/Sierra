package com.example.sierra.data.entity;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "routes")
public class RouteEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public String description;
    public String difficulty;
    public String activityType;
    public double distanceMeters;
    public int estimatedTimeMinutes;
    public double elevationGainMeters;
    public String polylineJson;
    public String waypointsJson;
    public double startLat;
    public double startLng;
    public String locationName;
    public float rating;
    public int ratingCount;
    public long createdAt;
    public long updatedAt;
    public boolean isDraft;
    public boolean isPublished;
    public String creatorName;
    public String creatorUserId;
    /** When set, this row was saved from Discovery (Tilequery/curated) with this source id. */
    @Nullable
    public String discoverySourceId;
    /** User tapped ♥ on Discovery; shown under Profile → My Routes. */
    public boolean userSaved;
    /** JSON array of tag strings for route details / filters (see {@link com.example.sierra.data.converter.Converters#fromStringList}). */
    @Nullable
    public String tagsJson;

    public RouteEntity() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.rating = 0;
        this.ratingCount = 0;
        this.isDraft = true;
        this.isPublished = false;
        this.userSaved = false;
    }
}
