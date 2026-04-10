package com.example.sierra.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scrapbook_entries")
public class ScrapbookEntryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String userId;
    public String title;
    public String note;
    public String imageUri;
    public Long routeId;
    public Long activityId;
    public long createdAt;

    public ScrapbookEntryEntity() {
        createdAt = System.currentTimeMillis();
    }
}
