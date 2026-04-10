package com.example.sierra.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sierra.data.model.CuratedRoute;
import com.example.sierra.data.repository.CuratedRoutesRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CuratedRoutesViewModel extends AndroidViewModel {

    private final MutableLiveData<List<CuratedRoute>> routesLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> selectedRouteIdLiveData = new MutableLiveData<>(null);
    private final CuratedRoutesRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CuratedRoutesViewModel(@NonNull Application application) {
        super(application);
        repository = new CuratedRoutesRepository(application);
        loadRoutes();
    }

    public LiveData<List<CuratedRoute>> getRoutes() {
        return routesLiveData;
    }

    public LiveData<String> getSelectedRouteId() {
        return selectedRouteIdLiveData;
    }

    public void loadRoutes() {
        executor.execute(() -> {
            List<CuratedRoute> routes = repository.getCuratedRoutes();
            routesLiveData.postValue(routes);
        });
    }

    public void selectRoute(String routeId) {
        if (routeId != null && !routeId.equals(selectedRouteIdLiveData.getValue())) {
            selectedRouteIdLiveData.setValue(routeId);
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}