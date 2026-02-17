package com.example.sierra.ui.create;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sierra.R;
import com.example.sierra.viewmodel.CreateRouteViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import java.util.List;
import java.util.Locale;

public class CreateRouteFragment extends Fragment implements OnMapReadyCallback {
    private CreateRouteViewModel viewModel;
    private MapView mapView;
    private GoogleMap map;
    private Polyline polyline;
    private TextView tvDistance;
    private EditText etRouteName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(CreateRouteViewModel.class);
        View view = inflater.inflate(R.layout.activity_create_route, container, false);

        mapView = view.findViewById(R.id.map_view);
        tvDistance = view.findViewById(R.id.tv_create_distance);
        etRouteName = view.findViewById(R.id.et_route_name);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        view.findViewById(R.id.btn_undo).setOnClickListener(v -> viewModel.undo());
        view.findViewById(R.id.btn_auto_generate).setOnClickListener(v -> {
            if (map != null) {
                viewModel.generateAutoRoute(map.getCameraPosition().target);
            }
        });
        view.findViewById(R.id.btn_publish_route).setOnClickListener(v -> {
            viewModel.saveRoute(etRouteName.getText().toString());
            Toast.makeText(getContext(), "Route Saved", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.btn_create_my_location).setOnClickListener(v -> centerMapOnUser());

        return view;
    }

    private void centerMapOnUser() {
        if (map != null) {
            // Simplified: just enable my location and move camera if possible
            try {
                map.setMyLocationEnabled(true);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.setOnMapClickListener(latLng -> viewModel.addPoint(latLng));
        subscribeToObservers();
    }

    private void subscribeToObservers() {
        viewModel.getPoints().observe(getViewLifecycleOwner(), this::updatePolyline);
        viewModel.getTotalDistance().observe(getViewLifecycleOwner(), dist -> {
            tvDistance.setText(String.format(Locale.getDefault(), "%.2f km", dist / 1000.0));
        });
    }

    private void updatePolyline(List<LatLng> points) {
        if (map == null) return;
        if (polyline != null) polyline.remove();

        if (!points.isEmpty()) {
            polyline = map.addPolyline(new PolylineOptions()
                    .addAll(points)
                    .color(Color.BLUE)
                    .width(10f));

            // Auto-center on the latest point if it's the first one
            if (points.size() == 1) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(points.get(0), 15f));
            }
        }
    }

    @Override
    public void onResume() { super.onResume(); mapView.onResume(); }
    @Override
    public void onPause() { super.onPause(); mapView.onPause(); }
    @Override
    public void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}
