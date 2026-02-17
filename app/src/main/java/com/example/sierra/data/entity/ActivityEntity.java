package com.example.sierra.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "activities")
public class ActivityEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long routeId;
    public String activityType;
    public String name;
    public long durationMillis;
    public double distanceMeters;
    public double averagePaceMinPerKm;
    public double elevationGainMeters;
    public double maxSpeedMps;
    public double averageSpeedMps;
    public String pathJson;
    public long startTime;
    public long endTime;
    public double startLat;
    public double startLng;
    public String locationName;

    public ActivityEntity() {
        this.startTime = System.currentTimeMillis();
    }
}
