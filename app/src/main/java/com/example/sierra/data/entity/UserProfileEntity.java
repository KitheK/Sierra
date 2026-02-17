package com.example.sierra.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class UserProfileEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public String bio;
    public String location;
    public String avatarPath;
    public int totalRoutes;
    public double totalDistanceKm;
    public double totalElevationKm;
    public long memberSince;
    public String interests;

    public UserProfileEntity() {
        this.memberSince = System.currentTimeMillis();
        this.totalRoutes = 0;
        this.totalDistanceKm = 0;
        this.totalElevationKm = 0;
    }
}
