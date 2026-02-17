package com.example.sierra.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.location.Location;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.example.sierra.MainActivity;
import com.example.sierra.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import org.osmdroid.util.GeoPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class TrackingService extends Service {

    private static final String CHANNEL_ID = "sierra_tracking";
    private static final int NOTIFICATION_ID = 1001;

    private final IBinder binder = new TrackingBinder();
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private final List<GeoPoint> pathPoints = new ArrayList<>();

    private boolean isTracking = false;
    private long startTimeMillis = 0;
    private long elapsedTimeMillis = 0;
    private double totalDistanceMeters = 0;
    private Location lastLocation = null;
    private Timer timer;

    private TrackingListener listener;

    public interface TrackingListener {
        void onLocationUpdate(GeoPoint point, List<GeoPoint> path);
        void onStatsUpdate(long elapsedMs, double distanceMeters, double paceMinPerKm);
    }

    public class TrackingBinder extends Binder {
        public TrackingService getService() {
            return TrackingService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null || !isTracking) return;

                for (Location location : locationResult.getLocations()) {
                    processLocation(location);
                }
            }
        };
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void setListener(TrackingListener listener) {
        this.listener = listener;
    }

    public void startTracking() {
        isTracking = true;
        startTimeMillis = SystemClock.elapsedRealtime();
        totalDistanceMeters = 0;
        pathPoints.clear();
        lastLocation = null;

        startForeground(NOTIFICATION_ID, createNotification("Tracking your activity..."));
        requestLocationUpdates();
        startTimer();
    }

    public void stopTracking() {
        isTracking = false;
        fusedLocationClient.removeLocationUpdates(locationCallback);
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        stopForeground(true);
        stopSelf();
    }

    public boolean isTracking() {
        return isTracking;
    }

    public List<GeoPoint> getPathPoints() {
        return new ArrayList<>(pathPoints);
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    public long getElapsedTimeMillis() {
        return elapsedTimeMillis;
    }

    private void processLocation(Location location) {
        GeoPoint point = new GeoPoint(location.getLatitude(), location.getLongitude());
        pathPoints.add(point);

        if (lastLocation != null) {
            totalDistanceMeters += lastLocation.distanceTo(location);
        }
        lastLocation = location;

        if (listener != null) {
            listener.onLocationUpdate(point, new ArrayList<>(pathPoints));
        }
    }

    private void startTimer() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!isTracking) return;
                elapsedTimeMillis = SystemClock.elapsedRealtime() - startTimeMillis;

                double paceMinPerKm = 0;
                if (totalDistanceMeters > 0) {
                    double elapsedMinutes = elapsedTimeMillis / 60000.0;
                    double distanceKm = totalDistanceMeters / 1000.0;
                    paceMinPerKm = elapsedMinutes / distanceKm;
                }

                if (listener != null) {
                    double finalPace = paceMinPerKm;
                    listener.onStatsUpdate(elapsedTimeMillis, totalDistanceMeters, finalPace);
                }

                updateNotification();
            }
        }, 0, 1000);
    }

    @SuppressWarnings("MissingPermission")
    private void requestLocationUpdates() {
        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 2000)
                .setMinUpdateIntervalMillis(1000)
                .setMinUpdateDistanceMeters(3)
                .build();

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest,
                    locationCallback, Looper.getMainLooper());
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Activity Tracking",
                    NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shows when Sierra is tracking your activity");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification(String text) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Sierra - Recording")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_run)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    private void updateNotification() {
        long seconds = elapsedTimeMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        String time = String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
        String dist = String.format("%.2f km", totalDistanceMeters / 1000.0);

        Notification notification = createNotification(time + " | " + dist);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, notification);
        }
    }
}
