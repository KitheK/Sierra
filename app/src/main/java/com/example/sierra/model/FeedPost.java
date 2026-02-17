package com.example.sierra.model;

public class FeedPost {
    public String userName;
    public String timeAgo;
    public String trailName;
    public double distanceMiles;
    public int elevationFt;
    public String duration;
    public int likes;
    public int comments;
    public int shares;

    public FeedPost(String userName, String timeAgo, String trailName,
                    double distanceMiles, int elevationFt, String duration,
                    int likes, int comments, int shares) {
        this.userName = userName;
        this.timeAgo = timeAgo;
        this.trailName = trailName;
        this.distanceMiles = distanceMiles;
        this.elevationFt = elevationFt;
        this.duration = duration;
        this.likes = likes;
        this.comments = comments;
        this.shares = shares;
    }
}
