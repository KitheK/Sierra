package com.example.sierra;

import android.content.Intent;
import android.content.res.ColorStateList;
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
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.RouteAdapter;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.viewmodel.RouteViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class RoutesFragment extends Fragment {

    private RouteViewModel viewModel;
    private RouteAdapter routeAdapter;
    private int selectedTabIndex = 0;

    private TextView tvTotalRoutes, tvPublishedCount, tvDraftsCount;
    private TextView tvSectionTitle, tvRouteCount;
    private View emptyState;
    private RecyclerView rvRoutes;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_routes, container, false);

        viewModel = new ViewModelProvider(this).get(RouteViewModel.class);

        tvTotalRoutes = view.findViewById(R.id.tv_total_routes);
        tvPublishedCount = view.findViewById(R.id.tv_published_count);
        tvDraftsCount = view.findViewById(R.id.tv_drafts_count);
        tvSectionTitle = view.findViewById(R.id.tv_section_title);
        tvRouteCount = view.findViewById(R.id.tv_route_count);
        emptyState = view.findViewById(R.id.empty_state);
        rvRoutes = view.findViewById(R.id.rv_routes);

        setupTabs(view);
        setupRouteList();
        setupFab(view);

        View btnStartRecording = view.findViewById(R.id.btn_start_recording);
        if (btnStartRecording != null) {
            btnStartRecording.setOnClickListener(v ->
                    androidx.navigation.Navigation.findNavController(v).navigate(R.id.navigation_record));
        }

        observeRoutes();

        return view;
    }

    private void setupTabs(View root) {
        RecyclerView rvTabs = root.findViewById(R.id.rv_tabs);
        rvTabs.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        List<String> tabs = new ArrayList<>();
        tabs.add("All Routes");
        tabs.add("Published");
        tabs.add("Drafts");

        rvTabs.setAdapter(new TabAdapter(tabs));
    }

    private void setupRouteList() {
        rvRoutes.setLayoutManager(new LinearLayoutManager(getContext()));
        routeAdapter = new RouteAdapter();
        routeAdapter.setOnRouteClickListener(route -> {
            Intent intent = new Intent(getActivity(), RouteDetailsActivity.class);
            intent.putExtra("route_id", route.id);
            startActivity(intent);
        });
        rvRoutes.setAdapter(routeAdapter);
    }

    private void setupFab(View root) {
        FloatingActionButton fab = root.findViewById(R.id.fab_create_route);
        fab.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v).navigate(R.id.navigation_record));
    }

    private void observeRoutes() {
        viewModel.getAllRoutes().observe(getViewLifecycleOwner(), routes -> {
            if (routes == null) return;

            int total = routes.size();
            int published = 0;
            int drafts = 0;
            for (RouteEntity r : routes) {
                if (r.isPublished) published++;
                else drafts++;
            }

            tvTotalRoutes.setText(String.valueOf(total));
            tvPublishedCount.setText(String.valueOf(published));
            tvDraftsCount.setText(String.valueOf(drafts));

            applyFilter(routes);
        });
    }

    private void applyFilter(List<RouteEntity> allRoutes) {
        List<RouteEntity> filtered;
        switch (selectedTabIndex) {
            case 1:
                tvSectionTitle.setText("Published");
                filtered = new ArrayList<>();
                for (RouteEntity r : allRoutes) {
                    if (r.isPublished) filtered.add(r);
                }
                break;
            case 2:
                tvSectionTitle.setText("Drafts");
                filtered = new ArrayList<>();
                for (RouteEntity r : allRoutes) {
                    if (!r.isPublished) filtered.add(r);
                }
                break;
            default:
                tvSectionTitle.setText("All Routes");
                filtered = allRoutes;
                break;
        }

        tvRouteCount.setText(filtered.size() + (filtered.size() == 1 ? " route" : " routes"));
        routeAdapter.submitList(filtered);

        emptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        rvRoutes.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // ──────────────────────────── Tab Adapter ────────────────────────────

    class TabAdapter extends RecyclerView.Adapter<TabAdapter.VH> {
        private final List<String> tabs;
        TabAdapter(List<String> tabs) { this.tabs = tabs; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filter_chip, parent, false);
            v.findViewById(R.id.chip_icon).setVisibility(View.GONE);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            String label = tabs.get(pos);
            h.text.setText(label);

            boolean selected = pos == selectedTabIndex;
            h.container.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            int textColor = ContextCompat.getColor(h.itemView.getContext(), selected ? R.color.white : R.color.text_light);
            h.text.setTextColor(textColor);

            h.container.setOnClickListener(v -> {
                int old = selectedTabIndex;
                selectedTabIndex = h.getAdapterPosition();
                notifyItemChanged(old);
                notifyItemChanged(selectedTabIndex);

                List<RouteEntity> current = viewModel.getAllRoutes().getValue();
                if (current != null) applyFilter(current);
            });
        }

        @Override
        public int getItemCount() { return tabs.size(); }

        class VH extends RecyclerView.ViewHolder {
            LinearLayout container;
            TextView text;
            VH(View v) {
                super(v);
                container = v.findViewById(R.id.chip_container);
                text = v.findViewById(R.id.chip_text);
            }
        }
    }
}
