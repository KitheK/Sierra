package com.example.sierra.util;

import com.example.sierra.data.model.CuratedRoute;
import com.example.sierra.model.TilesetRouteItem;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;

import java.util.ArrayList;
import java.util.List;

/** Maps bundled curated routes into {@link TilesetRouteItem} for the Discovery UI. */
public final class CuratedToTilesetMapper {

    private CuratedToTilesetMapper() {}

    public static List<TilesetRouteItem> toTilesetItems(List<CuratedRoute> curated) {
        List<TilesetRouteItem> out = new ArrayList<>();
        if (curated == null) {
            return out;
        }
        for (CuratedRoute r : curated) {
            if (r == null || !r.hasValidGeometry()) {
                continue;
            }
            List<Point> pts = new ArrayList<>(r.getGeometry().size());
            for (LatLng p : r.getGeometry()) {
                pts.add(Point.fromLngLat(p.longitude, p.latitude));
            }
            LineString ls = LineString.fromLngLats(pts);
            String geoJson = ls.toJson();
            out.add(new TilesetRouteItem(
                    "curated_" + r.getId(),
                    r.getName(),
                    r.getDescription(),
                    r.getDistanceMeters(),
                    Math.max(1, r.getEstimatedTimeMinutes()),
                    r.getDifficulty(),
                    r.getActivityType(),
                    4.5f,
                    geoJson,
                    null
            ));
        }
        return out;
    }
}
