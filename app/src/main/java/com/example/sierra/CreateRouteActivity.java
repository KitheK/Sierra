package com.example.sierra;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.util.LocationHelper;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import java.util.ArrayList;
import java.util.List;

public class CreateRouteActivity extends AppCompatActivity {

    private MapView mapView;
    private final List<GeoPoint> waypoints = new ArrayList<>();
    private Polyline routeLine;
    private RouteRepository routeRepository;
    private String selectedDifficulty = "Moderate";
    private EditText etRouteName;
    private EditText etDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));

        setContentView(R.layout.activity_create_route);

        routeRepository = new RouteRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        setupMap();
        setupBottomSheet();
        setupLocationCenter();
    }

    private void setupMap() {
        mapView = findViewById(R.id.map_view);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(47.6062, -122.3321));

        routeLine = new Polyline();
        routeLine.getOutlinePaint().setColor(getResources().getColor(R.color.primary));
        routeLine.getOutlinePaint().setStrokeWidth(8f);
        mapView.getOverlayManager().add(routeLine);

        mapView.getOverlays().add(new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                addWaypoint(p);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        }));

        findViewById(R.id.btn_undo).setOnClickListener(v -> removeLastWaypoint());
    }

    private void setupBottomSheet() {
        View bottomSheet = findViewById(R.id.bottom_sheet);
        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);

        etRouteName = bottomSheet.findViewById(R.id.et_route_name);
        etDescription = bottomSheet.findViewById(R.id.et_description);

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
                    public void onLocationReceived(GeoPoint point) {
                        mapView.getController().animateTo(point);
                    }

                    @Override
                    public void onLocationError(String error) {
                        mapView.getController().animateTo(new GeoPoint(47.6062, -122.3321));
                    }
                });
            }
        });
    }

    private void addWaypoint(GeoPoint point) {
        waypoints.add(point);

        Marker marker = new Marker(mapView);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setTitle("Waypoint " + waypoints.size());
        mapView.getOverlays().add(marker);

        updateRouteLine();
        mapView.invalidate();
    }

    private void removeLastWaypoint() {
        if (waypoints.isEmpty()) return;
        waypoints.remove(waypoints.size() - 1);

        List<org.osmdroid.views.overlay.Overlay> overlays = mapView.getOverlays();
        for (int i = overlays.size() - 1; i >= 0; i--) {
            if (overlays.get(i) instanceof Marker) {
                overlays.remove(i);
                break;
            }
        }

        updateRouteLine();
        mapView.invalidate();
    }

    private void updateRouteLine() {
        routeLine.setPoints(waypoints);

        double totalDistance = calculateTotalDistance();

        TextView tvDistance = findViewById(R.id.tv_distance);
        tvDistance.setText(String.format("%.1f km", totalDistance / 1000.0));

        int estMinutes = (int) (totalDistance / 1000.0 * 12);
        TextView tvEstTime = findViewById(R.id.tv_est_time);
        tvEstTime.setText(estMinutes + " min");
    }

    private double calculateTotalDistance() {
        double total = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            total += waypoints.get(i - 1).distanceToAsDouble(waypoints.get(i));
        }
        return total;
    }

    private void saveRoute(boolean isDraft) {
        if (waypoints.size() < 2) {
            Toast.makeText(this, "Add at least 2 waypoints to create a route", Toast.LENGTH_SHORT).show();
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
        route.polylineJson = Converters.fromGeoPointList(waypoints);
        route.isDraft = isDraft;
        route.isPublished = !isDraft;
        route.distanceMeters = calculateTotalDistance();
        route.estimatedTimeMinutes = (int) (route.distanceMeters / 1000.0 * 12);

        if (!waypoints.isEmpty()) {
            route.startLat = waypoints.get(0).getLatitude();
            route.startLng = waypoints.get(0).getLongitude();
        }

        routeRepository.insert(route, id -> {
            runOnUiThread(() -> {
                String msg = isDraft ? "Route saved as draft" : "Route published!";
                Toast.makeText(CreateRouteActivity.this, msg, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
