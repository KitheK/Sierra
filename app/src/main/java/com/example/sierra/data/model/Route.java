package com.example.sierra.data.model;

public class Route {
    private String id;
    private String name;
    private String location;
    private double distance;
    private String difficulty;

    public Route(String id, String name, String location, double distance, String difficulty) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.distance = distance;
        this.difficulty = difficulty;
    }

    public String getName() { return name; }
    public String getLocation() { return location; }
    public double getDistance() { return distance; }
    public String getDifficulty() { return difficulty; }
}
