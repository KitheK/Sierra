package com.example.sierra;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.example.sierra.data.repository.CuratedRoutesRepository;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.data.repository.TilequeryRoutesRepository;
import com.example.sierra.model.TilesetRouteItem;
import com.example.sierra.ui.RoutePolylinePreviewView;
import com.example.sierra.util.CuratedToTilesetMapper;
import com.example.sierra.util.RouteTagHelper;
import com.example.sierra.util.DistanceFormat;
import com.example.sierra.util.ElevationFormat;
import com.example.sierra.util.LatLng;
import com.example.sierra.util.LocationHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;

public class HomeFragment extends Fragment {
    private static final String TAG = "HomeFragment";
    private int selectedChipIndex = 0;
    private String selectedDifficulty = "All";
    /** "All" or a tag label matching {@link RouteTagHelper} output (e.g. Lake, Forest). */
    private String selectedTag = "All";
    private String searchQuery = "";
    private TextView tvLocation;
    private MaterialCardView floatingSearchCard;
    private MaterialCardView floatingFilterCard;
    private EditText floatingSearchInput;
    private LinearLayout filterAll;
    private LinearLayout filterEasy;
    private LinearLayout filterModerate;
    private LinearLayout filterHard;
    private TextView tvFilterAll;
    private TextView tvFilterEasy;
    private TextView tvFilterModerate;
    private TextView tvFilterHard;
    private LinearLayout filterTagAll;
    private LinearLayout filterTagLake;
    private LinearLayout filterTagForest;
    private LinearLayout filterTagPark;
    private LinearLayout filterTagSummit;
    private LinearLayout filterTagUrban;
    private TextView tvFilterTagAll;
    private TextView tvFilterTagLake;
    private TextView tvFilterTagForest;
    private TextView tvFilterTagPark;
    private TextView tvFilterTagSummit;
    private TextView tvFilterTagUrban;
    private final List<TilesetRouteItem> tilesetRoutes = new ArrayList<>();
    /** Kelowna-region closed loops ≥5 km, activity Running (pedestrian tileset). */
    private final List<TilesetRouteItem> kelownaLoopRuns = new ArrayList<>();
    private FeaturedAdapter kelownaLoopsAdapter;
    /** Kelowna-region closed loops ≥5 km, activity Cycling (cycle tileset). */
    private final List<TilesetRouteItem> kelownaLoopCycles = new ArrayList<>();
    private FeaturedAdapter kelownaCyclesAdapter;
    /** Current filtered discovery list for Featured “See all”. */
    private final List<TilesetRouteItem> lastFeaturedRoutesForSeeAll = new ArrayList<>();
    private final Set<String> savedDiscoveryIds = new HashSet<>();
    private TilequeryRoutesRepository tilequeryRoutesRepository;
    private RouteRepository routeRepository;
    private double discoveryLat = 49.2827;
    private double discoveryLng = -123.1207;

    private final ExecutorService backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvLocation = view.findViewById(R.id.tv_location);
        tilequeryRoutesRepository = new TilequeryRoutesRepository(requireContext());
        routeRepository = new RouteRepository(requireActivity().getApplication());
        
        routeRepository.getSavedDiscoverySourceIds().observe(getViewLifecycleOwner(), ids -> {
            savedDiscoveryIds.clear();
            if (ids != null) {
                for (String s : ids) {
                    if (s != null) {
                        savedDiscoveryIds.add(s);
                    }
                }
            }
            renderRouteSections();
            if (kelownaLoopsAdapter != null) {
                kelownaLoopsAdapter.notifyDataSetChanged();
            }
            if (kelownaCyclesAdapter != null) {
                kelownaCyclesAdapter.notifyDataSetChanged();
            }
        });
        
