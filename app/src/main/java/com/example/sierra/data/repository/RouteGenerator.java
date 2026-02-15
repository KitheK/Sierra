package com.example.sierra.data.repository;

import com.google.android.gms.maps.model.LatLng;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RouteGenerator {

    /**
     * Simulates generating a route based on a city center and dummy POIs.
     */
    public static List<LatLng> generateSimulatedRoute(LatLng center) {
        List<LatLng> points = new ArrayList<>();
        Random random = new Random();

        // Number of legs in the route
        int legs = 5 + random.nextInt(4);
        double currentLat = center.latitude;
        double currentLng = center.longitude;

        points.add(new LatLng(currentLat, currentLng));

        for (int i = 0; i < legs; i++) {
            // Random offset between 0.001 and 0.005 degrees (approx 100m to 500m)
            double latOffset = (random.nextDouble() - 0.5) * 0.01;
            double lngOffset = (random.nextDouble() - 0.5) * 0.01;

            currentLat += latOffset;
            currentLng += lngOffset;
            points.add(new LatLng(currentLat, currentLng));
        }

        // Close the loop by returning to center
        points.add(center);

        return points;
    }

    /**
     * Placeholder for city-based POI generation.
     */
    public static List<LatLng> generateFromCityPOI(String city) {
        // Mock POIs for Seattle
        if ("Seattle".equalsIgnoreCase(city)) {
            List<LatLng> seattleRoute = new ArrayList<>();
            seattleRoute.add(new LatLng(47.6062, -122.3321)); // Center
            seattleRoute.add(new LatLng(47.6097, -122.3331)); // POI 1
            seattleRoute.add(new LatLng(47.6131, -122.3456)); // POI 2
            seattleRoute.add(new LatLng(47.6062, -122.3321)); // Back
            return seattleRoute;
        }
        return new ArrayList<>();
    }
}
