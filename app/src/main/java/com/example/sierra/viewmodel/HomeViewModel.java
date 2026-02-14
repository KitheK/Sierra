package com.example.sierra.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.sierra.data.model.Route;
import com.example.sierra.data.repository.RouteRepository;
import java.util.List;

public class HomeViewModel extends ViewModel {
    private LiveData<List<Route>> recommendedRoutes;
    private RouteRepository repository;

    public HomeViewModel() {
        repository = RouteRepository.getInstance();
        recommendedRoutes = repository.getRecommendedRoutes();
    }

    public LiveData<List<Route>> getRecommendedRoutes() {
        return recommendedRoutes;
    }
}
