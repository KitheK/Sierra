package com.example.sierra;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.sierra.service.TrackingService;
import com.example.sierra.util.LocationHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Polyline;
import java.util.List;

public class RecordFragment extends Fragment {

    private boolean isRecording = false;
    private MapView mapView;
    private TextView tvDuration;
    private TextView tvDistance;
    private TextView tvPace;
    private TextView tvStartLabel;
    private TextView tvGpsStatus;
    private FloatingActionButton fabStartStop;
    private LocationHelper locationHelper;
    private Polyline trackingLine;
    private TrackingService trackingService;
    private boolean serviceBound = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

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
                public void onLocationUpdate(GeoPoint point, List<GeoPoint> path) {
                    mainHandler.post(() -> {
                        if (mapView != null) {
                            trackingLine.setPoints(path);
                            mapView.getController().animateTo(point);
                            mapView.invalidate();
                        }
                    });
                }

                @Override
                public void onStatsUpdate(long elapsedMs, double distanceMeters, double paceMinPerKm) {
                    mainHandler.post(() -> updateUI(elapsedMs, distanceMeters, paceMinPerKm));
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            serviceBound = false;
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Configuration.getInstance().load(requireContext(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        View view = inflater.inflate(R.layout.fragment_record, container, false);

        mapView = view.findViewById(R.id.map_view);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(new GeoPoint(47.6062, -122.3321));

        trackingLine = new Polyline();
        trackingLine.getOutlinePaint().setColor(requireContext().getResources().getColor(R.color.primary));
        trackingLine.getOutlinePaint().setStrokeWidth(10f);
        mapView.getOverlayManager().add(trackingLine);

        tvDuration = view.findViewById(R.id.tv_duration);
        tvDistance = view.findViewById(R.id.tv_distance);
        tvPace = view.findViewById(R.id.tv_pace);
        tvStartLabel = view.findViewById(R.id.tv_start_label);
        tvGpsStatus = view.findViewById(R.id.tv_gps_status);
        fabStartStop = view.findViewById(R.id.fab_start_stop);

        locationHelper = new LocationHelper(requireContext());

        fabStartStop.setOnClickListener(v -> toggleRecording());

        centerOnUserLocation();

        return view;
    }

    private void centerOnUserLocation() {
        if (LocationHelper.hasLocationPermission(requireContext())) {
            tvGpsStatus.setText("GPS READY");
            locationHelper.getLastKnownLocation(new LocationHelper.LocationListener() {
                @Override
                public void onLocationReceived(GeoPoint point) {
                    if (mapView != null) {
                        mapView.getController().animateTo(point);
                        tvGpsStatus.setText("GPS STRONG");
                    }
                }

                @Override
                public void onLocationError(String error) {
                    tvGpsStatus.setText("GPS SEARCHING...");
                }
            });
        } else {
            tvGpsStatus.setText("GPS OFF");
        }
    }

    private void toggleRecording() {
        if (!LocationHelper.hasLocationPermission(requireContext())) {
            LocationHelper.requestLocationPermission(requireActivity());
            return;
        }

        isRecording = !isRecording;
        if (isRecording) {
            startRecording();
        } else {
            stopRecording();
        }
    }

    private void startRecording() {
        tvStartLabel.setText("STOP ACTIVITY");
        fabStartStop.setImageResource(R.drawable.ic_close);

        Intent serviceIntent = new Intent(requireContext(), TrackingService.class);
        requireContext().startService(serviceIntent);
        requireContext().bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void stopRecording() {
        tvStartLabel.setText("START ACTIVITY");
        fabStartStop.setImageResource(R.drawable.ic_run);

        if (serviceBound && trackingService != null) {
            trackingService.stopTracking();
            try {
                requireContext().unbindService(serviceConnection);
            } catch (Exception ignored) { }
            serviceBound = false;
        }

        resetStats();
    }

    private void updateUI(long elapsedMs, double distanceMeters, double paceMinPerKm) {
        if (tvDuration != null) tvDuration.setText(LocationHelper.formatDuration(elapsedMs));
        if (tvDistance != null) tvDistance.setText(String.format("%.2f", distanceMeters / 1000.0));
        if (tvPace != null) tvPace.setText(LocationHelper.formatPace(paceMinPerKm));
    }

    private void resetStats() {
        if (tvDuration != null) tvDuration.setText("00:00:00");
        if (tvDistance != null) tvDistance.setText("0.00");
        if (tvPace != null) tvPace.setText("0'00\"");
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (serviceBound) {
            try {
                requireContext().unbindService(serviceConnection);
            } catch (Exception ignored) { }
            serviceBound = false;
        }
        if (locationHelper != null) locationHelper.stopLocationUpdates();
    }
}
