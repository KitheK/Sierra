package com.example.sierra;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.ActivityRepository;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.util.LatLng;
import com.example.sierra.util.LocationHelper;
import com.example.sierra.util.MapboxHelper;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.mapbox.maps.MapView;
import java.util.ArrayList;
import java.util.List;

public class CreateRouteActivity extends AppCompatActivity {

    public static final String EXTRA_RECORDED_PATH = "recorded_path_json";
    public static final String EXTRA_DURATION_MS = "duration_ms";
    public static final String EXTRA_DISTANCE_M = "distance_m";
    public static final String EXTRA_ACTIVITY_TYPE = "activity_type";
    public static final String EXTRA_ACTIVITY_ID = "activity_id";

    private MapView mapView;
    private MapboxHelper mapHelper;
    private final List<LatLng> routePath = new ArrayList<>();
    private final List<LatLng> pinWaypoints = new ArrayList<>();
    private RouteRepository routeRepository;
    private ActivityRepository activityRepository;
    private String selectedDifficulty = "Moderate";
    private EditText etRouteName;
    private EditText etDescription;
    private boolean isFromRecording = false;
    private boolean pinModeEnabled = false;
    private long activityId = -1;
    private long durationMs = 0;
    private double distanceM = 0;
    private String activityType = "Run";

