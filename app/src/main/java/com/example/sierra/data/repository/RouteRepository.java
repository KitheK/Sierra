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

    public interface InsertCallback {
        void onInserted(long id);
    }
}
