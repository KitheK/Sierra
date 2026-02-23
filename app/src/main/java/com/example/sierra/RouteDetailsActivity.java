package com.example.sierra;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.util.LatLng;
import com.example.sierra.util.MapboxHelper;
import com.mapbox.maps.MapView;

import java.util.ArrayList;
import java.util.List;

public class RouteDetailsActivity extends AppCompatActivity {

    private MapView mapView;
    private MapboxHelper mapHelper;
    private RouteRepository routeRepository;
    private RouteEntity currentRoute;
    private final List<LatLng> pinWaypoints = new ArrayList<>();
    private boolean pinModeEnabled = false;

    private static final String ROUTE_LINE_ID = "route";
    private static final String PIN_MARKERS_ID = "pins";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_details);

        routeRepository = new RouteRepository(getApplication());

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        mapView = findViewById(R.id.map_view);
        mapHelper = new MapboxHelper(mapView);
        mapHelper.initialize(47.9, -123.5, 14.0, () -> {
            mapHelper.addLineSourceAndLayer(ROUTE_LINE_ID, "#2C5926", 8.0);
            mapHelper.addCircleSourceAndLayer(PIN_MARKERS_ID, "#E65100", 10.0);

            long routeId = getIntent().getLongExtra("route_id", -1);
            if (routeId != -1) {
                loadRoute(routeId);
            }
        });

        setupPinControls();

        long routeId = getIntent().getLongExtra("route_id", -1);
        findViewById(R.id.btn_start).setOnClickListener(v -> {
            Intent intent = new Intent(this, RecordingActivity.class);
            intent.putExtra("route_id", routeId);
            startActivity(intent);
        });
    }

    private void setupPinControls() {
        ImageButton btnAddPin = findViewById(R.id.btn_add_pin);
        ImageButton btnUndoPin = findViewById(R.id.btn_undo_pin);

        btnAddPin.setOnClickListener(v -> {
            pinModeEnabled = !pinModeEnabled;
            if (pinModeEnabled) {
                Toast.makeText(this, "Tap the map to drop a pin", Toast.LENGTH_SHORT).show();
                btnAddPin.setColorFilter(getResources().getColor(R.color.white));
                btnAddPin.setBackgroundColor(getResources().getColor(R.color.primary));
            } else {
                btnAddPin.setColorFilter(getResources().getColor(R.color.primary));
                btnAddPin.setBackgroundResource(android.R.attr.selectableItemBackground);
            }
        });

        btnUndoPin.setOnClickListener(v -> {
            if (pinWaypoints.isEmpty()) {
                Toast.makeText(this, "No pins to remove", Toast.LENGTH_SHORT).show();
                return;
            }
            pinWaypoints.remove(pinWaypoints.size() - 1);
            mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
            savePinsToRoute();
        });

        mapHelper.setOnMapClickListener(point -> {
            if (pinModeEnabled) {
                pinWaypoints.add(point);
                mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
                savePinsToRoute();
            }
        });
    }

    private void savePinsToRoute() {
        if (currentRoute == null) return;

        if (pinWaypoints.isEmpty()) {
            currentRoute.waypointsJson = null;
        } else {
            currentRoute.waypointsJson = Converters.fromLatLngList(pinWaypoints);
        }
        routeRepository.update(currentRoute);
    }

    private void loadRoute(long routeId) {
        routeRepository.getRouteById(routeId).observe(this, route -> {
            if (route != null) {
                currentRoute = route;
                displayRoute(route);
            }
        });
    }

    private void displayRoute(RouteEntity route) {
        TextView tvName = findViewById(R.id.tv_route_name);
        TextView tvDifficulty = findViewById(R.id.tv_difficulty);
        TextView tvLocation = findViewById(R.id.tv_location);
        TextView tvDescription = findViewById(R.id.tv_description);
        TextView tvRating = findViewById(R.id.tv_rating);
        TextView tvRatingCount = findViewById(R.id.tv_rating_count);
        TextView tvStatDistance = findViewById(R.id.tv_stat_distance);
        TextView tvStatElevation = findViewById(R.id.tv_stat_elevation);
        TextView tvStatTime = findViewById(R.id.tv_stat_time);
        TextView tvActivityType = findViewById(R.id.tv_activity_type);
        ImageView ivActivityIcon = findViewById(R.id.iv_activity_icon);
        LinearLayout creatorRow = findViewById(R.id.creator_row);
        TextView tvCreator = findViewById(R.id.tv_creator);

        tvName.setText(route.name != null ? route.name : "Untitled Route");
        tvDifficulty.setText(route.difficulty != null ? route.difficulty.toUpperCase() : "MODERATE");
        tvLocation.setText(route.locationName != null ? route.locationName : "Unknown Location");
        tvRating.setText(String.format("%.1f", route.rating));
        tvRatingCount.setText("(" + route.ratingCount + ")");

        double miles = route.distanceMeters / 1609.34;
        tvStatDistance.setText(String.format("%.1f mi", miles));
        tvStatElevation.setText(String.format("%.0f ft", route.elevationGainMeters * 3.281));

        int hours = route.estimatedTimeMinutes / 60;
        int mins = route.estimatedTimeMinutes % 60;
        if (hours > 0) {
            tvStatTime.setText(String.format("%dh %dm", hours, mins));
        } else {
            tvStatTime.setText(String.format("%dm", mins));
        }

        String type = route.activityType != null ? route.activityType : "Hiking";
        tvActivityType.setText(type);
        switch (type.toLowerCase()) {
            case "cycling":
                ivActivityIcon.setImageResource(R.drawable.ic_bike);
                break;
            case "running":
                ivActivityIcon.setImageResource(R.drawable.ic_run);
                break;
            default:
                ivActivityIcon.setImageResource(R.drawable.ic_hiking);
                break;
        }

        if (route.creatorName != null && !route.creatorName.isEmpty()) {
            creatorRow.setVisibility(View.VISIBLE);
            tvCreator.setText("Created by " + route.creatorName);
        }

        if (route.description != null && !route.description.isEmpty()) {
            tvDescription.setText(route.description);
        } else {
            String desc = String.format("Experience this %.1f mi %s route. " +
                            "Generally considered a %s route, it takes an average of %s to complete.",
                    miles,
                    type.toLowerCase(),
                    route.difficulty != null ? route.difficulty.toLowerCase() : "moderate",
                    hours > 0 ? String.format("%dh %dm", hours, mins) : String.format("%d minutes", mins));
            tvDescription.setText(desc);
        }

        if (route.polylineJson != null) {
            List<LatLng> points = Converters.toLatLngList(route.polylineJson);
            if (!points.isEmpty()) {
                mapHelper.updateLineData(ROUTE_LINE_ID, points);

                if (points.size() > 1) {
                    mapHelper.zoomToFitPoints(points);
                } else {
                    mapHelper.animateTo(points.get(0));
                }
            }
        }

        if (route.waypointsJson != null && !route.waypointsJson.isEmpty()) {
            List<LatLng> pins = Converters.toLatLngList(route.waypointsJson);
            pinWaypoints.clear();
            pinWaypoints.addAll(pins);
            mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
        }
    }
}
