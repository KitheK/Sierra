package com.example.sierra.data.repository;

import android.content.Context;
import android.net.Uri;

import com.example.sierra.R;
import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.DiscoveryRoutesCacheDao;
import com.example.sierra.data.dto.TilesetRouteCacheDto;
import com.example.sierra.data.entity.DiscoveryRoutesCacheEntity;
import com.example.sierra.model.TilesetRouteItem;
import com.example.sierra.util.GeometryUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mapbox.geojson.Feature;
import com.mapbox.geojson.FeatureCollection;
import com.mapbox.geojson.Geometry;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.MultiLineString;
import com.mapbox.geojson.Point;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

/**
 * Fetches nearby line features from Mapbox Tilequery for pedestrian and cycle tilesets.
 * Caches results per (lat, lng, radius) in Room for {@link #CACHE_TTL_MS}.
 */
public class TilequeryRoutesRepository {

    public static final String TILESET_CYCLE = "kithe.cycle_tileset";
    public static final String TILESET_PEDESTRIAN = "kithe.pedestrian_tileset";

    public static final int DEFAULT_RADIUS_METERS = 5000;
    public static final int TILEQUERY_LIMIT = 50;
    public static final int MAX_ROUTES_MERGED = 30;

    /** Closed trail circuits at least this long (meters) become Kelowna “loop run” cards. */
    public static final double MIN_LOOP_LENGTH_METERS = 5000.0;
    private static final double LOOP_CLOSURE_EPSILON_M = 45.0;
    private static final int KELOWNA_RADIUS_METERS = 22_000;
    private static final int KELOWNA_MAX_LOOP_ROUTES = 24;
    private static final String KELOWNA_LOOPS_RUN_CACHE_KEY = "kelowna_loops_run_5km_v1";
    private static final String KELOWNA_LOOPS_CYCLE_CACHE_KEY = "kelowna_loops_cycle_5km_v1";

    /**
     * Kelowna metro coverage: downtown, north/lake, and south/west for wider trail pickup.
     * Format: lat, lng.
     */
    private static final double[][] KELOWNA_QUERY_CENTERS = {
            {49.8880, -119.4960},
            {49.9350, -119.4200},
            {49.8350, -119.5200},
    };

    private static final long CACHE_TTL_MS = 15 * 60 * 1000L;

    private final Context appContext;
    private final DiscoveryRoutesCacheDao cacheDao;
    private final Gson gson = new Gson();
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public interface Callback {
        void onSuccess(List<TilesetRouteItem> routes);

        void onFailure(String message);
    }

    private static final class ScoredRoute {
        final TilesetRouteItem item;
        final double sortDistance;

        ScoredRoute(TilesetRouteItem item, double sortDistance) {
            this.item = item;
            this.sortDistance = sortDistance;
        }
    }

    /** How Kelowna loop {@link TilesetRouteItem}s are labeled (Running vs Cycling). */
    private static final class KelownaLoopStyle {
        final String activityType;
        final double metersPerMinute;
        final String idPrefix;

        KelownaLoopStyle(String activityType, double metersPerMinute, String idPrefix) {
            this.activityType = activityType;
            this.metersPerMinute = metersPerMinute;
            this.idPrefix = idPrefix;
        }
    }

    private static final KelownaLoopStyle KELOWNA_STYLE_RUNNING =
            new KelownaLoopStyle("Running", 210.0, "kel_run_loop_");
    private static final KelownaLoopStyle KELOWNA_STYLE_CYCLING =
            new KelownaLoopStyle("Cycling", 250.0, "kel_cycle_loop_");

