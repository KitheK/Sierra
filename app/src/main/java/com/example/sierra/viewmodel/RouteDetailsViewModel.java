package com.example.sierra.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sierra.data.model.Route;
import com.example.sierra.data.repository.RouteRepository;

public class RouteDetailsViewModel extends AndroidViewModel {
    private LiveData<Route> route;
    private final RouteRepository repository;

    public RouteDetailsViewModel(@NonNull Application application) {
        super(application);
        repository = RouteRepository.getInstance(application);
    }

    public LiveData<Route> getRoute(String id) {
        return repository.getRouteById(id);
    }
}
