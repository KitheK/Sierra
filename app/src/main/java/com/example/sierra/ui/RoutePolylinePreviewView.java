package com.example.sierra.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.sierra.R;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.MultiLineString;
import com.mapbox.geojson.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws a LineString / MultiLineString GeoJSON snippet as a simple route preview (Figma-style card map).
 */
public class RoutePolylinePreviewView extends View {

    private static final float STROKE_DP = 3f;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final List<PointF> projected = new ArrayList<>();

    public RoutePolylinePreviewView(Context context) {
        super(context);
        init();
    }

    public RoutePolylinePreviewView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RoutePolylinePreviewView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(ContextCompat.getColor(getContext(), R.color.route_preview_bg));
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setColor(ContextCompat.getColor(getContext(), R.color.primary));
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        float density = getResources().getDisplayMetrics().density;
        linePaint.setStrokeWidth(STROKE_DP * density);
        setWillNotDraw(false);
    }

    /**
     * @param geometryGeoJson LineString or MultiLineString JSON, or null for empty state.
     */
    public void setRouteGeometryGeoJson(@Nullable String geometryGeoJson) {
        projected.clear();
        path.reset();
        if (geometryGeoJson != null && !geometryGeoJson.isEmpty()) {
            List<Point> lngLat = parsePoints(geometryGeoJson);
            if (lngLat != null && lngLat.size() >= 2) {
                double minLng = Double.POSITIVE_INFINITY;
                double maxLng = Double.NEGATIVE_INFINITY;
                double minLat = Double.POSITIVE_INFINITY;
                double maxLat = Double.NEGATIVE_INFINITY;
                for (Point p : lngLat) {
                    double lng = p.longitude();
                    double lat = p.latitude();
                    minLng = Math.min(minLng, lng);
                    maxLng = Math.max(maxLng, lng);
                    minLat = Math.min(minLat, lat);
                    maxLat = Math.max(maxLat, lat);
                }
                double dLng = maxLng - minLng;
                double dLat = maxLat - minLat;
                double padLng = Math.max(dLng * 0.12, 1e-6);
                double padLat = Math.max(dLat * 0.12, 1e-6);
                minLng -= padLng;
                maxLng += padLng;
                minLat -= padLat;
                maxLat += padLat;
                dLng = maxLng - minLng;
                dLat = maxLat - minLat;
                for (Point p : lngLat) {
                    projected.add(new PointF(
                            (float) ((p.longitude() - minLng) / dLng),
                            (float) (1.0 - (p.latitude() - minLat) / dLat)
                    ));
                }
            }
        }
        invalidate();
    }

    @Nullable
    private static List<Point> parsePoints(String json) {
        try {
            LineString ls = LineString.fromJson(json);
            return ls.coordinates();
        } catch (Exception ignored) { }
        try {
            MultiLineString mls = MultiLineString.fromJson(json);
            List<List<Point>> lines = mls.coordinates();
            if (lines == null) {
                return null;
            }
            List<Point> all = new ArrayList<>();
            for (List<Point> segment : lines) {
                if (segment != null) {
                    all.addAll(segment);
                }
            }
            return all.size() < 2 ? null : all;
        } catch (Exception ignored) { }
        return null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        canvas.drawRect(0, 0, w, h, bgPaint);
        if (projected.size() < 2) {
            return;
        }
        float pad = 8f * getResources().getDisplayMetrics().density;
        float innerW = Math.max(1f, w - 2 * pad);
        float innerH = Math.max(1f, h - 2 * pad);
        path.reset();
        boolean first = true;
        for (PointF n : projected) {
            float x = pad + n.x * innerW;
            float y = pad + n.y * innerH;
            if (first) {
                path.moveTo(x, y);
                first = false;
            } else {
                path.lineTo(x, y);
            }
        }
        canvas.drawPath(path, linePaint);
    }
}
