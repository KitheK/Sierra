package com.example.sierra.util;

import android.content.res.Configuration;

import com.mapbox.geojson.Feature;
import com.mapbox.geojson.FeatureCollection;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;
import com.mapbox.geojson.Polygon;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.CoordinateBounds;
import com.mapbox.maps.EdgeInsets;
import com.mapbox.maps.MapView;
import com.mapbox.maps.MapboxMap;
import com.mapbox.maps.Style;
import com.mapbox.bindgen.Value;
import com.mapbox.maps.plugin.gestures.GesturesUtils;



import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class MapboxHelper {
    public static final String CURATED_CYCLE_SOURCE_ID = "curated-cycle-network-source";
    public static final String CURATED_CYCLE_LAYER_ID = "curated-cycle-network-layer";
    public static final String CURATED_CYCLE_SOURCE_LAYER = "cycle_network";
    public static final String CURATED_CYCLE_TILESET_URL = "mapbox://kithe.cycle_tileset";

    public static final String CURATED_PEDESTRIAN_SOURCE_ID = "curated-pedestrian-network-source";
    public static final String CURATED_PEDESTRIAN_LAYER_ID = "curated-pedestrian-network-layer";
    public static final String CURATED_PEDESTRIAN_SOURCE_LAYER = "pedestrian_network";
    public static final String CURATED_PEDESTRIAN_TILESET_URL = "mapbox://kithe.pedestrian_tileset";

    public static final String CURATED_SELECTED_ROUTE_SOURCE_ID = "curated-selected-route-source";
    public static final String CURATED_SELECTED_ROUTE_LAYER_ID = "curated-selected-route-layer";

    public static final String DISCOVERY_RADIUS_SOURCE_ID = "discovery-radius-geojson-source";
    public static final String DISCOVERY_RADIUS_FILL_LAYER_ID = "discovery-radius-fill-layer";

    private final MapView mapView;
    private final MapboxMap mapboxMap;
    private Style style;
    private final List<Runnable> pendingOps = new ArrayList<>();

    public interface OnMapReadyCallback {
        void onMapReady();
    }

    public interface OnMapClickCallback {
        void onMapClick(LatLng position);
    }

    public MapboxHelper(MapView mapView) {
        this.mapView = mapView;
        this.mapboxMap = mapView.getMapboxMap();
    }

    public MapboxMap getMapboxMap() {
        return mapboxMap;
    }

    public MapView getMapView() {
        return mapView;
    }

    public void initialize(double lat, double lng, double zoom, OnMapReadyCallback callback) {
        mapboxMap.setCamera(new CameraOptions.Builder()
                .center(Point.fromLngLat(lng, lat))
                .zoom(zoom)
                .build());

        mapboxMap.loadStyle(resolveBaseStyleUri(), loadedStyle -> {
            style = loadedStyle;
            for (Runnable op : pendingOps) {
                op.run();
            }
            pendingOps.clear();
            if (callback != null) {
                callback.onMapReady();
            }
        });
    }

    /**
     * Uses Mapbox Standard in light UI mode and the dark basemap at night so the map matches the app theme.
     */
    private String resolveBaseStyleUri() {
        int nightModeFlags = mapView.getContext().getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        if (nightModeFlags == Configuration.UI_MODE_NIGHT_YES) {
            return Style.DARK;
        }
        return Style.STANDARD;
    }

    public void whenStyleReady(Runnable action) {
        if (style != null) {
            action.run();
        } else {
            pendingOps.add(action);
        }
    }

    public void whenStyleAndSourceReady(String sourceId, Runnable action) {
        if (sourceId == null || sourceId.trim().isEmpty() || action == null || mapView == null) {
            return;
        }
        whenStyleAndSourceReady(sourceId, action, 0);
    }

    public boolean hasStyleSource(String sourceId) {
        return style != null
                && sourceId != null
                && !sourceId.trim().isEmpty()
                && style.styleSourceExists(sourceId);
    }

    private void whenStyleAndSourceReady(String sourceId, Runnable action, int attempt) {
        final int maxAttempts = 6;
        final long retryDelayMs = 700L;

        whenStyleReady(() -> {
            if (hasStyleSource(sourceId)) {
                action.run();
                return;
            }
            if (attempt >= maxAttempts) {
                return;
            }
            mapView.postDelayed(() -> whenStyleAndSourceReady(sourceId, action, attempt + 1), retryDelayMs);
        });
    }

    public void addLineSourceAndLayer(String id, String color, double width) {
        whenStyleReady(() -> {
            String sourceId = id + "-source";
            String layerId = id + "-layer";

            ensureGeoJsonSource(sourceId);

            HashMap<String, Value> paint = new HashMap<>();
            paint.put("line-color", new Value(color));
            paint.put("line-width", new Value(width));

            HashMap<String, Value> layout = new HashMap<>();
            layout.put("line-cap", new Value("round"));
            layout.put("line-join", new Value("round"));

            HashMap<String, Value> layer = new HashMap<>();
            layer.put("id", new Value(layerId));
            layer.put("type", new Value("line"));
            layer.put("source", new Value(sourceId));
            layer.put("paint", new Value(paint));
            layer.put("layout", new Value(layout));

            addLayerIfMissing(layerId, layer);
        });
    }

    public void updateLineData(String id, List<LatLng> points) {
        if (style == null || points == null || points.size() < 2) return;

        List<Point> mapboxPoints = new ArrayList<>();
        for (LatLng ll : points) {
            mapboxPoints.add(ll.toPoint());
        }

        LineString line = LineString.fromLngLats(mapboxPoints);
        FeatureCollection fc = FeatureCollection.fromFeature(Feature.fromGeometry(line));

        String sourceId = id + "-source";
        if (style.styleSourceExists(sourceId)) {
            style.setStyleSourceProperty(sourceId, "data", new Value(fc.toJson()));
        }
    }

    public void addCircleSourceAndLayer(String id, String color, double radius) {
        whenStyleReady(() -> {
            String sourceId = id + "-source";
            String layerId = id + "-layer";

            ensureGeoJsonSource(sourceId);

            HashMap<String, Value> paint = new HashMap<>();
            paint.put("circle-radius", new Value(radius));
            paint.put("circle-color", new Value(color));
            paint.put("circle-stroke-color", new Value("#FFFFFF"));
            paint.put("circle-stroke-width", new Value(2.0));

            HashMap<String, Value> layer = new HashMap<>();
            layer.put("id", new Value(layerId));
            layer.put("type", new Value("circle"));
            layer.put("source", new Value(sourceId));
            layer.put("paint", new Value(paint));

            addLayerIfMissing(layerId, layer);
        });
    }

    public void addCuratedNetworkLayers() {
        whenStyleReady(() -> {
            addVectorLineLayer(
                    CURATED_CYCLE_SOURCE_ID,
                    CURATED_CYCLE_LAYER_ID,
                    CURATED_CYCLE_TILESET_URL,
                    CURATED_CYCLE_SOURCE_LAYER,
                    "rgba(33, 150, 243, 0.45)",
                    2.5
            );
            addVectorLineLayer(
                    CURATED_PEDESTRIAN_SOURCE_ID,
                    CURATED_PEDESTRIAN_LAYER_ID,
                    CURATED_PEDESTRIAN_TILESET_URL,
                    CURATED_PEDESTRIAN_SOURCE_LAYER,
                    "rgba(76, 175, 80, 0.45)",
                    2.0
            );
            ensureSelectedRouteLayer();
        });
    }

    public void setCuratedSelectedRoute(List<LatLng> points) {
        if (points == null || points.size() < 2) {
            clearCuratedSelectedRoute();
            return;
        }
        whenStyleReady(() -> {
            ensureSelectedRouteLayer();
            updateLineData(CURATED_SELECTED_ROUTE_LAYER_ID, points);
        });
    }

    public void clearCuratedSelectedRoute() {
        whenStyleReady(() -> {
            ensureSelectedRouteLayer();
            String sourceId = CURATED_SELECTED_ROUTE_LAYER_ID + "-source";
            FeatureCollection empty = FeatureCollection.fromFeatures(new Feature[]{});
            style.setStyleSourceProperty(sourceId, "data", new Value(empty.toJson()));
        });
    }

    public void updateMarkers(String id, List<LatLng> positions) {
        if (style == null || positions == null) return;

        List<Feature> features = new ArrayList<>();
        for (int i = 0; i < positions.size(); i++) {
            Feature f = Feature.fromGeometry(positions.get(i).toPoint());
            f.addNumberProperty("index", i);
            features.add(f);
        }

        FeatureCollection fc = FeatureCollection.fromFeatures(features);
        String sourceId = id + "-source";
        if (style.styleSourceExists(sourceId)) {
            style.setStyleSourceProperty(sourceId, "data", new Value(fc.toJson()));
        }
    }

    public void animateTo(LatLng position) {
        mapboxMap.setCamera(new CameraOptions.Builder()
                .center(position.toPoint())
                .build());
    }

    public void animateTo(LatLng position, double zoom) {
        mapboxMap.setCamera(new CameraOptions.Builder()
                .center(position.toPoint())
                .zoom(zoom)
                .build());
    }

    /**
     * Updates camera center and zoom (no animation — compatible across SDK versions).
     */
    public void moveCameraTo(LatLng position, double zoom) {
        if (position == null) return;
        mapboxMap.setCamera(new CameraOptions.Builder()
                .center(Point.fromLngLat(position.longitude, position.latitude))
                .zoom(zoom)
                .build());
    }

    /**
     * Semi-transparent fill + outline for the discovery search radius. Add before curated line layers so networks draw on top.
     */
    public void setDiscoveryRadiusCircle(double lat, double lng, double radiusMeters) {
        whenStyleReady(() -> {
            ensureDiscoveryRadiusLayers();
            List<Point> ring = GeometryUtils.circleRing(lat, lng, radiusMeters, 64);
            Polygon poly = Polygon.fromLngLats(Collections.singletonList(ring));
            FeatureCollection fc = FeatureCollection.fromFeature(Feature.fromGeometry(poly));
            style.setStyleSourceProperty(DISCOVERY_RADIUS_SOURCE_ID, "data", new Value(fc.toJson()));
        });
    }

    private void ensureDiscoveryRadiusLayers() {
        if (!style.styleSourceExists(DISCOVERY_RADIUS_SOURCE_ID)) {
            HashMap<String, Value> sourceProps = new HashMap<>();
            sourceProps.put("type", new Value("geojson"));
            sourceProps.put("data", new Value("{\"type\":\"FeatureCollection\",\"features\":[]}"));
            style.addStyleSource(DISCOVERY_RADIUS_SOURCE_ID, new Value(sourceProps));
        }

        if (!style.styleLayerExists(DISCOVERY_RADIUS_FILL_LAYER_ID)) {
            HashMap<String, Value> paintFill = new HashMap<>();
            paintFill.put("fill-color", new Value("rgba(44, 89, 38, 0.14)"));
            paintFill.put("fill-outline-color", new Value("rgba(44, 89, 38, 0.5)"));

            HashMap<String, Value> fillLayer = new HashMap<>();
            fillLayer.put("id", new Value(DISCOVERY_RADIUS_FILL_LAYER_ID));
            fillLayer.put("type", new Value("fill"));
            fillLayer.put("source", new Value(DISCOVERY_RADIUS_SOURCE_ID));
            fillLayer.put("paint", new Value(paintFill));
            addLayerIfMissing(DISCOVERY_RADIUS_FILL_LAYER_ID, fillLayer);
        }
    }

    public void zoomToFitPoints(List<LatLng> points) {
        if (points == null || points.size() < 2) return;
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        double minLng = Double.MAX_VALUE, maxLng = -Double.MAX_VALUE;

        for (LatLng p : points) {
            minLat = Math.min(minLat, p.latitude);
            maxLat = Math.max(maxLat, p.latitude);
            minLng = Math.min(minLng, p.longitude);
            maxLng = Math.max(maxLng, p.longitude);
        }

        CoordinateBounds bounds = new CoordinateBounds(
                Point.fromLngLat(minLng, minLat),
                Point.fromLngLat(maxLng, maxLat)
        );

        // Updated for Mapbox v11 signature:
        // 1. CoordinateBounds
        // 2. EdgeInsets
        // 3. Bearing (Double)
        // 4. Pitch (Double)
        // 5. MaxZoom (Double) - optional, can be null
        // 6. ScreenCoordinate (center) - optional, can be null
        CameraOptions camera = mapboxMap.cameraForCoordinateBounds(
                bounds,
                new EdgeInsets(80.0, 80.0, 80.0, 80.0),
                0.0,    // bearing
                0.0,    // pitch
                null,   // maxZoom
                null    // center
        );
        mapboxMap.setCamera(camera);
    }


    public void setOnMapClickListener(OnMapClickCallback callback) {
        // In Mapbox v11, click listeners are part of the Gestures Plugin
        GesturesUtils.getGestures(mapView).addOnMapClickListener(point -> {
            // Convert Mapbox Point to your project's LatLng
            callback.onMapClick(new LatLng(point.latitude(), point.longitude()));

            // Return true to indicate the click event was consumed
            return true;
        });
    }

    private void ensureGeoJsonSource(String sourceId) {
        if (style.styleSourceExists(sourceId)) {
            return;
        }
        HashMap<String, Value> sourceProps = new HashMap<>();
        sourceProps.put("type", new Value("geojson"));
        sourceProps.put("data", new Value("{\"type\":\"FeatureCollection\",\"features\":[]}"));
        style.addStyleSource(sourceId, new Value(sourceProps));
    }

    private void addLayerIfMissing(String layerId, HashMap<String, Value> layer) {
        if (!style.styleLayerExists(layerId)) {
            style.addStyleLayer(new Value(layer), null);
        }
    }

    private void addVectorLineLayer(
            String sourceId,
            String layerId,
            String sourceUrl,
            String sourceLayer,
            String color,
            double width
    ) {
        if (!style.styleSourceExists(sourceId)) {
            HashMap<String, Value> sourceProps = new HashMap<>();
            sourceProps.put("type", new Value("vector"));
            sourceProps.put("url", new Value(sourceUrl));
            style.addStyleSource(sourceId, new Value(sourceProps));
        }

        HashMap<String, Value> paint = new HashMap<>();
        paint.put("line-color", new Value(color));
        paint.put("line-width", new Value(width));

        HashMap<String, Value> layout = new HashMap<>();
        layout.put("line-cap", new Value("round"));
        layout.put("line-join", new Value("round"));

        HashMap<String, Value> layer = new HashMap<>();
        layer.put("id", new Value(layerId));
        layer.put("type", new Value("line"));
        layer.put("source", new Value(sourceId));
        layer.put("source-layer", new Value(sourceLayer));
        layer.put("paint", new Value(paint));
        layer.put("layout", new Value(layout));

        addLayerIfMissing(layerId, layer);
    }

    private void ensureSelectedRouteLayer() {
        addLineSourceAndLayer(CURATED_SELECTED_ROUTE_LAYER_ID, "#FF9800", 6.0);
    }

}
