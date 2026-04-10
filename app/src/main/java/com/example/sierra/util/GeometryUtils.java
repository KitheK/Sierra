package com.example.sierra.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mapbox.geojson.Feature;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.MultiLineString;
import com.mapbox.geojson.Point;

/**
 * Haversine length for LineString / MultiLineString and small helpers for Tilequery features.
 */
public final class GeometryUtils {

    private static final double EARTH_RADIUS_M = 6371000.0;

    private GeometryUtils() {}

    public static double lineStringLengthMeters(LineString line) {
        if (line == null) return 0;
        return coordinatesLengthMeters(line.coordinates());
    }

    public static double multiLineStringLengthMeters(MultiLineString multi) {
        if (multi == null) return 0;
        double total = 0;
        for (java.util.List<Point> part : multi.coordinates()) {
            total += coordinatesLengthMeters(part);
        }
        return total;
    }

    public static double coordinatesLengthMeters(java.util.List<Point> coords) {
        if (coords == null || coords.size() < 2) return 0;
        double sum = 0;
        for (int i = 1; i < coords.size(); i++) {
            sum += haversineMeters(
                    coords.get(i - 1).latitude(), coords.get(i - 1).longitude(),
                    coords.get(i).latitude(), coords.get(i).longitude());
        }
        return sum;
    }

    /**
     * True when the polyline’s first and last vertices are within {@code epsilonMeters}
     * (closed loop / circuit). Requires at least three distinct vertices for a meaningful loop.
     */
    public static boolean isClosedCoordinateLoop(java.util.List<Point> coords, double epsilonMeters) {
        if (coords == null || coords.size() < 3) {
            return false;
        }
        Point a = coords.get(0);
        Point b = coords.get(coords.size() - 1);
        return haversineMeters(a.latitude(), a.longitude(), b.latitude(), b.longitude()) <= epsilonMeters;
    }

    public static double haversineMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_M * c;
    }

    /**
     * Mapbox Tilequery attaches distance (meters) under properties.tilequery.distance when present.
     */
    public static double extractTilequeryDistanceMeters(Feature feature) {
        if (feature == null) return Double.MAX_VALUE;
        try {
            JsonElement root = JsonParser.parseString(feature.toJson());
            if (!root.isJsonObject()) return Double.MAX_VALUE;
            JsonObject o = root.getAsJsonObject();
            if (!o.has("properties") || !o.get("properties").isJsonObject()) return Double.MAX_VALUE;
            JsonObject props = o.getAsJsonObject("properties");
            if (!props.has("tilequery") || !props.get("tilequery").isJsonObject()) return Double.MAX_VALUE;
            JsonObject tq = props.getAsJsonObject("tilequery");
            if (!tq.has("distance")) return Double.MAX_VALUE;
            return tq.get("distance").getAsDouble();
        } catch (Exception ignored) {
            return Double.MAX_VALUE;
        }
    }

    public static String extractRouteName(Feature feature, String fallbackId) {
        if (feature == null) return "Path " + fallbackId;
        try {
            JsonElement root = JsonParser.parseString(feature.toJson());
            if (!root.isJsonObject()) return "Path " + fallbackId;
            JsonObject o = root.getAsJsonObject();
            if (!o.has("properties") || !o.get("properties").isJsonObject()) return "Path " + fallbackId;
            JsonObject props = o.getAsJsonObject("properties");
            String[] keys = {"name", "Name", "ref", "route_name", "highway", "network"};
            for (String k : keys) {
                if (props.has(k) && !props.get(k).isJsonNull()) {
                    String v = props.get(k).getAsString();
                    if (v != null && !v.trim().isEmpty()) {
                        return v.trim();
                    }
                }
            }
        } catch (Exception ignored) {
            // fall through
        }
        return "Path " + fallbackId;
    }

    public static String extractDescription(Feature feature) {
        if (feature == null) return "";
        try {
            JsonElement root = JsonParser.parseString(feature.toJson());
            if (!root.isJsonObject()) return "";
            JsonObject props = root.getAsJsonObject().getAsJsonObject("properties");
            if (props == null) return "";
            for (String k : new String[]{"description", "Description", "type", "highway"}) {
                if (props.has(k) && !props.get(k).isJsonNull()) {
                    String v = props.get(k).getAsString();
                    if (v != null && !v.trim().isEmpty()) return v.trim();
                }
            }
        } catch (Exception ignored) {
        }
        return "Nearby network segment";
    }

    public static java.util.List<Point> circleRing(double centerLat, double centerLng,
                                                   double radiusMeters, int sides) {
        java.util.List<Point> ring = new java.util.ArrayList<>(sides + 1);
        for (int i = 0; i <= sides; i++) {
            double theta = 2 * Math.PI * i / sides;
            double dx = radiusMeters * Math.sin(theta);
            double dy = radiusMeters * Math.cos(theta);
            double deltaLat = dy / EARTH_RADIUS_M * (180 / Math.PI);
            double deltaLng = dx / (EARTH_RADIUS_M * Math.cos(Math.toRadians(centerLat))) * (180 / Math.PI);
            ring.add(Point.fromLngLat(centerLng + deltaLng, centerLat + deltaLat));
        }
        return ring;
    }
}
