package com.example.sierra.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.ActivityRepository;
import com.example.sierra.data.repository.RouteRepository;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {

    private final RouteRepository routeRepository;
    private final ActivityRepository activityRepository;
    private final LiveData<List<RouteEntity>> recommendedRoutes;
    private final LiveData<List<ActivityEntity>> recentActivities;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        routeRepository = new RouteRepository(application);
        activityRepository = new ActivityRepository(application);
        recommendedRoutes = routeRepository.getPublishedRoutes();
        recentActivities = activityRepository.getRecentActivities(10);
    }

    public LiveData<List<RouteEntity>> getRecommendedRoutes() {
        return recommendedRoutes;
    }

    public LiveData<List<ActivityEntity>> getRecentActivities() {
        return recentActivities;
    }
}
