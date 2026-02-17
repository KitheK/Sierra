package com.example.sierra.viewmodel;

import android.app.Application;
import android.location.Location;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sierra.data.model.Route;
import com.example.sierra.data.repository.RouteGenerator;
import com.example.sierra.data.repository.RouteRepository;
import com.google.android.gms.maps.model.LatLng;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CreateRouteViewModel extends AndroidViewModel {
    private final MutableLiveData<List<LatLng>> points = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> totalDistance = new MutableLiveData<>(0.0);
    private final RouteRepository repository;

    public CreateRouteViewModel(@NonNull Application application) {
        super(application);
        repository = RouteRepository.getInstance(application);
    }

    public LiveData<List<LatLng>> getPoints() { return points; }
    public LiveData<Double> getTotalDistance() { return totalDistance; }

    public void addPoint(LatLng point) {
        List<LatLng> currentPoints = points.getValue();
        if (currentPoints != null) {
            List<LatLng> newPoints = new ArrayList<>(currentPoints);
            if (!newPoints.isEmpty()) {
                LatLng lastPoint = newPoints.get(newPoints.size() - 1);
                double dist = calculateDistance(lastPoint, point);
                totalDistance.setValue(totalDistance.getValue() + dist);
            }
            newPoints.add(point);
            points.setValue(newPoints);
        }
    }

    public void undo() {
        List<LatLng> currentPoints = points.getValue();
        if (currentPoints != null && !currentPoints.isEmpty()) {
            List<LatLng> newPoints = new ArrayList<>(currentPoints);
            LatLng removedPoint = newPoints.remove(newPoints.size() - 1);
            if (!newPoints.isEmpty()) {
                LatLng lastPoint = newPoints.get(newPoints.size() - 1);
                double dist = calculateDistance(lastPoint, removedPoint);
                totalDistance.setValue(Math.max(0.0, totalDistance.getValue() - dist));
            } else {
                totalDistance.setValue(0.0);
            }
            points.setValue(newPoints);
        }
    }

    public void saveRoute(String name) {
        if (name == null || name.isEmpty()) name = "New Route";
        Route route = new Route(UUID.randomUUID().toString(), name, "Custom Location", totalDistance.getValue() / 1000.0, "Moderate");
        repository.saveRoute(route);
    }

    private double calculateDistance(LatLng start, LatLng end) {
        float[] results = new float[1];
        Location.distanceBetween(start.latitude, start.longitude, end.latitude, end.longitude, results);
        return results[0];
    }

    public void generateAutoRoute(LatLng center) {
        List<LatLng> loop = RouteGenerator.generateSimulatedRoute(center);
        points.setValue(loop);

        double dist = 0;
        for (int i = 0; i < loop.size() - 1; i++) {
            dist += calculateDistance(loop.get(i), loop.get(i+1));
        }
        totalDistance.setValue(dist);
    }
}
