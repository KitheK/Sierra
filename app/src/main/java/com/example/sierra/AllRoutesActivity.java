package com.example.sierra;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.RouteAdapter;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.RouteRepository;

import java.util.ArrayList;
import java.util.List;

public class AllRoutesActivity extends AppCompatActivity {

    public static final String MODE_LIKED = "liked";
    public static final String MODE_SAVED = "saved";
    private static final String EXTRA_MODE = "extra_mode";

    public static Intent newIntent(Context context, String mode) {
        return new Intent(context, AllRoutesActivity.class).putExtra(EXTRA_MODE, mode);
    }

    private RouteRepository routeRepository;
    private RouteAdapter adapter;
    private String mode;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_routes);

        mode = getIntent().getStringExtra(EXTRA_MODE);
        if (mode == null) mode = MODE_LIKED;
        routeRepository = new RouteRepository(getApplication());

        TextView tvTitle = findViewById(R.id.tv_title);
        tvTitle.setText(MODE_SAVED.equals(mode) ? "Saved Routes" : "Liked Routes");
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rv_routes);
        TextView tvEmpty = findViewById(R.id.tv_empty);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RouteAdapter();
        adapter.setOnRouteClickListener(route -> startActivity(
                new Intent(this, RouteDetailsActivity.class).putExtra("route_id", route.id)));
        rv.setAdapter(adapter);

        routeRepository.getAllRoutes().observe(this, routes -> {
            List<RouteEntity> base = routes != null ? routes : new ArrayList<>();
            List<RouteEntity> items = MODE_SAVED.equals(mode)
                    ? filterCreatedRoutes(base)
                    : filterLikedRoutes(base);
            adapter.submitList(items);
            boolean has = !items.isEmpty();
            rv.setVisibility(has ? View.VISIBLE : View.GONE);
            tvEmpty.setVisibility(has ? View.GONE : View.VISIBLE);
            tvEmpty.setText(MODE_SAVED.equals(mode) ? "No saved routes yet." : "No liked routes yet.");
        });
    }

    private List<RouteEntity> filterCreatedRoutes(@Nullable List<RouteEntity> routes) {
        List<RouteEntity> out = new ArrayList<>();
        if (routes == null) return out;
        AuthManager auth = AuthManager.getInstance(this);
        String currentUserId = auth.getCurrentUserId();
        String currentUserName = auth.getCurrentUserName();
        for (RouteEntity r : routes) {
            if (r == null) continue;
            boolean byId = r.creatorUserId != null && r.creatorUserId.equals(currentUserId);
            boolean byName = r.creatorName != null && r.creatorName.equals(currentUserName);
            if (byId || byName) out.add(r);
        }
        return out;
    }

    private List<RouteEntity> filterLikedRoutes(@Nullable List<RouteEntity> routes) {
        List<RouteEntity> out = new ArrayList<>();
        if (routes == null) return out;
        List<RouteEntity> created = filterCreatedRoutes(routes);
        for (RouteEntity r : routes) {
            if (r == null) continue;
            if (created.contains(r)) continue;
            boolean fromDiscover = r.discoverySourceId != null && !r.discoverySourceId.trim().isEmpty();
            if (r.userSaved || fromDiscover) out.add(r);
        }
        return out;
    }
}
