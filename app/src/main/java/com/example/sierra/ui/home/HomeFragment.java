package com.example.sierra.ui.home;

import com.example.sierra.R;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.viewmodel.HomeViewModel;
import com.example.sierra.data.model.Route;

public class HomeFragment extends Fragment implements HomeAdapter.OnRouteClickListener {
    private HomeViewModel viewModel;
    private HomeAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView rv = view.findViewById(R.id.rv_recommended);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HomeAdapter(this);
        rv.setAdapter(adapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel.getRecommendedRoutes().observe(getViewLifecycleOwner(), routes -> {
            if (routes != null) {
                adapter.setRoutes(routes);
            }
        });
    }

    @Override
    public void onRouteClick(Route route) {
        HomeFragmentDirections.ActionHomeToDetails action =
                HomeFragmentDirections.actionHomeToDetails(route.getId());
        Navigation.findNavController(getView()).navigate(action);
    }
}
