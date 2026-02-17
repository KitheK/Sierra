package com.example.sierra;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.MutableLiveData;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.model.LatLng;
import java.util.ArrayList;
import java.util.List;

public class TrackingService extends Service {

    public static final String ACTION_START_OR_RESUME_SERVICE = "ACTION_START_OR_RESUME_SERVICE";
    public static final String ACTION_STOP_SERVICE = "ACTION_STOP_SERVICE";
    private static final String NOTIFICATION_CHANNEL_ID = "tracking_channel";
    private static final String NOTIFICATION_CHANNEL_NAME = "Tracking";
    private static final int NOTIFICATION_ID = 1;

    public static MutableLiveData<Boolean> isTracking = new MutableLiveData<>(false);
    public static MutableLiveData<List<LatLng>> pathPoints = new MutableLiveData<>(new ArrayList<>());
    public static MutableLiveData<Double> distanceInMeters = new MutableLiveData<>(0.0);
    public static MutableLiveData<Long> timeRunInSeconds = new MutableLiveData<>(0L);
    public static MutableLiveData<Float> currentSpeed = new MutableLiveData<>(0.0f);
    public static MutableLiveData<Double> currentElevation = new MutableLiveData<>(0.0);

    private FusedLocationProviderClient fusedLocationProviderClient;
    private Location lastLocation = null;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
                case ACTION_START_OR_RESUME_SERVICE:
                    if (!isTracking.getValue()) {
                        startForegroundService();
                    }
                    break;
                case ACTION_STOP_SERVICE:
                    stopTracking();
                    break;
            }
        }
        return super.onStartCommand(intent, flags, startId);
    }

    private void startForegroundService() {
        isTracking.postValue(true);
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannel(notificationManager);
        }

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                .setAutoCancel(false)
                .setOngoing(true)
                .setSmallIcon(R.drawable.ic_record)
                .setContentTitle("Sierra Tracking")
                .setContentText("Recording your activity...")
                .setContentIntent(getMainActivityPendingIntent());

        startForeground(NOTIFICATION_ID, notificationBuilder.build());
        startLocationUpdates();
        startTimer();
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isTracking.getValue()) {
                    Long current = timeRunInSeconds.getValue();
                    timeRunInSeconds.postValue(current + 1);
                    timerHandler.postDelayed(this, 1000L);
                }
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000L);
    }

    @SuppressLint("MissingPermission")
    private void startLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
                .setMinUpdateIntervalMillis(1000L)
                .build();

        fusedLocationProviderClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    private final LocationCallback locationCallback = new LocationCallback() {
        @Override
        public void onLocationResult(LocationResult locationResult) {
            super.onLocationResult(locationResult);
            if (isTracking.getValue() && locationResult.getLocations() != null) {
                for (Location location : locationResult.getLocations()) {
                    addPathPoint(location);
                }
            }
        }
    };

    private void addPathPoint(Location location) {
        LatLng pos = new LatLng(location.getLatitude(), location.getLongitude());
        List<LatLng> currentPoints = pathPoints.getValue();
        if (currentPoints != null) {
            currentPoints.add(pos);
            pathPoints.postValue(currentPoints);
        }

        if (lastLocation != null) {
            float distance = lastLocation.distanceTo(location);
            distanceInMeters.postValue(distanceInMeters.getValue() + distance);
        }

        currentSpeed.postValue(location.getSpeed());
        if (location.hasAltitude()) {
            currentElevation.postValue(location.getAltitude());
        }

        lastLocation = location;
    }

    private void stopTracking() {
        isTracking.postValue(false);
        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();

        // Reset stats for next run
        timeRunInSeconds.postValue(0L);
        distanceInMeters.postValue(0.0);
        pathPoints.postValue(new ArrayList<>());
    }

    private void createNotificationChannel(NotificationManager notificationManager) {
        NotificationChannel channel = new NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
        );
        notificationManager.createNotificationChannel(channel);
    }

    private PendingIntent getMainActivityPendingIntent() {
        Intent intent = new Intent(this, MainActivity.class);
        return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