        floatingSearchCard = view.findViewById(R.id.card_floating_search);
        floatingFilterCard = view.findViewById(R.id.card_floating_filter);
        floatingSearchInput = view.findViewById(R.id.et_floating_search);
        filterAll = view.findViewById(R.id.chip_filter_all);
        filterEasy = view.findViewById(R.id.chip_filter_easy);
        filterModerate = view.findViewById(R.id.chip_filter_moderate);
        filterHard = view.findViewById(R.id.chip_filter_hard);
        tvFilterAll = view.findViewById(R.id.tv_filter_all);
        tvFilterEasy = view.findViewById(R.id.tv_filter_easy);
        tvFilterModerate = view.findViewById(R.id.tv_filter_moderate);
        tvFilterHard = view.findViewById(R.id.tv_filter_hard);
        filterTagAll = view.findViewById(R.id.chip_filter_tag_all);
        filterTagLake = view.findViewById(R.id.chip_filter_tag_lake);
        filterTagForest = view.findViewById(R.id.chip_filter_tag_forest);
        filterTagPark = view.findViewById(R.id.chip_filter_tag_park);
        filterTagSummit = view.findViewById(R.id.chip_filter_tag_summit);
        filterTagUrban = view.findViewById(R.id.chip_filter_tag_urban);
        tvFilterTagAll = view.findViewById(R.id.tv_filter_tag_all);
        tvFilterTagLake = view.findViewById(R.id.tv_filter_tag_lake);
        tvFilterTagForest = view.findViewById(R.id.tv_filter_tag_forest);
        tvFilterTagPark = view.findViewById(R.id.tv_filter_tag_park);
        tvFilterTagSummit = view.findViewById(R.id.tv_filter_tag_summit);
        tvFilterTagUrban = view.findViewById(R.id.tv_filter_tag_urban);

        resolveUserLocation();
        setupChips(view);
        setupTopActions(view);
        setupFloatingControls(view);
        setupFeaturedSeeAll(view);
        
        backgroundExecutor.execute(() -> {
            List<TilesetRouteItem> curated = CuratedToTilesetMapper.toTilesetItems(
                    new CuratedRoutesRepository(requireContext()).getCuratedRoutes());
            mainHandler.post(() -> {
                if (isAdded()) {
                    tilesetRoutes.clear();
                    tilesetRoutes.addAll(curated);
                    renderRouteSections();
                    requestTilequeryRoutes();
                }
            });
        });

        requestKelownaLongLoopRuns();
        requestKelownaLongLoopCycles();

