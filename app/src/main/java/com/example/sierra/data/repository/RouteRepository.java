package com.example.sierra.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.RouteDao;
import com.example.sierra.data.entity.RouteEntity;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RouteRepository {

    private final RouteDao routeDao;
    private final ExecutorService executor;

    public RouteRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        routeDao = db.routeDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<RouteEntity>> getAllRoutes() {
        return routeDao.getAllRoutes();
    }

    public LiveData<List<RouteEntity>> getPublishedRoutes() {
        return routeDao.getPublishedRoutes();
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
