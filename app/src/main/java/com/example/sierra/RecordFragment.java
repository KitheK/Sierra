package com.example.sierra;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.data.repository.ActivityRepository;
import com.example.sierra.service.TrackingService;
import com.example.sierra.util.LatLng;
import com.example.sierra.util.LocationHelper;
import com.example.sierra.util.MapboxHelper;

import java.util.Locale;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mapbox.maps.MapView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecordFragment extends Fragment {

    private boolean isRecording = false;
    private MapView mapView;
    private MapboxHelper mapHelper;
    private TextView tvDuration, tvDistance, tvPace, tvStartLabel, tvGpsStatus;
    private FloatingActionButton fabStartStop;
    private RecyclerView rvActivityChips;
    private LocationHelper locationHelper;
    private TrackingService trackingService;
    private ActivityRepository activityRepository;
    private boolean serviceBound = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final String TRACKING_LINE_ID = "tracking";

    private int selectedChipIndex = 1; // default = Run
    private List<ActivityChip> activityChips;

    static class ActivityChip {
        String name;
        int iconRes;

        ActivityChip(String name, int iconRes) {
            this.name = name;
            this.iconRes = iconRes;
        }
    }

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
                            mapHelper.updateLineData(TRACKING_LINE_ID, path);
                            mapHelper.animateTo(point);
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
        View view = inflater.inflate(R.layout.fragment_record, container, false);

        activityRepository = new ActivityRepository(requireActivity().getApplication());

        mapView = view.findViewById(R.id.map_view);
        mapHelper = new MapboxHelper(mapView);
        mapHelper.initialize(47.6062, -122.3321, 15.0, () ->
            mapHelper.addLineSourceAndLayer(TRACKING_LINE_ID, "#2C5926", 10.0)
        );

        tvDuration = view.findViewById(R.id.tv_duration);
        tvDistance = view.findViewById(R.id.tv_distance);
        tvPace = view.findViewById(R.id.tv_pace);
        tvStartLabel = view.findViewById(R.id.tv_start_label);
        tvGpsStatus = view.findViewById(R.id.tv_gps_status);
        fabStartStop = view.findViewById(R.id.fab_start_stop);
        rvActivityChips = view.findViewById(R.id.rv_activity_chips);

        ImageButton btnSettings = view.findViewById(R.id.btn_settings);
        ImageButton btnLayers = view.findViewById(R.id.btn_layers);

        btnSettings.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.navigation_profile);
            Toast.makeText(getContext(), "Opening Profile Settings", Toast.LENGTH_SHORT).show();
        });

        btnLayers.setOnClickListener(v -> showMapLayersDialog());

        locationHelper = new LocationHelper(requireContext());

        buildActivityChips();
        setupChipRecyclerView();

        fabStartStop.setOnClickListener(v -> toggleRecording());

        centerOnUserLocation();

        return view;
    }

    private void buildActivityChips() {
        activityChips = Arrays.asList(
            new ActivityChip("Walk",  R.drawable.ic_hiking),
            new ActivityChip("Run",   R.drawable.ic_run),
            new ActivityChip("Bike",  R.drawable.ic_bike),
            new ActivityChip("Hike",  R.drawable.ic_nature)
        );
    }

    private void setupChipRecyclerView() {
        rvActivityChips.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvActivityChips.setAdapter(new ChipAdapter());
        updateFabForActivity();
    }

    private void updateFabForActivity() {
        if (isRecording) return;
        ActivityChip selected = activityChips.get(selectedChipIndex);
        fabStartStop.setImageResource(selected.iconRes);
        tvStartLabel.setText("TAP TO " + selected.name.toUpperCase());
    }

    private void showMapLayersDialog() {
        String[] layers = {"Standard", "Outdoors", "Satellite"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Select Map Layer")
                .setItems(layers, (dialog, which) -> {
                    mapHelper.getMapboxMap().loadStyle(
                            which == 0 ? "mapbox://styles/mapbox/standard" :
                            which == 1 ? "mapbox://styles/mapbox/outdoors-v12" :
                                         "mapbox://styles/mapbox/satellite-streets-v12",
                            style -> mapHelper.addLineSourceAndLayer(TRACKING_LINE_ID, "#2C5926", 10.0)
                    );
                })
                .show();
    }

    private void centerOnUserLocation() {
        if (LocationHelper.hasLocationPermission(requireContext())) {
            tvGpsStatus.setText("GPS READY");
            locationHelper.getLastKnownLocation(new LocationHelper.LocationListener() {
                @Override
                public void onLocationReceived(LatLng point) {
                    if (mapHelper != null) {
                        mapHelper.animateTo(point);
                        tvGpsStatus.setText("GPS STRONG");
                    }
                }

                @Override
                public void onLocationError(String error) {
                    tvGpsStatus.setText("GPS SEARCHING");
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
        tvStartLabel.setText("RECORDING...");
        fabStartStop.setImageResource(R.drawable.ic_stop);
        fabStartStop.setBackgroundTintList(
                ContextCompat.getColorStateList(requireContext(), R.color.error_red));

        Intent serviceIntent = new Intent(requireContext(), TrackingService.class);
        requireContext().startService(serviceIntent);
        requireContext().bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void stopRecording() {
        if (serviceBound && trackingService != null) {
            long duration = trackingService.getElapsedTimeMillis();
            double distance = trackingService.getTotalDistanceMeters();
            List<LatLng> path = trackingService.getPathPoints();

            if (distance > 10) {
                showSaveAndPublishDialog(duration, distance, path);
            } else {
                Toast.makeText(getContext(), "Activity too short to save", Toast.LENGTH_SHORT).show();
                finalizeStop();
            }
        } else {
            finalizeStop();
        }
    }

    private void showSaveAndPublishDialog(long duration, double distance, List<LatLng> path) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Save & Publish")
                .setMessage("Great job! Do you want to save this activity and publish it as a route?")
                .setPositiveButton("Save & Publish", (dialog, which) -> {
                    saveAndNavigateToPublish(duration, distance, path);
                    finalizeStop();
                })
                .setNegativeButton("Discard", (dialog, which) -> finalizeStop())
                .setCancelable(false)
                .show();
    }

    private void saveAndNavigateToPublish(long duration, double distance, List<LatLng> path) {
        ActivityEntity activity = new ActivityEntity();
        activity.durationMillis = duration;
        activity.distanceMeters = distance;
        activity.startTime = System.currentTimeMillis() - duration;
        activity.endTime = System.currentTimeMillis();

        String type = activityChips.get(selectedChipIndex).name;
        activity.activityType = type;

        if (!path.isEmpty()) {
            activity.startLat = path.get(0).latitude;
            activity.startLng = path.get(0).longitude;
            activity.pathJson = Converters.fromLatLngList(path);
        }

        activityRepository.insert(activity, id -> {
            mainHandler.post(() -> {
                if (getActivity() != null) {
                    Intent intent = new Intent(getActivity(), CreateRouteActivity.class);
                    intent.putExtra(CreateRouteActivity.EXTRA_RECORDED_PATH, activity.pathJson);
                    intent.putExtra(CreateRouteActivity.EXTRA_DURATION_MS, duration);
                    intent.putExtra(CreateRouteActivity.EXTRA_DISTANCE_M, distance);
                    intent.putExtra(CreateRouteActivity.EXTRA_ACTIVITY_TYPE, type);
                    intent.putExtra(CreateRouteActivity.EXTRA_ACTIVITY_ID, id);
                    startActivity(intent);
                }
            });
        });
    }

    private void finalizeStop() {
        isRecording = false;
        fabStartStop.setBackgroundTintList(
                ContextCompat.getColorStateList(requireContext(), R.color.primary));
        updateFabForActivity();

        if (serviceBound && trackingService != null) {
            trackingService.stopTracking();
            try {
                requireContext().unbindService(serviceConnection);
            } catch (Exception ignored) { }
            serviceBound = false;
        }

        resetStats();
        if (mapHelper != null) {
            mapHelper.updateLineData(TRACKING_LINE_ID, new ArrayList<>());
        }
    }

    private void updateUI(long elapsedMs, double distanceMeters, double paceMinPerKm) {
        if (tvDuration != null) tvDuration.setText(LocationHelper.formatDuration(elapsedMs));
        if (tvDistance != null) {
            tvDistance.setText(String.format(Locale.US, "%.2f km", distanceMeters / 1000.0));
        }
        if (tvPace != null) tvPace.setText(LocationHelper.formatPace(paceMinPerKm));
    }

    private void resetStats() {
        if (tvDuration != null) tvDuration.setText("00:00:00");
        if (tvDistance != null) tvDistance.setText("0.00 km");
        if (tvPace != null) tvPace.setText("0'00\"");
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

    /* ──────────────────── Chip Adapter ──────────────────── */

    private class ChipAdapter extends RecyclerView.Adapter<ChipAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_filter_chip, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            ActivityChip chip = activityChips.get(position);
            boolean selected = position == selectedChipIndex;

            holder.tvText.setText(chip.name);
            holder.ivIcon.setImageResource(chip.iconRes);

            if (selected) {
                holder.container.setBackgroundResource(R.drawable.bg_chip_selected);
                holder.tvText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
                holder.ivIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
            } else {
                holder.container.setBackgroundResource(R.drawable.bg_chip_unselected);
                holder.tvText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_light));
                holder.ivIcon.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_light));
            }

            holder.container.setOnClickListener(v -> {
                if (isRecording) return;
                int prev = selectedChipIndex;
                selectedChipIndex = holder.getAdapterPosition();
                notifyItemChanged(prev);
                notifyItemChanged(selectedChipIndex);
                updateFabForActivity();
            });
        }

        @Override
        public int getItemCount() {
            return activityChips.size();
        }

        class VH extends RecyclerView.ViewHolder {
            LinearLayout container;
            ImageView ivIcon;
            TextView tvText;

            VH(@NonNull View itemView) {
                super(itemView);
                container = itemView.findViewById(R.id.chip_container);
                ivIcon = itemView.findViewById(R.id.chip_icon);
                tvText = itemView.findViewById(R.id.chip_text);
            }
        }
    }
}
