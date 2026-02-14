package com.example.sierra.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class RecordViewModel extends ViewModel {
    private MutableLiveData<String> duration = new MutableLiveData<>("00:00:00");
    private MutableLiveData<Double> distance = new MutableLiveData<>(0.0);

    public MutableLiveData<String> getDuration() { return duration; }
    public MutableLiveData<Double> getDistance() { return distance; }

    public void startRecording() {
        // Implementation for GPS tracking
    }
}
