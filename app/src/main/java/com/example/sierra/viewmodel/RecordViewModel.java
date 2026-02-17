package com.example.sierra.viewmodel;

import android.app.Application;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sierra.TrackingService;
import com.google.android.gms.maps.model.LatLng;
import java.util.List;

public class RecordViewModel extends AndroidViewModel {

    public LiveData<Boolean> isTracking = TrackingService.isTracking;
    public LiveData<List<LatLng>> pathPoints = TrackingService.pathPoints;
    public LiveData<Double> distanceInMeters = TrackingService.distanceInMeters;
    public LiveData<Long> timeRunInSeconds = TrackingService.timeRunInSeconds;
    public LiveData<Float> currentSpeed = TrackingService.currentSpeed;
    public LiveData<Double> currentElevation = TrackingService.currentElevation;

    public RecordViewModel(@NonNull Application application) {
        super(application);
    }

    public void toggleTracking() {
        if (isTracking.getValue() != null && isTracking.getValue()) {
            sendCommandToService(TrackingService.ACTION_STOP_SERVICE);
        } else {
            sendCommandToService(TrackingService.ACTION_START_OR_RESUME_SERVICE);
        }
    }

    private void sendCommandToService(String action) {
        Intent intent = new Intent(getApplication(), TrackingService.class);
        intent.setAction(action);
        getApplication().startService(intent);
    }

    public void saveActivity() {
        // Logic to save the recorded path and distance to the Room DB
    }
}
