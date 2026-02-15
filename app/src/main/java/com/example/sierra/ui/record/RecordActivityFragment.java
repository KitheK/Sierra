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
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
import java.util.Locale;

public class RecordActivityFragment extends Fragment implements OnMapReadyCallback {
    private RecordViewModel viewModel;
    private MapView mapView;
    private GoogleMap map;
    private FloatingActionButton btnToggle;
    private TextView tvDistance;
    private TextView tvDuration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(RecordViewModel.class);
        View view = inflater.inflate(R.layout.activity_recording, container, false);

        mapView = view.findViewById(R.id.map_view);
        btnToggle = view.findViewById(R.id.btn_toggle_recording);
        tvDistance = view.findViewById(R.id.tv_distance);
        tvDuration = view.findViewById(R.id.tv_duration);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        btnToggle.setOnClickListener(v -> toggleTracking());

        return view;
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
        subscribeToObservers();
    }

    private void subscribeToObservers() {
        viewModel.isTracking.observe(getViewLifecycleOwner(), isTracking -> {
            updateTrackingButton(isTracking);
        });

        viewModel.pathPoints.observe(getViewLifecycleOwner(), pathPoints -> {
            addLatestPolyline(pathPoints);
            moveCameraToUser(pathPoints);
        });

        viewModel.distanceInMeters.observe(getViewLifecycleOwner(), distance -> {
            double km = distance / 1000.0;
            tvDistance.setText(String.format(Locale.getDefault(), "%.2f", km));
        });

        viewModel.getDuration().observe(getViewLifecycleOwner(), duration -> {
            tvDuration.setText(duration);
        });
    }

    private void updateTrackingButton(boolean isTracking) {
        if (isTracking) {
            btnToggle.setImageResource(R.drawable.ic_close); // Should be a pause/stop icon
        } else {
            btnToggle.setImageResource(R.drawable.ic_run);
        }
    }

    private void addLatestPolyline(List<LatLng> pathPoints) {
        if (map != null && pathPoints.size() > 1) {
            PolylineOptions polylineOptions = new PolylineOptions()
                    .color(Color.RED)
                    .width(10f)
                    .addAll(pathPoints);
            map.addPolyline(polylineOptions);
        }
    }

    private void moveCameraToUser(List<LatLng> pathPoints) {
        if (map != null && !pathPoints.isEmpty()) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(pathPoints.get(pathPoints.size() - 1), 15f));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}
