package com.example.sierra;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.model.CuratedRoute;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.model.TilesetRouteItem;
import com.example.sierra.util.DistanceFormat;
import com.example.sierra.util.ElevationFormat;
import com.example.sierra.util.RouteTagHelper;
import com.example.sierra.util.LatLng;
import com.example.sierra.util.MapboxHelper;
import com.example.sierra.util.TilesetGeometryConverter;
import com.mapbox.maps.MapView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public class RouteDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_DISCOVERY = "extra_discovery";

    private static final String EXTRA_ROUTE_ID = "route_id";
    private static final String KEY_D_NAME = "d_name";
    private static final String KEY_D_DESCRIPTION = "d_description";
    private static final String KEY_D_DIFFICULTY = "d_difficulty";
    private static final String KEY_D_ACTIVITY = "d_activity";
    private static final String KEY_D_DISTANCE_M = "d_distance_m";
    private static final String KEY_D_EST_MIN = "d_est_min";
    private static final String KEY_D_RATING = "d_rating";
    private static final String KEY_D_RATING_COUNT = "d_rating_count";
    private static final String KEY_D_POLYLINE_JSON = "d_polyline_json";
    private static final String KEY_D_LOCATION = "d_location";
    private static final String KEY_D_ELEVATION_M = "d_elevation_m";
    private static final String KEY_D_CREATOR = "d_creator";
    private static final String KEY_D_DISCOVERY_SOURCE_ID = "d_discovery_source_id";
    private static final String KEY_D_GEOMETRY_GEOJSON = "d_geometry_geojson";
    private static final String KEY_D_TAGS_JSON = "d_tags_json";

    private MapView mapView;
    private MapboxHelper mapHelper;
    private RouteRepository routeRepository;
    private RouteEntity currentRoute;
    private final List<LatLng> pinWaypoints = new ArrayList<>();
    private boolean pinModeEnabled = false;
    private boolean discoveryMode;

    private static final String ROUTE_LINE_ID = "route";
    private static final String PIN_MARKERS_ID = "pins";

    /** Opens the same details UI from Discover (tileset) without a DB row. */
    public static Intent newIntentForTilesetRoute(Context context, TilesetRouteItem r, String locationLabel) {
        Intent i = new Intent(context, RouteDetailsActivity.class);
        i.putExtra(EXTRA_DISCOVERY, true);
        i.putExtra(EXTRA_ROUTE_ID, -1L);
        i.putExtra(KEY_D_NAME, r.name != null ? r.name : "Route");
        i.putExtra(KEY_D_DESCRIPTION, r.description != null ? r.description : "");
        i.putExtra(KEY_D_DIFFICULTY, r.difficulty != null ? r.difficulty : "Moderate");
        i.putExtra(KEY_D_ACTIVITY, r.activityType != null ? r.activityType : "Hiking");
        i.putExtra(KEY_D_DISTANCE_M, r.distanceMeters);
        i.putExtra(KEY_D_EST_MIN, r.estimatedMinutes);
        i.putExtra(KEY_D_RATING, r.rating);
        i.putExtra(KEY_D_RATING_COUNT, 0);
        String poly = TilesetGeometryConverter.toPolylineJson(r.geometryGeoJson);
        i.putExtra(KEY_D_POLYLINE_JSON, poly != null ? poly : "");
        i.putExtra(KEY_D_LOCATION, locationLabel != null && !locationLabel.isEmpty() ? locationLabel : "Discovery");
        double elev = r.elevationGainMeters != null ? r.elevationGainMeters : 0.0;
        i.putExtra(KEY_D_ELEVATION_M, elev);
        i.putExtra(KEY_D_CREATOR, "Discovery");
        i.putExtra(KEY_D_DISCOVERY_SOURCE_ID, r.id != null ? r.id : "");
        i.putExtra(KEY_D_GEOMETRY_GEOJSON, r.geometryGeoJson != null ? r.geometryGeoJson : "");
        i.putExtra(KEY_D_TAGS_JSON, Converters.fromStringList(RouteTagHelper.deriveTagsForTileset(r)));
        return i;
    }

    /** Opens details for a curated catalog route (Routes tab). */
    public static Intent newIntentForCuratedRoute(Context context, CuratedRoute r) {
        Intent i = new Intent(context, RouteDetailsActivity.class);
        i.putExtra(EXTRA_DISCOVERY, true);
        i.putExtra(EXTRA_ROUTE_ID, -1L);
        i.putExtra(KEY_D_NAME, r.getName());
        i.putExtra(KEY_D_DESCRIPTION, r.getDescription() != null ? r.getDescription() : "");
        i.putExtra(KEY_D_DIFFICULTY, r.getDifficulty() != null ? r.getDifficulty() : "Moderate");
        i.putExtra(KEY_D_ACTIVITY, r.getActivityType() != null ? r.getActivityType() : "Hiking");
        i.putExtra(KEY_D_DISTANCE_M, r.getDistanceMeters());
        i.putExtra(KEY_D_EST_MIN, r.getEstimatedTimeMinutes());
        i.putExtra(KEY_D_RATING, 0f);
        i.putExtra(KEY_D_RATING_COUNT, 0);
        String poly = Converters.fromLatLngList(r.getGeometry());
        i.putExtra(KEY_D_POLYLINE_JSON, poly != null ? poly : "");
        String geom = TilesetGeometryConverter.polylineJsonToLineStringGeoJson(poly);
        i.putExtra(KEY_D_GEOMETRY_GEOJSON, geom != null ? geom : "");
        i.putExtra(KEY_D_LOCATION, "Routes");
        i.putExtra(KEY_D_ELEVATION_M, 0.0);
        i.putExtra(KEY_D_CREATOR, "Sierra");
        i.putExtra(KEY_D_DISCOVERY_SOURCE_ID, "curated:" + r.getId());
        i.putExtra(KEY_D_TAGS_JSON, Converters.fromStringList(
                RouteTagHelper.deriveTagsFromText(
                        r.getName(), r.getDescription(), r.getDifficulty(), r.getActivityType())));
        return i;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_details);

        routeRepository = new RouteRepository(getApplication());

        discoveryMode = getIntent().getBooleanExtra(EXTRA_DISCOVERY, false);
        long routeId = getIntent().getLongExtra(EXTRA_ROUTE_ID, -1L);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        View pinCard = findViewById(R.id.pin_controls_card);
        if (discoveryMode || routeId < 0) {
            pinCard.setVisibility(View.GONE);
        }

        View btnStart = findViewById(R.id.btn_start);
        if (discoveryMode || routeId < 0) {
            btnStart.setVisibility(View.GONE);
        } else {
            btnStart.setOnClickListener(v -> {
                Intent intent = new Intent(this, RecordingActivity.class);
                intent.putExtra("route_id", routeId);
                startActivity(intent);
            });
        }

        mapView = findViewById(R.id.map_view);
        mapHelper = new MapboxHelper(mapView);
        mapHelper.initialize(47.9, -123.5, 14.0, () -> {
            mapHelper.addLineSourceAndLayer(ROUTE_LINE_ID, "#2C5926", 8.0);
            mapHelper.addCircleSourceAndLayer(PIN_MARKERS_ID, "#E65100", 10.0);

            if (discoveryMode) {
                loadDiscoveryFromIntent();
            } else if (routeId != -1) {
                loadRoute(routeId);
            }
        });

        setupPinControls(discoveryMode || routeId < 0);

        MaterialButton btnSave = findViewById(R.id.btn_save);
        if (!discoveryMode) {
            btnSave.setVisibility(View.GONE);
        } else {
            setupDiscoverySaveButton(btnSave);
        }
    }

    private void setupDiscoverySaveButton(MaterialButton btnSave) {
        String sourceId = getIntent().getStringExtra(KEY_D_DISCOVERY_SOURCE_ID);
        if (sourceId == null || sourceId.isEmpty()) {
            btnSave.setVisibility(View.GONE);
            return;
        }
        btnSave.setVisibility(View.VISIBLE);
        AtomicBoolean saved = new AtomicBoolean(false);
        Runnable updateIcon = () -> {
            int icon = saved.get() ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline;
            btnSave.setIcon(AppCompatResources.getDrawable(this, icon));
        };
        routeRepository.isDiscoverySourceSaved(sourceId, isSaved -> {
            saved.set(isSaved);
            updateIcon.run();
        });
        btnSave.setOnClickListener(v -> {
            TilesetRouteItem item = buildTilesetRouteItemFromIntent();
            if (item == null || item.id == null || item.id.isEmpty()) {
                return;
            }
            boolean next = !saved.get();
            routeRepository.setDiscoveryRouteSaved(item, next);
            saved.set(next);
            updateIcon.run();
            Toast.makeText(this, next ? "Saved to My Routes" : "Removed from My Routes", Toast.LENGTH_SHORT).show();
            if (next) {
                maybePromptAddPhoto(item);
            }
        });
    }

    private void maybePromptAddPhoto(TilesetRouteItem route) {
        if (route == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Add photo to Activity?")
                .setMessage("You can post a photo for this saved route to your activity feed.")
                .setNegativeButton("Not now", null)
                .setPositiveButton("Add Photo", (d, which) -> startActivity(
                        AddActivityPhotoActivity.newIntent(
                                this,
                                route.name,
                                route.distanceMeters,
                                route.elevationGainMeters != null ? route.elevationGainMeters : 0.0,
                                route.estimatedMinutes)))
                .show();
    }

    @Nullable
    private TilesetRouteItem buildTilesetRouteItemFromIntent() {
        String id = getIntent().getStringExtra(KEY_D_DISCOVERY_SOURCE_ID);
        if (id == null || id.isEmpty()) {
            return null;
        }
        String name = getIntent().getStringExtra(KEY_D_NAME);
        String description = getIntent().getStringExtra(KEY_D_DESCRIPTION);
        String difficulty = getIntent().getStringExtra(KEY_D_DIFFICULTY);
        String activity = getIntent().getStringExtra(KEY_D_ACTIVITY);
        double distanceM = getIntent().getDoubleExtra(KEY_D_DISTANCE_M, 0.0);
        int estMin = getIntent().getIntExtra(KEY_D_EST_MIN, 0);
        float rating = getIntent().getFloatExtra(KEY_D_RATING, 0f);
        String geometry = getIntent().getStringExtra(KEY_D_GEOMETRY_GEOJSON);
        double elev = getIntent().getDoubleExtra(KEY_D_ELEVATION_M, 0.0);
        Double elevObj = elev > 0 ? elev : null;
        String geomUse = geometry != null && !geometry.isEmpty() ? geometry : null;
        return new TilesetRouteItem(
                id,
                name != null ? name : "Route",
                description != null ? description : "",
                distanceM,
                estMin,
                difficulty != null ? difficulty : "Moderate",
                activity != null ? activity : "Hiking",
                rating,
                geomUse,
                elevObj
        );
    }

    private void setupPinControls(boolean disabled) {
        ImageButton btnAddPin = findViewById(R.id.btn_add_pin);
        ImageButton btnUndoPin = findViewById(R.id.btn_undo_pin);

        if (disabled) {
            return;
        }

        btnAddPin.setOnClickListener(v -> {
            pinModeEnabled = !pinModeEnabled;
            if (pinModeEnabled) {
                Toast.makeText(this, "Tap the map to drop a pin", Toast.LENGTH_SHORT).show();
                btnAddPin.setColorFilter(getResources().getColor(R.color.white));
                btnAddPin.setBackgroundColor(getResources().getColor(R.color.primary));
            } else {
                btnAddPin.setColorFilter(getResources().getColor(R.color.primary));
                TypedValue outValue = new TypedValue();
                getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
                btnAddPin.setBackgroundResource(outValue.resourceId);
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
                displayRouteEntity(route);
            }
        });
    }

    private void loadDiscoveryFromIntent() {
        currentRoute = null;
        pinWaypoints.clear();
        mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);

        String name = getIntent().getStringExtra(KEY_D_NAME);
        String description = getIntent().getStringExtra(KEY_D_DESCRIPTION);
        String difficulty = getIntent().getStringExtra(KEY_D_DIFFICULTY);
        String activity = getIntent().getStringExtra(KEY_D_ACTIVITY);
        double distanceM = getIntent().getDoubleExtra(KEY_D_DISTANCE_M, 0.0);
        int estMin = getIntent().getIntExtra(KEY_D_EST_MIN, 0);
        float rating = getIntent().getFloatExtra(KEY_D_RATING, 0f);
        int ratingCount = getIntent().getIntExtra(KEY_D_RATING_COUNT, 0);
        String location = getIntent().getStringExtra(KEY_D_LOCATION);
        double elevM = getIntent().getDoubleExtra(KEY_D_ELEVATION_M, 0.0);
        String polylineJson = getIntent().getStringExtra(KEY_D_POLYLINE_JSON);
        String creator = getIntent().getStringExtra(KEY_D_CREATOR);
        String tagsJson = getIntent().getStringExtra(KEY_D_TAGS_JSON);
        List<String> tags = tagsJson != null ? Converters.toStringList(tagsJson) : new ArrayList<>();
        if (tags.isEmpty()) {
            tags = RouteTagHelper.deriveTagsFromText(name, description, difficulty, activity);
        }

        bindRoutePresentation(
                name != null ? name : "Route",
                difficulty != null ? difficulty : "Moderate",
                location != null ? location : "Discovery",
                description,
                rating,
                ratingCount,
                distanceM,
                estMin,
                elevM,
                activity != null ? activity : "Hiking",
                creator,
                tags
        );
        applyPolylineAndCamera(polylineJson);
    }

    private void displayRouteEntity(RouteEntity route) {
        List<String> tags = route.tagsJson != null ? Converters.toStringList(route.tagsJson) : new ArrayList<>();
        if (tags.isEmpty()) {
            tags = RouteTagHelper.deriveTagsFromText(
                    route.name, route.description, route.difficulty, route.activityType);
        }
        bindRoutePresentation(
                route.name != null ? route.name : "Untitled Route",
                route.difficulty != null ? route.difficulty : "MODERATE",
                route.locationName != null ? route.locationName : "Unknown Location",
                route.description,
                route.rating,
                route.ratingCount,
                route.distanceMeters,
                route.estimatedTimeMinutes,
                route.elevationGainMeters,
                route.activityType != null ? route.activityType : "Hiking",
                route.creatorName,
                tags
        );
        applyPolylineAndCamera(route.polylineJson);

        if (route.waypointsJson != null && !route.waypointsJson.isEmpty()) {
            List<LatLng> pins = Converters.toLatLngList(route.waypointsJson);
            pinWaypoints.clear();
            pinWaypoints.addAll(pins);
            mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
        } else {
            pinWaypoints.clear();
            mapHelper.updateMarkers(PIN_MARKERS_ID, pinWaypoints);
        }
    }

    private void bindRoutePresentation(
            String name,
            String difficulty,
            String locationName,
            @Nullable String description,
            float rating,
            int ratingCount,
            double distanceMeters,
            int estimatedTimeMinutes,
            double elevationGainMeters,
            String activityType,
            @Nullable String creatorName,
            @Nullable List<String> tags
    ) {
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

        tvName.setText(name);
        tvDifficulty.setText(difficulty != null ? difficulty.toUpperCase(Locale.US) : "MODERATE");
        tvLocation.setText(locationName);
        tvRating.setText(String.format(Locale.US, "%.1f", rating));
        tvRatingCount.setText("(" + ratingCount + ")");

        String distKm = DistanceFormat.formatKm(distanceMeters);
        tvStatDistance.setText(distKm);
        tvStatElevation.setText(ElevationFormat.formatStatMeters(elevationGainMeters));

        int hours = estimatedTimeMinutes / 60;
        int mins = estimatedTimeMinutes % 60;
        if (hours > 0) {
            tvStatTime.setText(String.format(Locale.US, "%dh %dm", hours, mins));
        } else {
            tvStatTime.setText(String.format(Locale.US, "%dm", mins));
        }

        String type = activityType != null ? activityType : "Hiking";
        tvActivityType.setText(type);
        switch (type.toLowerCase(Locale.US)) {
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

        if (creatorName != null && !creatorName.isEmpty()) {
            creatorRow.setVisibility(View.VISIBLE);
            tvCreator.setText("Created by " + creatorName);
        } else {
            creatorRow.setVisibility(View.GONE);
        }

        if (description != null && !description.isEmpty()) {
            tvDescription.setText(description);
        } else {
            String desc = String.format(Locale.US,
                    "Experience this %s %s route. Generally considered a %s route, it takes an average of %s to complete.",
                    distKm,
                    type.toLowerCase(Locale.US),
                    difficulty != null ? difficulty.toLowerCase(Locale.US) : "moderate",
                    hours > 0 ? String.format(Locale.US, "%dh %dm", hours, mins) : String.format(Locale.US, "%d minutes", mins));
            tvDescription.setText(desc);
        }

        populateRouteTags(tags);
    }

    private void populateRouteTags(@Nullable List<String> tags) {
        View hsv = findViewById(R.id.hsv_route_tags);
        TextView title = findViewById(R.id.tv_tags_section_title);
        LinearLayout row = findViewById(R.id.ll_route_tags);
        row.removeAllViews();
        if (tags == null || tags.isEmpty()) {
            hsv.setVisibility(View.GONE);
            title.setVisibility(View.GONE);
            return;
        }
        title.setVisibility(View.VISIBLE);
        hsv.setVisibility(View.VISIBLE);
        float density = getResources().getDisplayMetrics().density;
        int padH = (int) (12 * density);
        int padV = (int) (6 * density);
        int gap = (int) (8 * density);
        for (String t : tags) {
            if (t == null || t.trim().isEmpty()) continue;
            TextView chip = new TextView(this);
            chip.setText(t.trim());
            chip.setTextSize(12);
            chip.setTextColor(ContextCompat.getColor(this, R.color.primary));
            chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            chip.setPadding(padH, padV, padH, padV);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(gap);
            row.addView(chip, lp);
        }
    }

    private void applyPolylineAndCamera(@Nullable String polylineJson) {
        if (polylineJson == null || polylineJson.isEmpty()) {
            return;
        }
        List<LatLng> points = Converters.toLatLngList(polylineJson);
        if (!points.isEmpty()) {
            mapHelper.updateLineData(ROUTE_LINE_ID, points);
            if (points.size() > 1) {
                mapHelper.zoomToFitPoints(points);
            } else {
                mapHelper.animateTo(points.get(0));
            }
        }
    }
}
