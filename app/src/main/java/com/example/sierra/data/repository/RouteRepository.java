package com.example.sierra.data.repository;

import android.app.Application;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.RouteDao;
import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.model.TilesetRouteItem;
import com.example.sierra.util.RouteTagHelper;
import com.example.sierra.util.TilesetGeometryConverter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RouteRepository {
    private static final String TAG = "RouteRepository";

    private final Application application;
    private final RouteDao routeDao;
    private final ExecutorService executor;

    public RouteRepository(Application application) {
        this.application = application;
        AppDatabase db = AppDatabase.getInstance(application);
        routeDao = db.routeDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<RouteEntity>> getAllRoutes() {
        return routeDao.getAllRoutes();
    }

    public LiveData<List<RouteEntity>> getRoutesByCreator(String userId) {
        return routeDao.getRoutesByCreator(userId);
    }

    public LiveData<List<RouteEntity>> getPublishedRoutes() {
        return routeDao.getPublishedRoutes();
    }

    public LiveData<List<RouteEntity>> getCreatedRoutes(String userId, String userName) {
        return routeDao.getCreatedRoutes(userId, userName);
    }

    public LiveData<List<RouteEntity>> getMyRoutes(String userId, String userName) {
        return routeDao.getMyRoutes(userId, userName);
    }

    public LiveData<List<String>> getSavedDiscoverySourceIds() {
        return routeDao.getSavedDiscoverySourceIds();
    }

    public LiveData<List<RouteEntity>> getDraftRoutes() {
        return routeDao.getDraftRoutes();
    }

    public LiveData<RouteEntity> getRouteById(long id) {
        return routeDao.getRouteById(id);
    }

    public LiveData<List<RouteEntity>> getRoutesByType(String type) {
        return routeDao.getRoutesByType(type);
    }

    public LiveData<List<RouteEntity>> searchRoutes(String query) {
        return routeDao.searchRoutes(query);
    }

    public void insert(RouteEntity route, InsertCallback callback) {
        executor.execute(() -> {
            long id = routeDao.insert(route);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(RouteEntity route) {
        executor.execute(() -> routeDao.update(route));
    }

    public void delete(RouteEntity route) {
        executor.execute(() -> routeDao.delete(route));
    }

    /** Persist or remove a Discovery route when the user toggles ♥. */
    public void setDiscoveryRouteSaved(TilesetRouteItem route, boolean saved) {
        if (route == null || route.id == null) {
            Log.w(TAG, "setDiscoveryRouteSaved skipped: null route or id");
            return;
        }
        executor.execute(() -> {
            try {
                if (saved) {
                    RouteEntity existing = routeDao.getByDiscoverySourceIdSync(route.id);
                    long now = System.currentTimeMillis();
                    if (existing != null) {
                        existing.userSaved = true;
                        existing.updatedAt = now;
                        routeDao.update(existing);
                        Log.i(TAG, "Updated saved discovery route id=" + route.id + " dbId=" + existing.id);
                        return;
                    }
                    RouteEntity e = new RouteEntity();
                AuthManager auth = AuthManager.getInstance(application);
                    e.name = route.name != null ? route.name : "Route";
                    e.description = route.description != null ? route.description : "";
                    e.difficulty = route.difficulty != null ? route.difficulty : "Moderate";
                    e.activityType = route.activityType != null ? route.activityType : "Hiking";
                    e.distanceMeters = route.distanceMeters;
                    e.estimatedTimeMinutes = route.estimatedMinutes;
                    e.elevationGainMeters = route.elevationGainMeters != null ? route.elevationGainMeters : 0;
                    e.polylineJson = TilesetGeometryConverter.toPolylineJson(route.geometryGeoJson);
                    double[] ll = new double[2];
                    TilesetGeometryConverter.startLatLng(route.geometryGeoJson, ll);
                    e.startLat = ll[0];
                    e.startLng = ll[1];
                    e.locationName = "Saved from Discovery";
                    e.rating = route.rating;
                    e.ratingCount = 0;
                    e.isDraft = false;
                    e.isPublished = false;
                e.creatorName = auth.getCurrentUserName();
                e.creatorUserId = auth.getCurrentUserId();
                    e.discoverySourceId = route.id;
                    e.userSaved = true;
                    e.createdAt = now;
                    e.updatedAt = now;
                    e.tagsJson = Converters.fromStringList(RouteTagHelper.deriveTagsForTileset(route));
                    long insertedId = routeDao.insert(e);
                    Log.i(TAG, "Inserted saved discovery route id=" + route.id + " dbId=" + insertedId);
                } else {
                    routeDao.deleteByDiscoverySourceId(route.id);
                    Log.i(TAG, "Deleted saved discovery route id=" + route.id);
                }
            } catch (Exception ex) {
                Log.e(TAG, "setDiscoveryRouteSaved failed for id=" + route.id + " saved=" + saved, ex);
            }
        });
    }

    public interface DiscoverySavedCallback {
        void onResult(boolean saved);
    }

    /** Whether this discovery / curated source id is already saved under Profile → My Routes. */
    public void isDiscoverySourceSaved(@Nullable String sourceId, DiscoverySavedCallback callback) {
        if (sourceId == null || sourceId.isEmpty() || callback == null) {
            return;
        }
        executor.execute(() -> {
            RouteEntity e = routeDao.getByDiscoverySourceIdSync(sourceId);
            boolean saved = e != null;
            new Handler(Looper.getMainLooper()).post(() -> callback.onResult(saved));
        });
    }

    public void seedSampleData() {
        executor.execute(() -> {
            if (routeDao.getRouteCountSync() == 0) {
                RouteEntity r1 = new RouteEntity();
                r1.name = "Mountain Peak Loop";
                r1.description = "A challenging hike with rewarding views of the valley.";
                r1.difficulty = "Hard";
                r1.activityType = "Hike";
                r1.distanceMeters = 8500;
                r1.estimatedTimeMinutes = 180;
                r1.locationName = "North Cascades";
                r1.rating = 4.8f;
                r1.isPublished = true;
                r1.isDraft = false;
                r1.creatorName = "Sierra Team";
                routeDao.insert(r1);

                RouteEntity r2 = new RouteEntity();
                r2.name = "Riverfront Trail";
                r2.description = "Flat and scenic paved path along the river, perfect for a morning run.";
                r2.difficulty = "Easy";
                r2.activityType = "Run";
                r2.distanceMeters = 5000;
                r2.estimatedTimeMinutes = 30;
                r2.locationName = "Downtown Area";
                r2.rating = 4.5f;
                r2.isPublished = true;
                r2.isDraft = false;
                r2.creatorName = "Sierra Team";
                routeDao.insert(r2);

                RouteEntity r3 = new RouteEntity();
                r3.name = "Pine Forest Cycle";
                r3.description = "Wooded trails for mountain biking enthusiasts.";
                r3.difficulty = "Moderate";
                r3.activityType = "Bike";
                r3.distanceMeters = 12000;
                r3.estimatedTimeMinutes = 60;
                r3.locationName = "Greenwood Park";
                r3.rating = 4.2f;
                r3.isPublished = true;
                r3.isDraft = false;
                r3.creatorName = "Sierra Team";
                routeDao.insert(r3);
            }
        });
    }

    public interface InsertCallback {
        void onInserted(long id);
    }
}
