package com.example.sierra.model;

public class ActivityScrapbookItem {
    public enum ItemType {
        COMMUNITY_POST,
        RECORDED_ACTIVITY
    }

    public ItemType type;
    public long timestamp;
    public String title;
    public String subtitle;
    public String detailLine;
    public String imageUri;

    public ActivityScrapbookItem(ItemType type, long timestamp, String title, String subtitle, String detailLine, String imageUri) {
        this.type = type;
        this.timestamp = timestamp;
        this.title = title;
        this.subtitle = subtitle;
        this.detailLine = detailLine;
        this.imageUri = imageUri;
    }
}
