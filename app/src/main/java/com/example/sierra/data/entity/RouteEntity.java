package com.example.sierra.data.entity;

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

    public RouteEntity() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.rating = 0;
        this.ratingCount = 0;
        this.isDraft = true;
        this.isPublished = false;
    }
}
