package com.example.sierra.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.model.Route;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RouteRepository {
    private static RouteRepository instance;
    private final RouteDao routeDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private RouteRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        routeDao = db.routeDao();
    }

    public static RouteRepository getInstance(Context context) {
        if (instance == null) {
            instance = new RouteRepository(context);
        }
        return instance;
    }

    public LiveData<List<Route>> getAllRoutes() {
        return routeDao.getAllRoutes();
    }

    public LiveData<List<Route>> getRecommendedRoutes() {
        // For now, returning all routes as recommended
        return routeDao.getAllRoutes();
    }

    public void insertDummyData() {
        executor.execute(() -> {
            List<Route> routes = new ArrayList<>();
            routes.add(new Route("1", "Skyline Ridge Loop", "Boulder, Colorado", 8.4, "Hard"));
            routes.add(new Route("2", "Emerald Pine Trail", "Portland, Oregon", 12.2, "Moderate"));
            routes.add(new Route("3", "Ocean View Century", "Santa Cruz, California", 100.0, "Expert"));
            routeDao.insertAll(routes);
        });
    }

    public LiveData<Route> getRouteById(String id) {
        return routeDao.getRouteById(id);
    }

    public void saveRoute(Route route) {
        executor.execute(() -> routeDao.insertRoute(route));
    }

    public void syncRoutesWithServer() {
        // Placeholder for future remote sync logic
        executor.execute(() -> {
            // 1. Fetch from server
            // 2. Update local DB
        });
    }
}
