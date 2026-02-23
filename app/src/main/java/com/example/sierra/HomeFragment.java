package com.example.sierra;

import android.content.res.ColorStateList;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.util.LocationHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private int selectedChipIndex = 0;
    private TextView tvLocation;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvLocation = view.findViewById(R.id.tv_location);

        resolveUserLocation();
        setupChips(view);
        setupFeaturedRoutes(view);
        setupTrendingRoutes(view, inflater);

        return view;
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
            public void onLocationReceived(com.example.sierra.util.LatLng point) {
                if (!isAdded()) return;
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
            }

            @Override
            public void onLocationError(String error) { }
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
        chips.add(new ChipItem("Camping", R.drawable.ic_nature));

        rv.setAdapter(new ChipAdapter(chips));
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
            h.container.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            int textColor = ContextCompat.getColor(h.itemView.getContext(), selected ? R.color.white : R.color.text_light);
            h.text.setTextColor(textColor);
            h.icon.setImageTintList(ColorStateList.valueOf(textColor));

            h.container.setOnClickListener(v -> {
                int old = selectedChipIndex;
                selectedChipIndex = h.getAdapterPosition();
                notifyItemChanged(old);
                notifyItemChanged(selectedChipIndex);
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

    private void setupFeaturedRoutes(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_featured);
        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        List<MockRoute> routes = new ArrayList<>();
        routes.add(new MockRoute("Discovery Park Loop", "MODERATE", "4.5 mi", "240 ft gain", 4.9f));
        routes.add(new MockRoute("Lake Union Trail", "EASY", "6.2 mi", "80 ft gain", 4.7f));
        routes.add(new MockRoute("Rattlesnake Ridge", "HARD", "5.8 mi", "1,460 ft gain", 4.8f));
        routes.add(new MockRoute("Carkeek Park Out & Back", "EASY", "3.1 mi", "120 ft gain", 4.5f));

        rv.setAdapter(new FeaturedAdapter(routes));
    }

    class FeaturedAdapter extends RecyclerView.Adapter<FeaturedAdapter.VH> {
        private final List<MockRoute> routes;
        FeaturedAdapter(List<MockRoute> routes) { this.routes = routes; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured_route, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            MockRoute r = routes.get(pos);
            h.name.setText(r.name);
            h.difficulty.setText(r.difficulty);
            h.distance.setText(r.distance);
            h.elevation.setText(r.elevation);
            h.rating.setText(String.valueOf(r.rating));

            int[] mapColors = {0xFFDCEADB, 0xFFD4E4E8, 0xFFE8DED4, 0xFFDBE3EA};
            h.mapPlaceholder.setBackgroundColor(mapColors[pos % mapColors.length]);
        }

        @Override
        public int getItemCount() { return routes.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, difficulty, distance, elevation, rating;
            View mapPlaceholder;
            VH(View v) {
                super(v);
                name = v.findViewById(R.id.tv_route_name);
                difficulty = v.findViewById(R.id.tv_difficulty);
                distance = v.findViewById(R.id.tv_distance);
                elevation = v.findViewById(R.id.tv_elevation);
                rating = v.findViewById(R.id.tv_rating);
                mapPlaceholder = v.findViewById(R.id.map_placeholder);
            }
        }
    }

    // ──────────────────────────── Trending Routes ────────────────────────────

    private void setupTrendingRoutes(View root, LayoutInflater inflater) {
        LinearLayout container = root.findViewById(R.id.trending_container);

        List<MockTrendingRoute> trending = new ArrayList<>();
        trending.add(new MockTrendingRoute("Interlaken Trail", "Scenic forest in the city heart", "2.8 mi", "Moderate", "1h 15m", true));
        trending.add(new MockTrendingRoute("Arboretum Loop", "Botanic beauty and water views", "3.5 mi", "Easy", "1h 45m", false));
        trending.add(new MockTrendingRoute("Alki Beach Run", "Iconic skyline and beach views", "5.0 mi", "Easy", "45m", false));
        trending.add(new MockTrendingRoute("Burke-Gilman Trail", "Waterfront path through the city", "8.2 mi", "Moderate", "2h 30m", false));
        trending.add(new MockTrendingRoute("Green Lake Loop", "Flat lakeside loop for all levels", "2.8 mi", "Easy", "55m", true));

        int[] thumbColors = {0xFFD4E4E8, 0xFFDCEADB, 0xFFE8DED4, 0xFFDBE3EA, 0xFFD4E4E8};

        for (int i = 0; i < trending.size(); i++) {
            MockTrendingRoute t = trending.get(i);
            View card = inflater.inflate(R.layout.item_trending_route, container, false);

            ((TextView) card.findViewById(R.id.tv_route_name)).setText(t.name);
            ((TextView) card.findViewById(R.id.tv_route_description)).setText(t.description);
            ((TextView) card.findViewById(R.id.tv_distance)).setText(t.distance);
            ((TextView) card.findViewById(R.id.tv_difficulty)).setText(t.difficulty);
            ((TextView) card.findViewById(R.id.tv_est_time)).setText(t.time);

            card.findViewById(R.id.route_thumbnail).setBackgroundColor(thumbColors[i % thumbColors.length]);

            ImageView heart = card.findViewById(R.id.btn_favorite);
            heart.setImageResource(t.isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            heart.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), t.isFavorite ? R.color.primary : R.color.slate_400)));

            heart.setOnClickListener(v -> {
                t.isFavorite = !t.isFavorite;
                heart.setImageResource(t.isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
                heart.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), t.isFavorite ? R.color.primary : R.color.slate_400)));
            });

            container.addView(card);
        }
    }

    // ──────────────────────────── Data Classes ────────────────────────────

    static class MockRoute {
        String name, difficulty, distance, elevation;
        float rating;
        MockRoute(String name, String difficulty, String distance, String elevation, float rating) {
            this.name = name; this.difficulty = difficulty; this.distance = distance;
            this.elevation = elevation; this.rating = rating;
        }
    }

    static class MockTrendingRoute {
        String name, description, distance, difficulty, time;
        boolean isFavorite;
        MockTrendingRoute(String name, String desc, String dist, String diff, String time, boolean fav) {
            this.name = name; this.description = desc; this.distance = dist;
            this.difficulty = diff; this.time = time; this.isFavorite = fav;
        }
    }
}
