package com.example.sierra.model;

public class FeedPost {
    public String userName;
    public String timeAgo;
    public String trailName;
    public String distance;
    public String elevation;
    public String duration;
    public int likes;
    public int comments;
    public int shares;

    public FeedPost(String userName, String timeAgo, String trailName,
                    String distance, String elevation, String duration,
                    int likes, int comments, int shares) {
        this.userName = userName;
        this.timeAgo = timeAgo;
        this.trailName = trailName;
        this.distance = distance;
        this.elevation = elevation;
        this.duration = duration;
        this.likes = likes;
        this.comments = comments;
        this.shares = shares;
    }
}
