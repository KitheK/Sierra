package com.example.sierra.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.model.Route;
import com.example.sierra.data.repository.RouteRepository;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {
    private LiveData<List<Route>> recommendedRoutes;
    private RouteRepository repository;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = RouteRepository.getInstance(application);
        recommendedRoutes = repository.getRecommendedRoutes();

        // Pre-populate for demonstration if it might be empty
        repository.insertDummyData();
    }

    public LiveData<List<Route>> getRecommendedRoutes() {
        return recommendedRoutes;
    }
}
