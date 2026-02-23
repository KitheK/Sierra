package com.example.sierra;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sierra.service.TrackingService;
import com.example.sierra.util.LatLng;
import com.example.sierra.util.LocationHelper;
import com.example.sierra.util.MapboxHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mapbox.maps.MapView;

import java.util.List;

public class RecordingActivity extends AppCompatActivity {

    private MapView mapView;
    private MapboxHelper mapHelper;
    private boolean isRecording = false;
    private TextView tvDuration;
    private TextView tvDistance;
    private TextView tvPace;
    private FloatingActionButton fabStartStop;
    private TrackingService trackingService;
    private boolean serviceBound = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final String TRACKING_LINE_ID = "tracking";

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TrackingService.TrackingBinder binder = (TrackingService.TrackingBinder) service;
            trackingService = binder.getService();
            serviceBound = true;

            if (isRecording && !trackingService.isTracking()) {
                trackingService.startTracking();
            }

            trackingService.setListener(new TrackingService.TrackingListener() {
                @Override
                public void onLocationUpdate(LatLng point, List<LatLng> path) {
                    mainHandler.post(() -> {
                        if (mapHelper != null) {
                            // No conversion needed now as both Service and MapHelper use LatLng
                            mapHelper.updateLineData(TRACKING_LINE_ID, path);
                            mapHelper.animateTo(point);
                        }
                    });
                }

                @Override
                public void onStatsUpdate(long elapsedMs, double distanceMeters, double paceMinPerKm) {
                    mainHandler.post(() -> {
                        if (tvDuration != null)
                            tvDuration.setText(LocationHelper.formatDuration(elapsedMs));
                        if (tvDistance != null)
                            tvDistance.setText(String.format("%.2f km", distanceMeters / 1000.0));
                        if (tvPace != null) tvPace.setText(LocationHelper.formatPace(paceMinPerKm));
                    });
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recording);

        mapView = findViewById(R.id.map_view);
        mapHelper = new MapboxHelper(mapView);
        mapHelper.initialize(47.6062, -122.3321, 16.0, () -> {
            mapHelper.addLineSourceAndLayer(TRACKING_LINE_ID, "#2C5926", 10.0);
        });

        tvDuration = findViewById(R.id.tv_duration);
        tvDistance = findViewById(R.id.tv_distance);
        tvPace = findViewById(R.id.tv_pace);
        fabStartStop = findViewById(R.id.fab_start_stop);

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            if (isRecording) {
                Toast.makeText(this, "Stop recording before going back", Toast.LENGTH_SHORT).show();
            } else {
                finish();
            }
        });

        fabStartStop.setOnClickListener(v -> toggleRecording());

        centerOnUserLocation();
    }

    private void centerOnUserLocation() {
        if (LocationHelper.hasLocationPermission(this)) {
            LocationHelper helper = new LocationHelper(this);
            helper.getLastKnownLocation(new LocationHelper.LocationListener() {
                @Override
                public void onLocationReceived(LatLng point) {
                    if (mapHelper != null) {
                        mapHelper.animateTo(point);
                    }
                }

                @Override
                public void onLocationError(String error) { }
            });
        }
    }

    private void toggleRecording() {
        if (!LocationHelper.hasLocationPermission(this)) {
            LocationHelper.requestLocationPermission(this);
            return;
        }

        isRecording = !isRecording;
        TextView tvLabel = findViewById(R.id.tv_start_label);

        if (isRecording) {
            tvLabel.setText("STOP ACTIVITY");
            fabStartStop.setImageResource(R.drawable.ic_close);

            Intent serviceIntent = new Intent(this, TrackingService.class);
            startService(serviceIntent);
            bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);
        } else {
            tvLabel.setText("START ACTIVITY");
            fabStartStop.setImageResource(R.drawable.ic_run);

            if (serviceBound && trackingService != null) {
                trackingService.stopTracking();
                unbindService(serviceConnection);
                serviceBound = false;
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (serviceBound) {
            unbindService(serviceConnection);
            serviceBound = false;
        }
    }
}