    private static final String ROUTE_LINE_ID = "route";
    private static final String PIN_MARKERS_ID = "pins";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_route);

        routeRepository = new RouteRepository(getApplication());
        activityRepository = new ActivityRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        parseIntentExtras();

        if (isFromRecording) {
            toolbar.setTitle("Publish Route");
        }

        setupMap();
        setupBottomSheet();
        setupLocationCenter();
    }

    private void parseIntentExtras() {
        String pathJson = getIntent().getStringExtra(EXTRA_RECORDED_PATH);
        if (pathJson != null && !pathJson.isEmpty()) {
            isFromRecording = true;
            routePath.addAll(Converters.toLatLngList(pathJson));
            durationMs = getIntent().getLongExtra(EXTRA_DURATION_MS, 0);
            distanceM = getIntent().getDoubleExtra(EXTRA_DISTANCE_M, 0);
            activityType = getIntent().getStringExtra(EXTRA_ACTIVITY_TYPE);
            activityId = getIntent().getLongExtra(EXTRA_ACTIVITY_ID, -1);
            if (activityType == null) activityType = "Run";
        }
    }

    private void setupMap() {
        mapView = findViewById(R.id.map_view);
        mapHelper = new MapboxHelper(mapView);

        double initLat = 47.6062, initLng = -122.3321;
        if (!routePath.isEmpty()) {
            initLat = routePath.get(0).latitude;
            initLng = routePath.get(0).longitude;
        }

        mapHelper.initialize(initLat, initLng, 15.0, () -> {
            mapHelper.addLineSourceAndLayer(ROUTE_LINE_ID, "#2C5926", 8.0);
            mapHelper.addCircleSourceAndLayer(PIN_MARKERS_ID, "#2C5926", 8.0);

            if (isFromRecording && routePath.size() >= 2) {
                mapHelper.updateLineData(ROUTE_LINE_ID, routePath);
                mapHelper.zoomToFitPoints(routePath);
                updateStatsDisplay();
            }
        });

        ImageButton btnAddWaypoint = findViewById(R.id.btn_add_waypoint);
        btnAddWaypoint.setOnClickListener(v -> {
            pinModeEnabled = !pinModeEnabled;
            if (pinModeEnabled) {
                Toast.makeText(this, "Tap map to add pins", Toast.LENGTH_SHORT).show();
                btnAddWaypoint.setColorFilter(getResources().getColor(R.color.white));
                btnAddWaypoint.setBackgroundColor(getResources().getColor(R.color.primary));
            } else {
                btnAddWaypoint.setColorFilter(getResources().getColor(R.color.primary));
                btnAddWaypoint.setBackgroundResource(android.R.attr.selectableItemBackground);
            }
        });

        mapHelper.setOnMapClickListener(point -> {
            if (isFromRecording) {
                if (pinModeEnabled) {
                    addPin(point);
                }
            } else {
                addRoutePoint(point);
            }
        });

        findViewById(R.id.btn_undo).setOnClickListener(v -> {
            if (isFromRecording) {
                removeLastPin();
            } else {
                removeLastRoutePoint();
            }
        });
    }

    private void setupBottomSheet() {
        View bottomSheet = findViewById(R.id.bottom_sheet);
        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);

        etRouteName = bottomSheet.findViewById(R.id.et_route_name);
        etDescription = bottomSheet.findViewById(R.id.et_description);

        if (isFromRecording) {
            String defaultName = activityType + " on " +
                    new java.text.SimpleDateFormat("MMM dd, yyyy").format(new java.util.Date());
            etRouteName.setText(defaultName);
        }

        MaterialButton btnEasy = bottomSheet.findViewById(R.id.btn_easy);
        MaterialButton btnModerate = bottomSheet.findViewById(R.id.btn_moderate);
        MaterialButton btnHard = bottomSheet.findViewById(R.id.btn_hard);

        btnEasy.setOnClickListener(v -> selectedDifficulty = "Easy");
        btnModerate.setOnClickListener(v -> selectedDifficulty = "Moderate");
        btnHard.setOnClickListener(v -> selectedDifficulty = "Hard");

        bottomSheet.findViewById(R.id.btn_save_draft).setOnClickListener(v -> saveRoute(true));
        bottomSheet.findViewById(R.id.btn_publish).setOnClickListener(v -> saveRoute(false));
    }

    private void setupLocationCenter() {
        findViewById(R.id.fab_my_location).setOnClickListener(v -> {
            if (LocationHelper.hasLocationPermission(this)) {
                LocationHelper helper = new LocationHelper(this);
                helper.getLastKnownLocation(new LocationHelper.LocationListener() {
                    @Override
                    public void onLocationReceived(LatLng point) {
                        mapHelper.animateTo(point);
                    }

                    @Override
                    public void onLocationError(String error) {
                        mapHelper.animateTo(new LatLng(47.6062, -122.3321));
                    }
                });
            }
        });
    }

    private void addPin(LatLng point) {
        pinWaypoints.add(point);
        mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
    }

    private void removeLastPin() {
        if (pinWaypoints.isEmpty()) return;
        pinWaypoints.remove(pinWaypoints.size() - 1);
        mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
    }

    private void addRoutePoint(LatLng point) {
        routePath.add(point);
        updateRouteDisplay();
    }

    private void removeLastRoutePoint() {
        if (routePath.isEmpty()) return;
        routePath.remove(routePath.size() - 1);
        updateRouteDisplay();
    }

    private void updateRouteDisplay() {
        mapHelper.updateLineData(ROUTE_LINE_ID, routePath);
        mapHelper.updateMarkers(PIN_MARKERS_ID, routePath);
        updateStatsDisplay();
    }

    private void updateStatsDisplay() {
        double totalDistance = isFromRecording ? distanceM : calculateTotalDistance();

        TextView tvDistance = findViewById(R.id.tv_distance);
        tvDistance.setText(String.format("%.1f km", totalDistance / 1000.0));

        int estMinutes;
        if (isFromRecording && durationMs > 0) {
            estMinutes = (int) (durationMs / 60000);
        } else {
            estMinutes = (int) (totalDistance / 1000.0 * 12);
        }
        TextView tvEstTime = findViewById(R.id.tv_est_time);
        tvEstTime.setText(estMinutes + " min");
    }

    private double calculateTotalDistance() {
        double total = 0;
        for (int i = 1; i < routePath.size(); i++) {
            total += routePath.get(i - 1).distanceTo(routePath.get(i));
        }
        return total;
    }

    private void saveRoute(boolean isDraft) {
        if (routePath.size() < 2) {
            Toast.makeText(this, "Add at least 2 points to create a route", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etRouteName.getText().toString().trim();
        if (name.isEmpty()) {
            name = "Untitled Route";
        }

        String description = etDescription.getText().toString().trim();

        RouteEntity route = new RouteEntity();
        route.name = name;
        route.description = description;
        route.difficulty = selectedDifficulty;
        route.activityType = activityType;
        route.polylineJson = Converters.fromLatLngList(routePath);
        route.isDraft = isDraft;
        route.isPublished = !isDraft;

        if (isFromRecording) {
            route.distanceMeters = distanceM;
            route.estimatedTimeMinutes = (int) (durationMs / 60000);
        } else {
            route.distanceMeters = calculateTotalDistance();
            route.estimatedTimeMinutes = (int) (route.distanceMeters / 1000.0 * 12);
        }

        if (!routePath.isEmpty()) {
            route.startLat = routePath.get(0).latitude;
            route.startLng = routePath.get(0).longitude;
        }

        if (!pinWaypoints.isEmpty()) {
            route.waypointsJson = Converters.fromLatLngList(pinWaypoints);
        }

        routeRepository.insert(route, routeId -> {
            if (isFromRecording && activityId > 0) {
                linkActivityToRoute(activityId, routeId);
            }
            runOnUiThread(() -> {
                String msg = isDraft ? "Route saved as draft" : "Route published!";
                Toast.makeText(CreateRouteActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void linkActivityToRoute(long activityId, long routeId) {
        activityRepository.getActivityById(activityId).observe(this, activity -> {
            if (activity != null) {
                activity.routeId = routeId;
                activityRepository.update(activity);
            }
        });
    }
}
