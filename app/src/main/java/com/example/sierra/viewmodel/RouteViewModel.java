package com.example.sierra.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.RouteRepository;
import java.util.List;

public class RouteViewModel extends AndroidViewModel {

    private final RouteRepository repository;
    private final LiveData<List<RouteEntity>> allRoutes;
    private final LiveData<List<RouteEntity>> publishedRoutes;

    public RouteViewModel(@NonNull Application application) {
        super(application);
        repository = new RouteRepository(application);
        allRoutes = repository.getAllRoutes();
        publishedRoutes = repository.getPublishedRoutes();
    }

    public LiveData<List<RouteEntity>> getAllRoutes() {
        return allRoutes;
    }

    public LiveData<List<RouteEntity>> getPublishedRoutes() {
        return publishedRoutes;
    }

    public LiveData<List<RouteEntity>> getRoutesByType(String type) {
        return repository.getRoutesByType(type);
    }

    public LiveData<List<RouteEntity>> searchRoutes(String query) {
        return repository.searchRoutes(query);
    }

    public LiveData<RouteEntity> getRouteById(long id) {
        return repository.getRouteById(id);
    }

    public void insert(RouteEntity route, RouteRepository.InsertCallback callback) {
        repository.insert(route, callback);
    }

    public void update(RouteEntity route) {
        repository.update(route);
    }

    public void delete(RouteEntity route) {
        repository.delete(route);
    }
}
