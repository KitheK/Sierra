package com.example.sierra.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "routes")
public class Route {
    @PrimaryKey
    @NonNull
    private String id;
    private String name;
    private String location;
    private double distance;
    private String difficulty;

    public Route(@NonNull String id, String name, String location, double distance, String difficulty) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.distance = distance;
        this.difficulty = difficulty;
    }

    @NonNull
    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public double getDistance() { return distance; }
    public String getDifficulty() { return difficulty; }
}