    public TilequeryRoutesRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.cacheDao = AppDatabase.getInstance(context).discoveryRoutesCacheDao();
    }

    public void fetchNearbyRoutes(double lat, double lng, int radiusMeters, Callback callback) {
        executor.execute(() -> {
            android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
            try {
                String key = cacheKey(lat, lng, radiusMeters);
                List<TilesetRouteItem> cached = readCacheIfFresh(key);
                // Do not treat an empty cached list as a hit — it would skip Tilequery for the TTL.
                if (cached != null && !cached.isEmpty()) {
                    main.post(() -> callback.onSuccess(cached));
                    return;
                }

                String token = appContext.getString(R.string.mapbox_access_token);
                List<ScoredRoute> cycle = queryTileset(TILESET_CYCLE, lng, lat, radiusMeters, token, "Cycling");
                List<ScoredRoute> walk = queryTileset(TILESET_PEDESTRIAN, lng, lat, radiusMeters, token, "Hiking");
                List<TilesetRouteItem> merged = mergeDedupeCap(cycle, walk);
                writeCache(key, merged);
                main.post(() -> callback.onSuccess(merged));
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Tilequery failed";
                main.post(() -> callback.onFailure(msg));
            }
        });
    }

    /**
     * Fetches closed loops ≥ {@link #MIN_LOOP_LENGTH_METERS} from the <strong>pedestrian</strong>
     * tileset around Kelowna, tagged as {@code Running}. Results are cached briefly.
     */
    public void fetchKelownaLongLoopRuns(Callback callback) {
        fetchKelownaLongLoopsForTileset(
                TILESET_PEDESTRIAN,
                KELOWNA_LOOPS_RUN_CACHE_KEY,
                KELOWNA_STYLE_RUNNING,
                callback);
    }

    /**
     * Fetches closed loops ≥ {@link #MIN_LOOP_LENGTH_METERS} from the <strong>cycle</strong>
     * tileset around Kelowna, tagged as {@code Cycling}. Results are cached briefly.
     */
    public void fetchKelownaLongLoopCycles(Callback callback) {
        fetchKelownaLongLoopsForTileset(
                TILESET_CYCLE,
                KELOWNA_LOOPS_CYCLE_CACHE_KEY,
                KELOWNA_STYLE_CYCLING,
                callback);
    }

    private void fetchKelownaLongLoopsForTileset(
            String tilesetId,
            String cacheKey,
            KelownaLoopStyle style,
            Callback callback
    ) {
        executor.execute(() -> {
            android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
            try {
                List<TilesetRouteItem> cached = readCacheIfFresh(cacheKey);
                if (cached != null && !cached.isEmpty()) {
                    main.post(() -> callback.onSuccess(cached));
                    return;
                }

                String token = appContext.getString(R.string.mapbox_access_token);
                int[] seq = {0};
                List<ScoredRoute> collected = new ArrayList<>();
                for (double[] center : KELOWNA_QUERY_CENTERS) {
                    double lat = center[0];
                    double lng = center[1];
                    collected.addAll(queryTilesetLongLoops(
                            tilesetId, lng, lat, KELOWNA_RADIUS_METERS, token, seq, style));
                }

                Map<String, ScoredRoute> deduped = new HashMap<>();
                for (ScoredRoute s : collected) {
                    if (s == null || s.item == null || s.item.geometryGeoJson == null) {
                        continue;
                    }
                    String key = s.item.geometryGeoJson;
                    ScoredRoute existing = deduped.get(key);
                    if (existing == null || s.sortDistance < existing.sortDistance) {
                        deduped.put(key, s);
                    }
                }

                List<ScoredRoute> sorted = new ArrayList<>(deduped.values());
                Collections.sort(sorted, Comparator.comparingDouble(s -> s.sortDistance));

                List<TilesetRouteItem> out = new ArrayList<>();
                for (ScoredRoute s : sorted) {
                    if (out.size() >= KELOWNA_MAX_LOOP_ROUTES) {
                        break;
                    }
                    out.add(s.item);
                }

                if (!out.isEmpty()) {
                    writeCache(cacheKey, out);
                }
                main.post(() -> callback.onSuccess(out));
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Kelowna loop fetch failed";
                main.post(() -> callback.onFailure(msg));
            }
        });
    }

    private static String cacheKey(double lat, double lng, int radiusMeters) {
        return String.format(Locale.US, "%.4f|%.4f|%d", lat, lng, radiusMeters);
    }

    private List<TilesetRouteItem> readCacheIfFresh(String key) {
        DiscoveryRoutesCacheEntity row = cacheDao.getByKey(key);
        if (row == null || row.routesJson == null) {
            return null;
        }
        if (System.currentTimeMillis() - row.fetchedAtMillis > CACHE_TTL_MS) {
            return null;
        }
        try {
            Type listType = new TypeToken<List<TilesetRouteCacheDto>>() {}.getType();
            List<TilesetRouteCacheDto> dtos = gson.fromJson(row.routesJson, listType);
            if (dtos == null) {
                return null;
            }
            List<TilesetRouteItem> out = new ArrayList<>(dtos.size());
            for (TilesetRouteCacheDto d : dtos) {
                if (d != null) {
                    out.add(d.toItem());
                }
            }
            if (out.isEmpty()) {
                return null;
            }
            return out;
        } catch (Exception ignored) {
            return null;
        }
    }

    private void writeCache(String key, List<TilesetRouteItem> routes) {
        if (routes == null || routes.isEmpty()) {
            return;
        }
        try {
            List<TilesetRouteCacheDto> dtos = new ArrayList<>(routes.size());
            for (TilesetRouteItem item : routes) {
                dtos.add(TilesetRouteCacheDto.fromItem(item));
            }
            DiscoveryRoutesCacheEntity entity = new DiscoveryRoutesCacheEntity();
            entity.cacheKey = key;
            entity.fetchedAtMillis = System.currentTimeMillis();
            entity.routesJson = gson.toJson(dtos);
            cacheDao.insert(entity);
            cacheDao.deleteOlderThan(System.currentTimeMillis() - CACHE_TTL_MS * 24);
        } catch (Exception ignored) {
            // cache is best-effort
        }
    }

    private List<ScoredRoute> queryTileset(
            String tilesetId,
            double lng,
            double lat,
            int radiusMeters,
            String accessToken,
            String activityType
    ) throws Exception {
        Uri uri = Uri.parse("https://api.mapbox.com/v4/" + tilesetId + "/tilequery/" + lng + "," + lat + ".json")
                .buildUpon()
                .appendQueryParameter("radius", String.valueOf(radiusMeters))
                .appendQueryParameter("limit", String.valueOf(TILEQUERY_LIMIT))
                .appendQueryParameter("access_token", accessToken)
                .build();

        String json = httpGet(uri.toString());
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }

        FeatureCollection fc = FeatureCollection.fromJson(json);
        if (fc == null || fc.features() == null) {
            return Collections.emptyList();
        }

        List<ScoredRoute> out = new ArrayList<>();
        int seq = 0;
        for (Feature f : fc.features()) {
            if (f == null) continue;
            Geometry g = f.geometry();
            double len = geometryLengthMeters(g);
            if (len < 1) continue;

            String id = "tq_" + tilesetId + "_" + seq;
            seq++;

            String name = GeometryUtils.extractRouteName(f, id);
            String desc = GeometryUtils.extractDescription(f);
            int estMin = Math.max(1, (int) Math.round(len / 83.33));

            double sortDist = GeometryUtils.extractTilequeryDistanceMeters(f);
            if (sortDist == Double.MAX_VALUE) {
                sortDist = len;
            }

            String geoJson = geometryToJson(g);

            TilesetRouteItem item = new TilesetRouteItem(
                    id,
                    name,
                    desc,
                    len,
                    estMin,
                    "Moderate",
                    activityType,
                    4.2f,
                    geoJson,
                    null
            );
            out.add(new ScoredRoute(item, sortDist));
        }
        return out;
    }

    /**
     * Tilequery at a point; only features that form closed loops ≥ {@link #MIN_LOOP_LENGTH_METERS}
     * become {@link TilesetRouteItem}s with the given Kelowna style (Running or Cycling).
     */
    private List<ScoredRoute> queryTilesetLongLoops(
            String tilesetId,
            double lng,
            double lat,
            int radiusMeters,
            String accessToken,
            int[] globalSeq,
            KelownaLoopStyle style
    ) throws Exception {
        Uri uri = Uri.parse("https://api.mapbox.com/v4/" + tilesetId + "/tilequery/" + lng + "," + lat + ".json")
                .buildUpon()
                .appendQueryParameter("radius", String.valueOf(radiusMeters))
                .appendQueryParameter("limit", String.valueOf(TILEQUERY_LIMIT))
                .appendQueryParameter("access_token", accessToken)
                .build();

        String json = httpGet(uri.toString());
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }

        FeatureCollection fc = FeatureCollection.fromJson(json);
        if (fc == null || fc.features() == null) {
            return Collections.emptyList();
        }

        List<ScoredRoute> out = new ArrayList<>();
        for (Feature f : fc.features()) {
            out.addAll(extractLongLoopRunsFromFeature(f, tilesetId, globalSeq, style));
        }
        return out;
    }

    private List<ScoredRoute> extractLongLoopRunsFromFeature(
            Feature f,
            String tilesetId,
            int[] globalSeq,
            KelownaLoopStyle style
    ) {
        List<ScoredRoute> list = new ArrayList<>();
        if (f == null) {
            return list;
        }
        Geometry g = f.geometry();
        double sortDist = GeometryUtils.extractTilequeryDistanceMeters(f);
        if (sortDist == Double.MAX_VALUE) {
            sortDist = geometryLengthMeters(g);
        }

        if (g instanceof LineString) {
            LineString ls = (LineString) g;
            List<Point> coords = ls.coordinates();
            if (!GeometryUtils.isClosedCoordinateLoop(coords, LOOP_CLOSURE_EPSILON_M)) {
                return list;
            }
            double len = GeometryUtils.lineStringLengthMeters(ls);
            if (len < MIN_LOOP_LENGTH_METERS) {
                return list;
            }
            list.add(buildKelownaLoopItem(f, ls.toJson(), len, sortDist, tilesetId, globalSeq, style));
            return list;
        }

        if (g instanceof MultiLineString) {
            MultiLineString mls = (MultiLineString) g;
            for (List<Point> part : mls.coordinates()) {
                if (part == null || part.size() < 3) {
                    continue;
                }
                if (!GeometryUtils.isClosedCoordinateLoop(part, LOOP_CLOSURE_EPSILON_M)) {
                    continue;
                }
                double len = GeometryUtils.coordinatesLengthMeters(part);
                if (len < MIN_LOOP_LENGTH_METERS) {
                    continue;
                }
                LineString ls = LineString.fromLngLats(part);
                list.add(buildKelownaLoopItem(f, ls.toJson(), len, sortDist, tilesetId, globalSeq, style));
            }
        }
        return list;
    }

    private ScoredRoute buildKelownaLoopItem(
            Feature f,
            String lineGeoJson,
            double lengthMeters,
            double sortDistance,
            String tilesetId,
            int[] globalSeq,
            KelownaLoopStyle style
    ) {
        String id = style.idPrefix + tilesetId.replace('.', '_') + "_" + (globalSeq[0]++);
        String baseName = GeometryUtils.extractRouteName(f, id);
        String name = baseName;
        String lower = baseName.toLowerCase(Locale.US);
        if (!lower.contains("loop") && !lower.contains("circuit") && !lower.contains("ring")) {
            name = baseName + " (loop)";
        }
        String desc = style.activityType + " · "
                + String.format(Locale.US, "%.1f km circuit", lengthMeters / 1000.0);
        int estMin = Math.max(1, (int) Math.round(lengthMeters / style.metersPerMinute));

        TilesetRouteItem item = new TilesetRouteItem(
                id,
                name,
                desc,
                lengthMeters,
                estMin,
                "Moderate",
                style.activityType,
                4.3f,
                lineGeoJson,
                null
        );
        return new ScoredRoute(item, sortDistance);
    }

    private static String geometryToJson(Geometry g) {
        if (g == null) {
            return null;
        }
        try {
            return g.toJson();
        } catch (Exception e) {
            return null;
        }
    }

    private List<TilesetRouteItem> mergeDedupeCap(List<ScoredRoute> a, List<ScoredRoute> b) {
        List<ScoredRoute> combined = new ArrayList<>(a.size() + b.size());
        combined.addAll(a);
        combined.addAll(b);
        Collections.sort(combined, Comparator.comparingDouble(s -> s.sortDistance));

        List<TilesetRouteItem> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ScoredRoute s : combined) {
            if (seen.add(s.item.id) && out.size() < MAX_ROUTES_MERGED) {
                out.add(s.item);
            }
        }
        return out;
    }

    private static double geometryLengthMeters(Geometry g) {
        if (g instanceof LineString) {
            return GeometryUtils.lineStringLengthMeters((LineString) g);
        }
        if (g instanceof MultiLineString) {
            return GeometryUtils.multiLineStringLengthMeters((MultiLineString) g);
        }
        return 0;
    }

    private static String httpGet(String urlString) throws Exception {
        HttpsURLConnection conn = (HttpsURLConnection) new java.net.URL(urlString).openConnection();
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(20000);
        conn.setRequestMethod("GET");
        int code = conn.getResponseCode();
        InputStream stream = code >= 200 && code < 300
                ? conn.getInputStream()
                : conn.getErrorStream();
        if (stream == null) {
            conn.disconnect();
            throw new Exception("HTTP " + code);
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        conn.disconnect();
        if (code < 200 || code >= 300) {
            throw new Exception("Tilequery HTTP " + code + ": " + sb);
        }
        return sb.toString();
    }
}
