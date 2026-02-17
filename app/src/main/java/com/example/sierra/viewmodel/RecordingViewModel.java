package com.example.sierra.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.data.repository.ActivityRepository;
import com.example.sierra.data.repository.UserRepository;
import com.example.sierra.data.converter.Converters;
import org.osmdroid.util.GeoPoint;
import java.util.List;

public class RecordingViewModel extends AndroidViewModel {

    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;

    private final MutableLiveData<Boolean> isRecording = new MutableLiveData<>(false);
    private final MutableLiveData<Long> elapsedTime = new MutableLiveData<>(0L);
    private final MutableLiveData<Double> distance = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> pace = new MutableLiveData<>(0.0);
    private final MutableLiveData<String> activityType = new MutableLiveData<>("Run");

    public RecordingViewModel(@NonNull Application application) {
        super(application);
        activityRepository = new ActivityRepository(application);
        userRepository = new UserRepository(application);
    }

    public LiveData<Boolean> getIsRecording() {
        return isRecording;
    }

    public LiveData<Long> getElapsedTime() {
        return elapsedTime;
    }

    public LiveData<Double> getDistance() {
        return distance;
    }

    public LiveData<Double> getPace() {
        return pace;
    }

    public LiveData<String> getActivityType() {
        return activityType;
    }

    public void setRecording(boolean recording) {
        isRecording.postValue(recording);
    }

    public void updateStats(long elapsedMs, double distanceMeters, double paceMinPerKm) {
        elapsedTime.postValue(elapsedMs);
        distance.postValue(distanceMeters);
        pace.postValue(paceMinPerKm);
    }

    public void setActivityType(String type) {
        activityType.postValue(type);
    }

    public void saveActivity(String name, long durationMillis, double distanceMeters,
                             double paceMinPerKm, List<GeoPoint> pathPoints, String type) {
        ActivityEntity activity = new ActivityEntity();
        activity.name = name;
        activity.activityType = type;
        activity.durationMillis = durationMillis;
        activity.distanceMeters = distanceMeters;
        activity.averagePaceMinPerKm = paceMinPerKm;
        activity.pathJson = Converters.fromGeoPointList(pathPoints);

        if (!pathPoints.isEmpty()) {
            GeoPoint start = pathPoints.get(0);
            activity.startLat = start.getLatitude();
            activity.startLng = start.getLongitude();
        }

        activity.endTime = System.currentTimeMillis();

        activityRepository.insert(activity, id -> {
            userRepository.incrementRouteCount(1);
            userRepository.addDistance(1, distanceMeters / 1000.0);
        });
    }
}
