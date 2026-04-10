package com.example.sierra;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.data.dto.TilesetRouteCacheDto;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.model.TilesetRouteItem;
import com.example.sierra.ui.RoutePolylinePreviewView;
import com.example.sierra.util.DistanceFormat;
import com.example.sierra.util.ElevationFormat;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Full-screen list of discovery {@link TilesetRouteItem}s (e.g. Featured “See all”).
 */
public class TilesetDiscoveryRoutesActivity extends AppCompatActivity {

    private static final String EXTRA_TITLE = "extra_title";
    private static final String EXTRA_LOCATION_LABEL = "extra_location_label";
    private static final String EXTRA_ROUTES_JSON = "extra_routes_json";

    public static Intent newIntent(
            Context context,
            String title,
            String locationLabel,
            List<TilesetRouteItem> routes
    ) {
        List<TilesetRouteCacheDto> dtos = new ArrayList<>();
        if (routes != null) {
            for (TilesetRouteItem r : routes) {
                if (r != null) {
                    dtos.add(TilesetRouteCacheDto.fromItem(r));
                }
            }
        }
        String json = new Gson().toJson(dtos);
        return new Intent(context, TilesetDiscoveryRoutesActivity.class)
                .putExtra(EXTRA_TITLE, title != null ? title : "Routes")
                .putExtra(EXTRA_LOCATION_LABEL, locationLabel != null ? locationLabel : "Discovery")
                .putExtra(EXTRA_ROUTES_JSON, json);
    }

    private RouteRepository routeRepository;
    private final Set<String> savedDiscoveryIds = new HashSet<>();
    private TilesetFeaturedListAdapter listAdapter;
    private String locationLabel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_routes);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        locationLabel = getIntent().getStringExtra(EXTRA_LOCATION_LABEL);
        if (locationLabel == null) {
            locationLabel = "Discovery";
        }

        TextView tvTitle = findViewById(R.id.tv_title);
        tvTitle.setText(title != null ? title : "Routes");
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        routeRepository = new RouteRepository(getApplication());

        List<TilesetRouteItem> routes = parseRoutesFromIntent();
        RecyclerView rv = findViewById(R.id.rv_routes);
        TextView tvEmpty = findViewById(R.id.tv_empty);

        rv.setLayoutManager(new LinearLayoutManager(this));
        listAdapter = new TilesetFeaturedListAdapter(routes);
        rv.setAdapter(listAdapter);

        boolean has = routes != null && !routes.isEmpty();
        rv.setVisibility(has ? View.VISIBLE : View.GONE);
        tvEmpty.setVisibility(has ? View.GONE : View.VISIBLE);
        tvEmpty.setText("No routes match your filters.");

        routeRepository.getSavedDiscoverySourceIds().observe(this, ids -> {
            savedDiscoveryIds.clear();
            if (ids != null) {
                for (String s : ids) {
                    if (s != null) {
                        savedDiscoveryIds.add(s);
                    }
                }
            }
            if (listAdapter != null) {
                listAdapter.notifyDataSetChanged();
            }
        });
    }

    private List<TilesetRouteItem> parseRoutesFromIntent() {
        String json = getIntent().getStringExtra(EXTRA_ROUTES_JSON);
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            Type listType = new TypeToken<List<TilesetRouteCacheDto>>() {}.getType();
            List<TilesetRouteCacheDto> dtos = new Gson().fromJson(json, listType);
            if (dtos == null) {
                return new ArrayList<>();
            }
            List<TilesetRouteItem> out = new ArrayList<>(dtos.size());
            for (TilesetRouteCacheDto d : dtos) {
                if (d != null) {
                    out.add(d.toItem());
                }
            }
            return out;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private class TilesetFeaturedListAdapter extends RecyclerView.Adapter<TilesetFeaturedListAdapter.VH> {

        private final List<TilesetRouteItem> routes;
        private final int bottomMarginPx;

        TilesetFeaturedListAdapter(List<TilesetRouteItem> routes) {
            this.routes = routes != null ? routes : new ArrayList<>();
            float d = getResources().getDisplayMetrics().density;
            this.bottomMarginPx = Math.round(12 * d);
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_featured_route, parent, false);
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = bottomMarginPx;
            v.setLayoutParams(lp);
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
                    ContextCompat.getColor(TilesetDiscoveryRoutesActivity.this,
                            fav ? R.color.primary : R.color.slate_400)));

            h.btnFavorite.setOnClickListener(v -> {
                boolean nowLiked = !savedDiscoveryIds.contains(r.id);
                routeRepository.setDiscoveryRouteSaved(r, nowLiked);
                Toast.makeText(TilesetDiscoveryRoutesActivity.this,
                        nowLiked ? "Saved to My Routes" : "Removed from My Routes",
                        Toast.LENGTH_SHORT).show();
            });

            h.itemView.setOnClickListener(v ->
                    startActivity(RouteDetailsActivity.newIntentForTilesetRoute(
                            TilesetDiscoveryRoutesActivity.this, r, locationLabel)));
        }

        @Override
        public int getItemCount() {
            return routes.size();
        }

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
}
