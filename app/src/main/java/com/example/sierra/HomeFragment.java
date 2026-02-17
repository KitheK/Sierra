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
import com.example.sierra.viewmodel.HomeViewModel;

public class HomeFragment extends Fragment {

    private HomeViewModel viewModel;
    private RouteAdapter routeAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rv_recommended);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        routeAdapter = new RouteAdapter();
        routeAdapter.setOnRouteClickListener(route -> {
            Intent intent = new Intent(getActivity(), RouteDetailsActivity.class);
            intent.putExtra("route_id", route.id);
            startActivity(intent);
        });
        rv.setAdapter(routeAdapter);

        viewModel.getRecommendedRoutes().observe(getViewLifecycleOwner(), routes -> {
            if (routes != null) {
                routeAdapter.submitList(routes);
            }
        });

        return view;
    }
}
