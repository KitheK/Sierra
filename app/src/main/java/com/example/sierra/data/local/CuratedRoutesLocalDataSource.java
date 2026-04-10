package com.example.sierra.data.local;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import com.example.sierra.R;
import com.example.sierra.data.model.CuratedRoute;
import com.example.sierra.util.LatLng;
import com.mapbox.geojson.Point;
import com.mapbox.maps.CoordinateBounds;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CuratedRoutesLocalDataSource {

    private static final String TAG = "CuratedRoutesLocal";
    private final Context appContext;

    public CuratedRoutesLocalDataSource(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public List<CuratedRoute> getCuratedRoutes() {
        try {
            String json = readRawJson(R.raw.curated_routes);
            return parseCuratedRoutes(json);
        } catch (Exception e) {
            Log.e(TAG, "Failed to load curated routes", e);
            return new ArrayList<>();
        }
    }

    private String readRawJson(int rawResId) throws Exception {
        Resources resources = appContext.getResources();
        InputStream inputStream = resources.openRawResource(rawResId);
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private List<CuratedRoute> parseCuratedRoutes(String json) throws Exception {
        List<CuratedRoute> routes = new ArrayList<>();
        JSONArray routeArray = new JSONArray(json);

        for (int i = 0; i < routeArray.length(); i++) {
            JSONObject item = routeArray.getJSONObject(i);
            String id = item.optString("id", "");
            String name = item.optString("name", "Untitled Route");
            String description = item.optString("description", "");
            double distanceMeters = item.optDouble("distanceMeters", 0.0);
            int estimatedMinutes = item.optInt("estimatedTimeMinutes", 0);
            String difficulty = item.optString("difficulty", "Moderate");
            String activityType = item.optString("activityType", "Walking");
            List<LatLng> geometry = parseGeometry(item.optJSONArray("geometry"));
            
            if (id.isEmpty() || geometry.size() < 2) {
                Log.w(TAG, "Skipping invalid curated route at index " + i);
                continue;
            }

            Point destination = deriveDestination(geometry);
            CoordinateBounds bounds = calculateBounds(geometry);

            CuratedRoute route = new CuratedRoute(
                    id,
                    name,
                    description,
                    distanceMeters,
                    estimatedMinutes,
                    difficulty,
                    activityType,
                    geometry,
                    destination
            );
            route.setBounds(bounds);
            routes.add(route);
        }

        return routes;
    }

    private List<LatLng> parseGeometry(JSONArray geometryArray) {
        List<LatLng> points = new ArrayList<>();
        if (geometryArray == null) {
            return points;
        }

        for (int i = 0; i < geometryArray.length(); i++) {
            JSONArray coordinate = geometryArray.optJSONArray(i);
            if (coordinate == null || coordinate.length() < 2) {
                continue;
            }

            double lng = coordinate.optDouble(0, Double.NaN);
            double lat = coordinate.optDouble(1, Double.NaN);
            if (Double.isNaN(lat) || Double.isNaN(lng)) {
                continue;
            }
            points.add(new LatLng(lat, lng));
        }
        return points;
    }

    private Point deriveDestination(List<LatLng> geometry) {
        if (geometry == null || geometry.isEmpty()) {
            return null;
        }
        LatLng last = geometry.get(geometry.size() - 1);
        return Point.fromLngLat(last.longitude, last.latitude);
    }

    private CoordinateBounds calculateBounds(List<LatLng> geometry) {
        if (geometry == null || geometry.isEmpty()) return null;
        
        double minLat = 90, maxLat = -90, minLng = 180, maxLng = -180;
        for (LatLng p : geometry) {
            if (p.latitude < minLat) minLat = p.latitude;
            if (p.latitude > maxLat) maxLat = p.latitude;
            if (p.longitude < minLng) minLng = p.longitude;
            if (p.longitude > maxLng) maxLng = p.longitude;
        }
        
        return new CoordinateBounds(
                Point.fromLngLat(minLng, minLat),
                Point.fromLngLat(maxLng, maxLat)
        );
    }
}
