package com.example.sierra.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CreateRouteViewModel extends ViewModel {
    private MutableLiveData<String> routeName = new MutableLiveData<>("");

    public MutableLiveData<String> getRouteName() { return routeName; }

    public void saveRoute() {
        // Save implementation
    }
}
