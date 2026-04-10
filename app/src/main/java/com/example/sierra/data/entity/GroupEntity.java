package com.example.sierra.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "groups")
public class GroupEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String name;
    public String description;
    public String ownerUserId;
    public int memberCount;
    public long createdAt;

    public GroupEntity() {
        createdAt = System.currentTimeMillis();
        memberCount = 1;
    }
}
