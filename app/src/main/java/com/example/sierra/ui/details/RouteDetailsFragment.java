package com.example.sierra.ui.details;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sierra.R;
import com.example.sierra.viewmodel.RouteDetailsViewModel;
import java.util.Locale;

public class RouteDetailsFragment extends Fragment {
    private RouteDetailsViewModel viewModel;
    private TextView tvName;
    private TextView tvLocation;
    private String routeId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            routeId = RouteDetailsFragmentArgs.fromBundle(getArguments()).getRouteId();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(RouteDetailsViewModel.class);
        View view = inflater.inflate(R.layout.activity_route_details, container, false);

        tvName = view.findViewById(R.id.tv_details_name);
        tvLocation = view.findViewById(R.id.tv_details_location);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (routeId != null) {
            viewModel.getRoute(routeId).observe(getViewLifecycleOwner(), route -> {
                if (route != null) {
                    tvName.setText(route.getName());
                    tvLocation.setText(route.getLocation());
                }
            });
        }
    }
}
