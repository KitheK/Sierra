package com.example.sierra.util;

import com.mapbox.geojson.Point;

public class LatLng {
    public final double latitude;
    public final double longitude;

    public LatLng(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Point toPoint() {
        return Point.fromLngLat(longitude, latitude);
    }

    public static LatLng fromPoint(Point point) {
        return new LatLng(point.latitude(), point.longitude());
    }

    public double distanceTo(LatLng other) {
        double earthRadius = 6371000;
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLng = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude)) *
                   Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LatLng latLng = (LatLng) o;
        return Double.compare(latLng.latitude, latitude) == 0 &&
               Double.compare(latLng.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        long temp = Double.doubleToLongBits(latitude);
        int result = (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(longitude);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        return result;
    }
}
