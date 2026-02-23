package com.example.sierra.util;

import com.mapbox.geojson.Feature;
import com.mapbox.geojson.FeatureCollection;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.CoordinateBounds;
import com.mapbox.maps.EdgeInsets;
import com.mapbox.maps.MapView;
import com.mapbox.maps.MapboxMap;
import com.mapbox.maps.Style;
import com.mapbox.bindgen.Value;
import com.mapbox.maps.plugin.gestures.GesturesUtils;



import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MapboxHelper {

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

        mapboxMap.loadStyle(Style.STANDARD, loadedStyle -> {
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

    public void whenStyleReady(Runnable action) {
        if (style != null) {
            action.run();
        } else {
            pendingOps.add(action);
        }
    }

    public void addLineSourceAndLayer(String id, String color, double width) {
        whenStyleReady(() -> {
            String sourceId = id + "-source";
            String layerId = id + "-layer";

            HashMap<String, Value> sourceProps = new HashMap<>();
            sourceProps.put("type", new Value("geojson"));
            sourceProps.put("data", new Value("{\"type\":\"FeatureCollection\",\"features\":[]}"));
            style.addStyleSource(sourceId, new Value(sourceProps));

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

            style.addStyleLayer(new Value(layer), null);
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

            HashMap<String, Value> sourceProps = new HashMap<>();
            sourceProps.put("type", new Value("geojson"));
            sourceProps.put("data", new Value("{\"type\":\"FeatureCollection\",\"features\":[]}"));
            style.addStyleSource(sourceId, new Value(sourceProps));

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

            style.addStyleLayer(new Value(layer), null);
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

}
