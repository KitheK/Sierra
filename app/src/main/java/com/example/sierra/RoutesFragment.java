package com.example.sierra;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.adapter.RouteAdapter;
import com.example.sierra.viewmodel.RouteViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class RoutesFragment extends Fragment {

    private RouteViewModel viewModel;
    private RouteAdapter routeAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_routes, container, false);

        viewModel = new ViewModelProvider(this).get(RouteViewModel.class);

        RecyclerView rvRoutes = view.findViewById(R.id.rv_routes);
        rvRoutes.setLayoutManager(new LinearLayoutManager(getContext()));

        routeAdapter = new RouteAdapter();
        routeAdapter.setOnRouteClickListener(route -> {
            Intent intent = new Intent(getActivity(), RouteDetailsActivity.class);
            intent.putExtra("route_id", route.id);
            startActivity(intent);
        });
        rvRoutes.setAdapter(routeAdapter);

        viewModel.getAllRoutes().observe(getViewLifecycleOwner(), routes -> {
            if (routes != null) {
                routeAdapter.submitList(routes);
            }
        });

        FloatingActionButton fabCreate = view.findViewById(R.id.fab_create_route);
        fabCreate.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), CreateRouteActivity.class));
        });

        return view;
    }
}
