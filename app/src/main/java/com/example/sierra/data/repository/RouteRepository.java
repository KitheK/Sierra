package com.example.sierra.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sierra.data.model.Route;
import java.util.ArrayList;
import java.util.List;

public class RouteRepository {
    private static RouteRepository instance;

    public static RouteRepository getInstance() {
        if (instance == null) {
            instance = new RouteRepository();
        }
        return instance;
    }

    public LiveData<List<Route>> getRecommendedRoutes() {
        MutableLiveData<List<Route>> data = new MutableLiveData<>();
        List<Route> routes = new ArrayList<>();
        routes.add(new Route("1", "Skyline Ridge Loop", "Boulder, Colorado", 8.4, "Hard"));
        routes.add(new Route("2", "Emerald Pine Trail", "Portland, Oregon", 12.2, "Moderate"));
        data.setValue(routes);
        return data;
    }
}
