package com.example.sierra.ui.record;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sierra.R;
import com.example.sierra.viewmodel.RecordViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class RecordActivityFragment extends Fragment implements OnMapReadyCallback {
    private RecordViewModel viewModel;
    private MapView mapView;
    private GoogleMap map;
    private Polyline polyline;
    private FloatingActionButton btnToggle;
    private TextView tvDistance, tvDuration, tvSpeed, tvElevation;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(RecordViewModel.class);
        View view = inflater.inflate(R.layout.activity_recording, container, false);

        mapView = view.findViewById(R.id.map_view);
        btnToggle = view.findViewById(R.id.btn_toggle_recording);
        tvDistance = view.findViewById(R.id.tv_distance);
        tvDuration = view.findViewById(R.id.tv_duration);
        tvSpeed = view.findViewById(R.id.tv_speed);
        tvElevation = view.findViewById(R.id.tv_elevation);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        btnToggle.setOnClickListener(v -> toggleTracking());
        view.findViewById(R.id.btn_my_location).setOnClickListener(v -> centerMapOnUser());

        return view;
    }

    private void centerMapOnUser() {
        if (map != null && viewModel.pathPoints.getValue() != null && !viewModel.pathPoints.getValue().isEmpty()) {
            moveCameraToUser(viewModel.pathPoints.getValue().get(viewModel.pathPoints.getValue().size() - 1));
        }
    }

    private void toggleTracking() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        viewModel.toggleTracking();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        try {
            map.setMyLocationEnabled(true);
        } catch (SecurityException e) {
            e.printStackTrace();
        }
        subscribeToObservers();
    }

    private void subscribeToObservers() {
        viewModel.isTracking.observe(getViewLifecycleOwner(), isTracking -> {
            updateTrackingButton(isTracking);
        });

        viewModel.pathPoints.observe(getViewLifecycleOwner(), pathPoints -> {
            updatePolyline(pathPoints);
            if (!pathPoints.isEmpty()) {
                moveCameraToUser(pathPoints.get(pathPoints.size() - 1));
            }
        });

        viewModel.distanceInMeters.observe(getViewLifecycleOwner(), distance -> {
            tvDistance.setText(String.format(Locale.getDefault(), "%.2f", distance / 1000.0));
        });

        viewModel.timeRunInSeconds.observe(getViewLifecycleOwner(), seconds -> {
            tvDuration.setText(getFormattedTime(seconds));
        });

        viewModel.currentSpeed.observe(getViewLifecycleOwner(), speed -> {
            // Convert m/s to km/h
            tvSpeed.setText(String.format(Locale.getDefault(), "%.1f", speed * 3.6));
        });

        viewModel.currentElevation.observe(getViewLifecycleOwner(), elevation -> {
            tvElevation.setText(String.format(Locale.getDefault(), "%.0f", elevation));
        });
    }

    private String getFormattedTime(long seconds) {
        long hours = TimeUnit.SECONDS.toHours(seconds);
        long minutes = TimeUnit.SECONDS.toMinutes(seconds) % 60;
        long secs = seconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, secs);
    }

    private void updateTrackingButton(boolean isTracking) {
        if (isTracking) {
            btnToggle.setImageResource(R.drawable.ic_close);
        } else {
            btnToggle.setImageResource(R.drawable.ic_run);
        }
    }

    private void updatePolyline(List<LatLng> pathPoints) {
        if (map == null) return;
        if (polyline != null) polyline.remove();

        if (pathPoints.size() > 1) {
            polyline = map.addPolyline(new PolylineOptions()
                    .addAll(pathPoints)
                    .color(Color.RED)
                    .width(12f));
        }
    }

    private void moveCameraToUser(LatLng location) {
        if (map != null) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 17f));
        }
    }

    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
    @Override public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}
