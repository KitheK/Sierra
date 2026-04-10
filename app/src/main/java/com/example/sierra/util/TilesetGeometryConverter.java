package com.example.sierra.util;

import androidx.annotation.Nullable;

import com.example.sierra.data.converter.Converters;
import com.google.gson.Gson;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.MultiLineString;
import com.mapbox.geojson.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts Tilequery LineString / MultiLineString GeoJSON into the same JSON array format
 * used by {@link com.example.sierra.data.converter.Converters} for {@code RouteEntity.polylineJson}
 * ([lat, lng] pairs).
 */
public final class TilesetGeometryConverter {

    private static final Gson GSON = new Gson();

    private TilesetGeometryConverter() {}

    @Nullable
    public static String toPolylineJson(@Nullable String geometryGeoJson) {
        if (geometryGeoJson == null || geometryGeoJson.isEmpty()) {
            return "[]";
        }
        List<double[]> coords = new ArrayList<>();
        try {
            LineString ls = LineString.fromJson(geometryGeoJson);
            appendPoints(coords, ls.coordinates());
            return coords.isEmpty() ? "[]" : GSON.toJson(coords);
        } catch (Exception ignored) { }
        try {
            MultiLineString mls = MultiLineString.fromJson(geometryGeoJson);
            List<List<Point>> lines = mls.coordinates();
            if (lines != null) {
                for (List<Point> segment : lines) {
                    appendPoints(coords, segment);
                }
            }
            return coords.isEmpty() ? "[]" : GSON.toJson(coords);
        } catch (Exception ignored) { }
        return "[]";
    }

    private static void appendPoints(List<double[]> coords, @Nullable List<Point> points) {
        if (points == null) return;
        for (Point p : points) {
            if (p != null) {
                coords.add(new double[]{p.latitude(), p.longitude()});
            }
        }
    }

    public static void startLatLng(@Nullable String geometryGeoJson, double[] outLatLng) {
        if (outLatLng == null || outLatLng.length < 2) return;
        outLatLng[0] = 0;
        outLatLng[1] = 0;
        if (geometryGeoJson == null || geometryGeoJson.isEmpty()) return;
        try {
            LineString ls = LineString.fromJson(geometryGeoJson);
            List<Point> pts = ls.coordinates();
            if (pts != null && !pts.isEmpty() && pts.get(0) != null) {
                Point p = pts.get(0);
                outLatLng[0] = p.latitude();
                outLatLng[1] = p.longitude();
            }
        } catch (Exception ignored) { }
        try {
            MultiLineString mls = MultiLineString.fromJson(geometryGeoJson);
            List<List<Point>> lines = mls.coordinates();
            if (lines != null) {
                for (List<Point> segment : lines) {
                    if (segment != null && !segment.isEmpty() && segment.get(0) != null) {
                        Point p = segment.get(0);
                        outLatLng[0] = p.latitude();
                        outLatLng[1] = p.longitude();
                        return;
                    }
                }
            }
        } catch (Exception ignored) { }
    }

    /**
     * Builds a LineString geometry JSON from {@link Converters} polyline JSON ([lat,lng] pairs),
     * for reuse with tileset-style APIs (e.g. saving a curated route from details).
     */
    @Nullable
    public static String polylineJsonToLineStringGeoJson(@Nullable String polylineJson) {
        if (polylineJson == null || polylineJson.isEmpty()) {
            return null;
        }
        List<LatLng> pts = Converters.toLatLngList(polylineJson);
        if (pts.size() < 2) {
            return null;
        }
        List<Point> mapboxPts = new ArrayList<>();
        for (LatLng p : pts) {
            mapboxPts.add(Point.fromLngLat(p.longitude, p.latitude));
        }
        return LineString.fromLngLats(mapboxPts).toJson();
    }
}