        return view;
    }

    private void setupFeaturedSeeAll(View root) {
        View btn = root.findViewById(R.id.btn_see_all_featured);
        if (btn == null) {
            return;
        }
        btn.setOnClickListener(v -> {
            String areaLabel = tvLocation != null && tvLocation.getText() != null
                    ? tvLocation.getText().toString()
                    : "Discovery";
            startActivity(TilesetDiscoveryRoutesActivity.newIntent(
                    requireContext(),
                    "Featured routes",
                    areaLabel,
                    new ArrayList<>(lastFeaturedRoutesForSeeAll)));
        });
    }

    private void requestKelownaLongLoopRuns() {
        tilequeryRoutesRepository.fetchKelownaLongLoopRuns(new TilequeryRoutesRepository.Callback() {
            @Override
            public void onSuccess(List<TilesetRouteItem> routes) {
                if (!isAdded()) {
                    return;
                }
                kelownaLoopRuns.clear();
                if (routes != null) {
                    kelownaLoopRuns.addAll(routes);
                }
                View v = getView();
                if (v != null) {
                    bindKelownaLoopSection(v);
                }
            }

            @Override
            public void onFailure(String message) {
                if (!isAdded()) {
                    return;
                }
                Log.w(TAG, "Kelowna loop runs: " + message);
                kelownaLoopRuns.clear();
                View v = getView();
                if (v != null) {
                    bindKelownaLoopSection(v);
                }
            }
        });
    }

    private void requestKelownaLongLoopCycles() {
        tilequeryRoutesRepository.fetchKelownaLongLoopCycles(new TilequeryRoutesRepository.Callback() {
            @Override
            public void onSuccess(List<TilesetRouteItem> routes) {
                if (!isAdded()) {
                    return;
                }
                kelownaLoopCycles.clear();
                if (routes != null) {
                    kelownaLoopCycles.addAll(routes);
                }
                View v = getView();
                if (v != null) {
                    bindKelownaCycleSection(v);
                }
            }

            @Override
            public void onFailure(String message) {
                if (!isAdded()) {
                    return;
                }
                Log.w(TAG, "Kelowna cycle loops: " + message);
                kelownaLoopCycles.clear();
                View v = getView();
                if (v != null) {
                    bindKelownaCycleSection(v);
                }
            }
        });
    }

    private void bindKelownaCycleSection(View root) {
        if (!isAdded() || root == null) {
            return;
        }
        View section = root.findViewById(R.id.section_kelowna_cycle_loops);
        RecyclerView rv = root.findViewById(R.id.rv_kelowna_cycle_loops);
        if (section == null || rv == null) {
            return;
        }
        if (kelownaLoopCycles.isEmpty()) {
            section.setVisibility(View.GONE);
            kelownaCyclesAdapter = null;
            rv.setAdapter(null);
            return;
        }
        section.setVisibility(View.VISIBLE);
        kelownaCyclesAdapter = new FeaturedAdapter(kelownaLoopCycles, "Kelowna, BC");
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(kelownaCyclesAdapter);
        rv.setHasFixedSize(true);
        rv.setItemAnimator(null);
        rv.setNestedScrollingEnabled(false);
    }

    private void bindKelownaLoopSection(View root) {
        if (!isAdded() || root == null) {
            return;
        }
        View section = root.findViewById(R.id.section_kelowna_loops);
        RecyclerView rv = root.findViewById(R.id.rv_kelowna_loop_runs);
        if (section == null || rv == null) {
            return;
        }
        if (kelownaLoopRuns.isEmpty()) {
            section.setVisibility(View.GONE);
            kelownaLoopsAdapter = null;
            rv.setAdapter(null);
            return;
        }
        section.setVisibility(View.VISIBLE);
        kelownaLoopsAdapter = new FeaturedAdapter(kelownaLoopRuns, "Kelowna, BC");
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(kelownaLoopsAdapter);
        rv.setHasFixedSize(true);
        rv.setItemAnimator(null);
        rv.setNestedScrollingEnabled(false);
    }

    private void setupTopActions(View root) {
        View btnFilter = root.findViewById(R.id.btn_filter);
        View btnSearch = root.findViewById(R.id.btn_search);
        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> {
                if (floatingFilterCard.getVisibility() == View.VISIBLE) {
                    floatingFilterCard.setVisibility(View.GONE);
                } else {
                    floatingFilterCard.setVisibility(View.VISIBLE);
                    floatingSearchCard.setVisibility(View.GONE);
                }
            });
        }
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> {
                if (floatingSearchCard.getVisibility() == View.VISIBLE) {
                    floatingSearchCard.setVisibility(View.GONE);
                } else {
                    floatingSearchCard.setVisibility(View.VISIBLE);
                    floatingFilterCard.setVisibility(View.GONE);
                    floatingSearchInput.requestFocus();
                }
            });
        }
    }

    private void setupFloatingControls(View root) {
        ImageButton closeSearch = root.findViewById(R.id.btn_close_search);
        if (closeSearch != null) {
            closeSearch.setOnClickListener(v -> {
                searchQuery = "";
                floatingSearchInput.setText("");
                floatingSearchCard.setVisibility(View.GONE);
                renderRouteSections();
            });
        }

        if (floatingSearchInput != null) {
            floatingSearchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s == null ? "" : s.toString().trim();
                    renderRouteSections();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        filterAll.setOnClickListener(v -> {
            selectedDifficulty = "All";
            updateDifficultyChipStyles();
            renderRouteSections();
        });
        filterEasy.setOnClickListener(v -> {
            selectedDifficulty = "Easy";
            updateDifficultyChipStyles();
            renderRouteSections();
        });
        filterModerate.setOnClickListener(v -> {
            selectedDifficulty = "Moderate";
            updateDifficultyChipStyles();
            renderRouteSections();
        });
        filterHard.setOnClickListener(v -> {
            selectedDifficulty = "Hard";
            updateDifficultyChipStyles();
            renderRouteSections();
        });
        updateDifficultyChipStyles();

        if (filterTagAll != null) {
            filterTagAll.setOnClickListener(v -> {
                selectedTag = "All";
                updateTagChipStyles();
                renderRouteSections();
            });
        }
        if (filterTagLake != null) {
            filterTagLake.setOnClickListener(v -> {
                selectedTag = "Lake";
                updateTagChipStyles();
                renderRouteSections();
            });
        }
        if (filterTagForest != null) {
            filterTagForest.setOnClickListener(v -> {
                selectedTag = "Forest";
                updateTagChipStyles();
                renderRouteSections();
            });
        }
        if (filterTagPark != null) {
            filterTagPark.setOnClickListener(v -> {
                selectedTag = "Park";
                updateTagChipStyles();
                renderRouteSections();
            });
        }
        if (filterTagSummit != null) {
            filterTagSummit.setOnClickListener(v -> {
                selectedTag = "Summit";
                updateTagChipStyles();
                renderRouteSections();
            });
        }
        if (filterTagUrban != null) {
            filterTagUrban.setOnClickListener(v -> {
                selectedTag = "Urban";
                updateTagChipStyles();
                renderRouteSections();
            });
        }
        updateTagChipStyles();
    }

    private void updateTagChipStyles() {
        applyDifficultyChipState(filterTagAll, tvFilterTagAll, "All".equalsIgnoreCase(selectedTag));
        applyDifficultyChipState(filterTagLake, tvFilterTagLake, "Lake".equalsIgnoreCase(selectedTag));
        applyDifficultyChipState(filterTagForest, tvFilterTagForest, "Forest".equalsIgnoreCase(selectedTag));
        applyDifficultyChipState(filterTagPark, tvFilterTagPark, "Park".equalsIgnoreCase(selectedTag));
        applyDifficultyChipState(filterTagSummit, tvFilterTagSummit, "Summit".equalsIgnoreCase(selectedTag));
        applyDifficultyChipState(filterTagUrban, tvFilterTagUrban, "Urban".equalsIgnoreCase(selectedTag));
    }

    private void updateDifficultyChipStyles() {
        applyDifficultyChipState(filterAll, tvFilterAll, "All".equalsIgnoreCase(selectedDifficulty));
        applyDifficultyChipState(filterEasy, tvFilterEasy, "Easy".equalsIgnoreCase(selectedDifficulty));
        applyDifficultyChipState(filterModerate, tvFilterModerate, "Moderate".equalsIgnoreCase(selectedDifficulty));
        applyDifficultyChipState(filterHard, tvFilterHard, "Hard".equalsIgnoreCase(selectedDifficulty));
    }

    private void applyDifficultyChipState(LinearLayout chip, TextView label, boolean selected) {
        if (chip == null || label == null) return;
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        label.setTextColor(ContextCompat.getColor(requireContext(), selected ? R.color.white : R.color.text_light));
    }

    // ──────────────────────────── Location ────────────────────────────

    private void resolveUserLocation() {
        if (!LocationHelper.hasLocationPermission(requireContext())) {
            tvLocation.setText("Enable Location");
            return;
        }

        LocationHelper helper = new LocationHelper(requireContext());
        helper.getLastKnownLocation(new LocationHelper.LocationListener() {
            @Override
            public void onLocationReceived(LatLng point) {
                if (!isAdded()) return;
                discoveryLat = point.latitude;
                discoveryLng = point.longitude;
                Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
                try {
                    List<Address> addresses = geocoder.getFromLocation(point.latitude, point.longitude, 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address addr = addresses.get(0);
                        String city = addr.getLocality();
                        String state = addr.getAdminArea();
                        if (city != null && state != null) {
                            tvLocation.setText(city + ", " + state);
                        } else if (city != null) {
                            tvLocation.setText(city);
                        } else if (addr.getSubAdminArea() != null) {
                            tvLocation.setText(addr.getSubAdminArea());
                        }
                    }
                } catch (IOException ignored) { }
                requestTilequeryRoutes();
            }

            @Override
            public void onLocationError(String error) { }
        });
    }

    private void requestTilequeryRoutes() {
        if (tilequeryRoutesRepository == null || !isAdded()) return;
        tilequeryRoutesRepository.fetchNearbyRoutes(
                discoveryLat,
                discoveryLng,
                TilequeryRoutesRepository.DEFAULT_RADIUS_METERS,
                new TilequeryRoutesRepository.Callback() {
                    @Override
                    public void onSuccess(List<TilesetRouteItem> routes) {
                        if (!isAdded()) return;
                        if (routes != null && !routes.isEmpty()) {
                            tilesetRoutes.clear();
                            tilesetRoutes.addAll(routes);
                        }
                        renderRouteSections();
                    }

                    @Override
                    public void onFailure(String message) {
                        if (!isAdded()) return;
                        renderRouteSections();
                    }
                });
    }

    // ──────────────────────────── Filter Chips ────────────────────────────

    private void setupChips(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_chips);
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        List<ChipItem> chips = new ArrayList<>();
        chips.add(new ChipItem("Hiking", R.drawable.ic_hiking));
        chips.add(new ChipItem("Cycling", R.drawable.ic_bike));
        chips.add(new ChipItem("Running", R.drawable.ic_run));
        chips.add(new ChipItem("Parks", R.drawable.ic_nature));

        rv.setNestedScrollingEnabled(false);
        rv.setAdapter(new ChipAdapter(chips));
    }

    private void renderRouteSections() {
        if (!isAdded() || getView() == null) return;
        
        backgroundExecutor.execute(() -> {
            List<TilesetRouteItem> filtered = new ArrayList<>();
            for (TilesetRouteItem route : tilesetRoutes) {
                if (matchesFilters(route)) {
                    filtered.add(route);
                }
            }
            
            mainHandler.post(() -> {
                if (isAdded() && getView() != null) {
                    lastFeaturedRoutesForSeeAll.clear();
                    lastFeaturedRoutesForSeeAll.addAll(filtered);
                    setupFeaturedRoutes(getView(), filtered);
                    setupTrendingRoutes(getView(), LayoutInflater.from(requireContext()), filtered);
                    View seeAll = getView().findViewById(R.id.btn_see_all_featured);
                    if (seeAll != null) {
                        boolean has = !lastFeaturedRoutesForSeeAll.isEmpty();
                        seeAll.setEnabled(has);
                        seeAll.setAlpha(has ? 1f : 0.45f);
                    }
                }
            });
        });
    }

    static class ChipItem {
        String label;
        int icon;
        ChipItem(String label, int icon) { this.label = label; this.icon = icon; }
    }

    class ChipAdapter extends RecyclerView.Adapter<ChipAdapter.VH> {
        private final List<ChipItem> items;
        ChipAdapter(List<ChipItem> items) { this.items = items; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filter_chip, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            ChipItem chip = items.get(pos);
            h.text.setText(chip.label);
            h.icon.setImageResource(chip.icon);

            boolean selected = pos == selectedChipIndex;
            h.container.setBackgroundResource(selected ? R.drawable.bg_quick_filter_selected : R.drawable.bg_quick_filter_unselected);
            int textColor = ContextCompat.getColor(h.itemView.getContext(), selected ? R.color.white : R.color.slate_500);
            h.text.setTextColor(textColor);
            h.icon.setImageTintList(ColorStateList.valueOf(textColor));

            h.container.setOnClickListener(v -> {
                int old = selectedChipIndex;
                selectedChipIndex = h.getAdapterPosition();
                notifyItemChanged(old);
                notifyItemChanged(selectedChipIndex);
                renderRouteSections();
            });
        }

        @Override
        public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            LinearLayout container;
            ImageView icon;
            TextView text;
            VH(View v) {
                super(v);
                container = v.findViewById(R.id.chip_container);
                icon = v.findViewById(R.id.chip_icon);
                text = v.findViewById(R.id.chip_text);
            }
        }
    }

    // ──────────────────────────── Featured Routes ────────────────────────────

    private void setupFeaturedRoutes(View root, List<TilesetRouteItem> routes) {
        RecyclerView rv = root.findViewById(R.id.rv_featured);
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rv.setNestedScrollingEnabled(false);
        rv.setAdapter(new FeaturedAdapter(routes));
    }

    class FeaturedAdapter extends RecyclerView.Adapter<FeaturedAdapter.VH> {
        private final List<TilesetRouteItem> routes;
        @Nullable
        private final String detailsLocationLabelOverride;

        FeaturedAdapter(List<TilesetRouteItem> routes) {
            this(routes, null);
        }

        FeaturedAdapter(List<TilesetRouteItem> routes, @Nullable String detailsLocationLabelOverride) {
            this.routes = routes;
            this.detailsLocationLabelOverride = detailsLocationLabelOverride;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_route, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            TilesetRouteItem r = routes.get(pos);
            h.name.setText(r.name);
            h.difficulty.setText(r.difficulty != null ? r.difficulty.toUpperCase(Locale.US) : "");
            h.distance.setText(DistanceFormat.formatKm(r.distanceMeters));
            h.elevation.setText(ElevationFormat.formatGainLabel(r.elevationGainMeters));
            h.rating.setText(String.format(Locale.US, "%.1f", r.rating));
            h.routePreview.setRouteGeometryGeoJson(r.geometryGeoJson);

            boolean fav = savedDiscoveryIds.contains(r.id);
            h.btnFavorite.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            h.btnFavorite.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(h.itemView.getContext(), fav ? R.color.primary : R.color.slate_400)));
            
            h.btnFavorite.setOnClickListener(v -> {
                boolean nowLiked = !savedDiscoveryIds.contains(r.id);
                routeRepository.setDiscoveryRouteSaved(r, nowLiked);
                Toast.makeText(requireContext(),
                        nowLiked ? "Saved to My Routes" : "Removed from My Routes",
                        Toast.LENGTH_SHORT).show();
            });

            String areaLabel = detailsLocationLabelOverride != null
                    ? detailsLocationLabelOverride
                    : (tvLocation != null && tvLocation.getText() != null
                            ? tvLocation.getText().toString()
                            : "Discovery");
            h.itemView.setOnClickListener(v ->
                    startActivity(RouteDetailsActivity.newIntentForTilesetRoute(requireContext(), r, areaLabel)));
        }

        @Override
        public int getItemCount() { return routes.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, difficulty, distance, elevation, rating;
            RoutePolylinePreviewView routePreview;
            ImageView btnFavorite;
            VH(View v) {
                super(v);
                name = v.findViewById(R.id.tv_route_name);
                difficulty = v.findViewById(R.id.tv_difficulty);
                distance = v.findViewById(R.id.tv_distance);
                elevation = v.findViewById(R.id.tv_elevation);
                rating = v.findViewById(R.id.tv_rating);
                routePreview = v.findViewById(R.id.route_preview);
                btnFavorite = v.findViewById(R.id.btn_favorite_featured);
            }
        }
    }

    // ──────────────────────────── Trending Routes ────────────────────────────

    private void setupTrendingRoutes(View root, LayoutInflater inflater, List<TilesetRouteItem> routes) {
        LinearLayout container = root.findViewById(R.id.trending_container);
        container.removeAllViews();

        for (TilesetRouteItem route : routes) {
            View card = inflater.inflate(R.layout.item_trending_route, container, false);

            ((TextView) card.findViewById(R.id.tv_route_name)).setText(route.name);
            String desc = route.description != null && !route.description.isEmpty()
                    ? route.description
                    : DistanceFormat.formatKm(route.distanceMeters) + " · " + route.activityType;
            ((TextView) card.findViewById(R.id.tv_route_description)).setText(desc);
            ((TextView) card.findViewById(R.id.tv_distance)).setText(DistanceFormat.formatKm(route.distanceMeters));
            TextView tvDiff = card.findViewById(R.id.tv_difficulty);
            tvDiff.setText(route.difficulty != null ? route.difficulty : "");
            tvDiff.setTextColor(ContextCompat.getColor(requireContext(), difficultyColorRes(route.difficulty)));
            ((TextView) card.findViewById(R.id.tv_est_time)).setText(formatDuration(route.estimatedMinutes));

            RoutePolylinePreviewView thumb = card.findViewById(R.id.route_thumbnail);
            thumb.setRouteGeometryGeoJson(route.geometryGeoJson);

            ImageView heart = card.findViewById(R.id.btn_favorite);
            boolean isFav = savedDiscoveryIds.contains(route.id);
            heart.setImageResource(isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            heart.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), isFav ? R.color.primary : R.color.slate_400)));

            heart.setOnClickListener(v -> {
                boolean nowLiked = !savedDiscoveryIds.contains(route.id);
                heart.setImageResource(nowLiked ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
                heart.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), nowLiked ? R.color.primary : R.color.slate_400)));
                routeRepository.setDiscoveryRouteSaved(route, nowLiked);
                Toast.makeText(requireContext(),
                        nowLiked ? "Saved to My Routes" : "Removed from My Routes",
                        Toast.LENGTH_SHORT).show();
            });

            String areaLabel = tvLocation != null && tvLocation.getText() != null
                    ? tvLocation.getText().toString()
                    : "Discovery";
            card.setOnClickListener(v ->
                    startActivity(RouteDetailsActivity.newIntentForTilesetRoute(requireContext(), route, areaLabel)));

            container.addView(card);
        }
    }

    private static String formatDuration(int estimatedMinutes) {
        if (estimatedMinutes <= 0) return "—";
        if (estimatedMinutes < 60) return estimatedMinutes + "m";
        int h = estimatedMinutes / 60;
        int m = estimatedMinutes % 60;
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }

    private static int difficultyColorRes(@Nullable String difficulty) {
        if (difficulty == null) return R.color.primary;
        switch (difficulty.trim().toLowerCase(Locale.US)) {
            case "easy": return R.color.difficulty_easy;
            case "hard": return R.color.error_red;
            default: return R.color.primary;
        }
    }

    private boolean matchesFilters(TilesetRouteItem route) {
        if (route == null) return false;
        if (!matchesActivityType(route)) return false;
        if (!"All".equalsIgnoreCase(selectedDifficulty)
                && (route.difficulty == null || !selectedDifficulty.equalsIgnoreCase(route.difficulty))) {
            return false;
        }
        if (selectedTag != null && !"All".equalsIgnoreCase(selectedTag)) {
            List<String> derived = RouteTagHelper.deriveTagsForTileset(route);
            boolean match = false;
            for (String t : derived) {
                if (t != null && t.equalsIgnoreCase(selectedTag)) {
                    match = true;
                    break;
                }
            }
            if (!match) return false;
        }
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String q = searchQuery.trim().toLowerCase(Locale.US);
            String name = route.name == null ? "" : route.name.toLowerCase(Locale.US);
            String desc = route.description == null ? "" : route.description.toLowerCase(Locale.US);
            return name.contains(q) || desc.contains(q);
        }
        return true;
    }

    private boolean matchesActivityType(TilesetRouteItem route) {
        String selectedChip = new String[]{"Hiking", "Cycling", "Running", "Parks"}[selectedChipIndex];
        String routeActivityType = route.activityType;
        if (routeActivityType == null) routeActivityType = "";
        String type = routeActivityType.toLowerCase(Locale.US);
        switch (selectedChip) {
            case "Hiking":
                return type.contains("hike") || type.contains("walk") || type.contains("pedestrian");
            case "Cycling":
                return type.contains("bike") || type.contains("cycle");
            case "Running":
                return type.contains("run") || type.contains("jog") || type.contains("pedestrian");
            case "Parks":
                String n = (route.name != null ? route.name : "") + " "
                        + (route.description != null ? route.description : "");
                return n.toLowerCase(Locale.US).contains("park");
            default:
                return true;
        }
    }

    @Override
    public void onDestroy() {
        backgroundExecutor.shutdownNow();
        super.onDestroy();
    }
}