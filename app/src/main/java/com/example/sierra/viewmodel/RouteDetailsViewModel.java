package com.example.sierra.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.sierra.data.model.Route;

public class RouteDetailsViewModel extends ViewModel {
    private MutableLiveData<Route> selectedRoute = new MutableLiveData<>();

    public MutableLiveData<Route> getSelectedRoute() { return selectedRoute; }

    public void setRoute(Route route) {
        selectedRoute.setValue(route);
    }
}
