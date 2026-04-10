package com.example.sierra.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "community_posts")
public class CommunityPostEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String userId;
    public String userName;
    public String trailName;
    public String distance;
    public String elevation;
    public String duration;
    public String imageUri;
    public long createdAt;
    public int likes;
    public int comments;
    public int shares;

    public CommunityPostEntity() {
        createdAt = System.currentTimeMillis();
    }
}
