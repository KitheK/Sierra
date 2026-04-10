package com.example.sierra;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.sierra.adapter.CuratedRouteAdapter;
import com.example.sierra.data.model.CuratedRoute;
import com.example.sierra.databinding.FragmentRoutesBinding;
import com.example.sierra.util.MapboxHelper;
import com.example.sierra.util.RouteNavigationHelper;
import com.example.sierra.viewmodel.CuratedRoutesViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.mapbox.geojson.Point;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoutesFragment extends Fragment {

    private CuratedRoutesViewModel viewModel;
    private CuratedRouteAdapter routeAdapter;
    private MapboxHelper mapboxHelper;
    private FragmentRoutesBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;
    private List<CuratedRoute> originalRoutes = new ArrayList<>();
    
    // Background thread for sorting heavy route geometries
    private final ExecutorService backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRoutesBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(CuratedRoutesViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        
        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    boolean fineGranted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                    boolean coarseGranted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                    if (fineGranted || coarseGranted) {
                        fetchAndSortRoutesByLocation();
                    } else {
                        showLocationFallback();
                    }
                }
        );

        setupRouteList();
        setupMap();
        setupNavigationAction();
        observeViewModel();

        return binding.getRoot();
    }

    private void setupRouteList() {
        routeAdapter = new CuratedRouteAdapter();
        routeAdapter.setOnRouteClickListener(route -> {
            viewModel.selectRoute(route.getId());
            startActivity(RouteDetailsActivity.newIntentForCuratedRoute(requireContext(), route));
        });
        binding.rvRoutes.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvRoutes.setAdapter(routeAdapter);
        // Optimize RecyclerView
        binding.rvRoutes.setHasFixedSize(true);
        binding.rvRoutes.setItemAnimator(null); // Reduce jitter on updates
    }

    private void setupMap() {
        mapboxHelper = new MapboxHelper(binding.mapView);
        mapboxHelper.initialize(49.2827, -123.1207, 11.8, () -> {
            if (isAdded() && binding != null) {
                mapboxHelper.addCuratedNetworkLayers();
                syncSelectedRouteOnMap();
            }
        });
    }

    private void setupNavigationAction() {
        binding.btnStartNavigation.setOnClickListener(v -> {
            CuratedRoute selectedRoute = getSelectedRoute();
            if (selectedRoute != null) {
                Toast.makeText(requireContext(), "Preparing navigation...", Toast.LENGTH_SHORT).show();
                RouteNavigationHelper.NavigationResult result =
                        RouteNavigationHelper.startNavigation(requireContext(), selectedRoute);
                handleNavigationResult(result);
            } else {
                Toast.makeText(requireContext(), "Please select a route first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeViewModel() {
        viewModel.getRoutes().observe(getViewLifecycleOwner(), routes -> {
            if (routes == null) return;
            originalRoutes = new ArrayList<>(routes);
            selectFirstValidRouteIfNeeded(originalRoutes);
            requestLocationAndSortRoutes();
        });

        viewModel.getSelectedRouteId().observe(getViewLifecycleOwner(), selectedId -> {
            if (selectedId != null) {
                routeAdapter.setSelectedRouteId(selectedId);
                syncSelectedRouteOnMap();
            }
        });
    }

    private void requestLocationAndSortRoutes() {
        if (!isAdded()) return;
        
        boolean fineGranted = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            fetchAndSortRoutesByLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void fetchAndSortRoutesByLocation() {
        if (!isAdded()) return;

        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (!isAdded() || location == null) {
                            showLocationFallback();
                            return;
                        }
                        applyDistanceSortInBackground(location);
                    })
                    .addOnFailureListener(e -> showLocationFallback());
        } catch (SecurityException e) {
            showLocationFallback();
        }
    }

    private void applyDistanceSortInBackground(Location location) {
        Point userPoint = Point.fromLngLat(location.getLongitude(), location.getLatitude());
        
        backgroundExecutor.execute(() -> {
            List<CuratedRoute> sortedRoutes = new ArrayList<>(originalRoutes);
            // Heavy computation: distanceTo iterates over all geometry points
            Collections.sort(sortedRoutes, (r1, r2) -> 
                    Double.compare(r1.distanceTo(userPoint), r2.distanceTo(userPoint)));

            mainHandler.post(() -> {
                if (!isAdded() || binding == null) return;
                
                routeAdapter.updateRoutes(sortedRoutes);
                binding.tvRoutesSubtitle.setText("Closest routes to you");
                
                if (mapboxHelper != null) {
                    mapboxHelper.animateTo(
                            new com.example.sierra.util.LatLng(location.getLatitude(), location.getLongitude()),
                            13.0
                    );
                }
            });
        });
    }

    private void showLocationFallback() {
        if (!isAdded() || binding == null) return;
        routeAdapter.updateRoutes(originalRoutes);
        binding.tvRoutesSubtitle.setText("Enable location to see routes near you");
    }

    private void selectFirstValidRouteIfNeeded(List<CuratedRoute> routes) {
        if (routes == null || routes.isEmpty() || viewModel.getSelectedRouteId().getValue() != null) {
            return;
        }

        for (CuratedRoute route : routes) {
            if (route.hasValidGeometry()) {
                viewModel.selectRoute(route.getId());
                return;
            }
        }
    }

    private void syncSelectedRouteOnMap() {
        List<CuratedRoute> routes = viewModel.getRoutes().getValue();
        String selectedId = viewModel.getSelectedRouteId().getValue();
        if (routes == null || selectedId == null || mapboxHelper == null) {
            return;
        }

        for (CuratedRoute route : routes) {
            if (route.getId().equals(selectedId)) {
                if (route.hasValidGeometry()) {
                    mapboxHelper.setCuratedSelectedRoute(route.getGeometry());
                    mapboxHelper.zoomToFitPoints(route.getGeometry());
                } else {
                    mapboxHelper.clearCuratedSelectedRoute();
                }
                return;
            }
        }
    }

    private CuratedRoute getSelectedRoute() {
        List<CuratedRoute> routes = viewModel.getRoutes().getValue();
        String selectedId = viewModel.getSelectedRouteId().getValue();
        if (routes == null || selectedId == null) return null;
        for (CuratedRoute route : routes) {
            if (selectedId.equals(route.getId())) return route;
        }
        return null;
    }

    private void handleNavigationResult(RouteNavigationHelper.NavigationResult result) {
        if (result == RouteNavigationHelper.NavigationResult.STARTED) return;

        String message;
        switch (result) {
            case NO_ROUTE_SELECTED: message = "Select a route first."; break;
            case INVALID_GEOMETRY: message = "Route geometry is invalid."; break;
            case NO_NAVIGATION_APP: message = "No navigation app found."; break;
            default: message = "Unable to start navigation."; break;
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (binding != null) binding.mapView.onStart();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (binding != null) binding.mapView.onStop();
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.mapView.onDestroy();
            binding = null;
        }
        mapboxHelper = null;
        super.onDestroyView();
    }
    
    @Override
    public void onDestroy() {
        backgroundExecutor.shutdownNow();
        super.onDestroy();
    }
}