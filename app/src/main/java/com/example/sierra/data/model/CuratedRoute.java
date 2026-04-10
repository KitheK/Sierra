package com.example.sierra.data.model;

import com.example.sierra.util.LatLng;
import com.mapbox.geojson.Point;
import com.mapbox.maps.CoordinateBounds;

import java.util.Collections;
import java.util.List;

public class CuratedRoute {
    private final String id;
    private final String name;
    private final String description;
    private final double distanceMeters;
    private final int estimatedTimeMinutes;
    private final String difficulty;
    private final String activityType;
    private final List<LatLng> geometry;
    private Point destination;
    private CoordinateBounds bounds;

    public CuratedRoute(
            String id,
            String name,
            String description,
            double distanceMeters,
            int estimatedTimeMinutes,
            String difficulty,
            String activityType,
            List<LatLng> geometry,
            Point destination
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.distanceMeters = distanceMeters;
        this.estimatedTimeMinutes = estimatedTimeMinutes;
        this.difficulty = difficulty;
        this.activityType = activityType;
        this.geometry = geometry == null ? Collections.emptyList() : geometry;
        this.destination = destination;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getDistanceMeters() {
        return distanceMeters;
    }

    public int getEstimatedTimeMinutes() {
        return estimatedTimeMinutes;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getActivityType() {
        return activityType;
    }

    public List<LatLng> getGeometry() {
        return geometry;
    }

    public Point getDestination() {
        return destination;
    }

    public void setDestination(Point destination) {
        this.destination = destination;
    }

    public CoordinateBounds getBounds() {
        return bounds;
    }

    public void setBounds(CoordinateBounds bounds) {
        this.bounds = bounds;
    }

    public boolean hasValidGeometry() {
        return geometry != null && geometry.size() >= 2;
    }

    /**
     * Efficiently calculates distance from user to the start of this route.
     * Used for sorting routes by proximity.
     */
    public double distanceTo(Point userLocation) {
        if (userLocation == null || geometry == null || geometry.isEmpty()) {
            return Double.MAX_VALUE;
        }

        LatLng startPoint = geometry.get(0);
        return haversineMeters(
                userLocation.latitude(),
                userLocation.longitude(),
                startPoint.latitude,
                startPoint.longitude
        );
    }

    private double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusMeters = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return earthRadiusMeters * c;
    }
}
