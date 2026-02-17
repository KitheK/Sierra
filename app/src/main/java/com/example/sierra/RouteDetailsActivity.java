package com.example.sierra;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.RouteRepository;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Polyline;
import java.util.List;

public class RouteDetailsActivity extends AppCompatActivity {

    private MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));

        setContentView(R.layout.activity_route_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        mapView = findViewById(R.id.map_view);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(14.0);
        mapView.getController().setCenter(new GeoPoint(47.9, -123.5));

        long routeId = getIntent().getLongExtra("route_id", -1);
        if (routeId != -1) {
            loadRoute(routeId);
        }

        findViewById(R.id.btn_start).setOnClickListener(v -> {
            Intent intent = new Intent(this, RecordingActivity.class);
            intent.putExtra("route_id", routeId);
            startActivity(intent);
        });
    }

    private void loadRoute(long routeId) {
        RouteRepository repository = new RouteRepository(getApplication());
        repository.getRouteById(routeId).observe(this, route -> {
            if (route != null) {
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

        tvName.setText(route.name != null ? route.name : "Untitled Route");
        tvDifficulty.setText(route.difficulty != null ? route.difficulty.toUpperCase() : "MODERATE");
        tvLocation.setText(route.locationName != null ? route.locationName : "Unknown Location");
        tvRating.setText(String.format("%.1f", route.rating));

        if (route.description != null && !route.description.isEmpty()) {
            tvDescription.setText(route.description);
        } else {
            String desc = String.format("Experience this %.1f km %s route. " +
                    "Generally considered a %s route, it takes an average of %d minutes to complete.",
                    route.distanceMeters / 1000.0,
                    route.activityType != null ? route.activityType.toLowerCase() : "hiking",
                    route.difficulty != null ? route.difficulty.toLowerCase() : "moderate",
                    route.estimatedTimeMinutes);
            tvDescription.setText(desc);
        }

        if (route.polylineJson != null) {
            List<GeoPoint> points = Converters.toGeoPointList(route.polylineJson);
            if (!points.isEmpty()) {
                Polyline polyline = new Polyline();
                polyline.setPoints(points);
                polyline.getOutlinePaint().setColor(getResources().getColor(R.color.primary));
                polyline.getOutlinePaint().setStrokeWidth(8f);
                mapView.getOverlayManager().add(polyline);

                if (points.size() > 1) {
                    BoundingBox box = BoundingBox.fromGeoPoints(points);
                    mapView.zoomToBoundingBox(box.increaseByScale(1.3f), true);
                } else {
                    mapView.getController().animateTo(points.get(0));
                }
            }
        }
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
