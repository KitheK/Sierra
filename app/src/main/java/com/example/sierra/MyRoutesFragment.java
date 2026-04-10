package com.example.sierra;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.EventCarouselAdapter;
import com.example.sierra.adapter.RouteCarouselAdapter;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.data.repository.SampleEventsRepository;

import java.util.ArrayList;
import java.util.List;

public class MyRoutesFragment extends Fragment {

    private RouteRepository routeRepository;
    private EventCarouselAdapter upcomingEventsAdapter;
    private RouteCarouselAdapter likedAdapter;
    private RouteCarouselAdapter savedAdapter;
    private RecyclerView rvUpcomingEvents;
    private RecyclerView rvCreatedRoutes;
    private RecyclerView rvSavedRoutes;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_routes, container, false);
        routeRepository = new RouteRepository(requireActivity().getApplication());
        rvUpcomingEvents = view.findViewById(R.id.rv_upcoming_events);
        rvCreatedRoutes = view.findViewById(R.id.rv_created_routes);
        rvSavedRoutes = view.findViewById(R.id.rv_saved_routes);
        tvEmpty = view.findViewById(R.id.tv_empty_routes);

        upcomingEventsAdapter = new EventCarouselAdapter(SampleEventsRepository.getUpcomingEvents());
        rvUpcomingEvents.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvUpcomingEvents.setAdapter(upcomingEventsAdapter);

        likedAdapter = new RouteCarouselAdapter();
        likedAdapter.setOnRouteClickListener(route -> openRouteDetails(route.id));
        rvCreatedRoutes.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCreatedRoutes.setAdapter(likedAdapter);

        savedAdapter = new RouteCarouselAdapter();
        savedAdapter.setOnRouteClickListener(route -> openRouteDetails(route.id));
        rvSavedRoutes.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvSavedRoutes.setAdapter(savedAdapter);

        view.findViewById(R.id.btn_see_all_upcoming).setOnClickListener(v ->
                startActivity(new android.content.Intent(requireContext(), UpcomingEventsActivity.class)));
        view.findViewById(R.id.btn_see_all_liked).setOnClickListener(v ->
                startActivity(AllRoutesActivity.newIntent(requireContext(), AllRoutesActivity.MODE_LIKED)));
        view.findViewById(R.id.btn_see_all_saved).setOnClickListener(v ->
                startActivity(AllRoutesActivity.newIntent(requireContext(), AllRoutesActivity.MODE_SAVED)));

        routeRepository.getAllRoutes().observe(getViewLifecycleOwner(), routes -> {
            List<RouteEntity> all = routes != null ? routes : new ArrayList<>();
            List<RouteEntity> created = filterCreatedRoutes(all);
            List<RouteEntity> liked = filterLikedRoutes(all, created);
            List<RouteEntity> saved = created;
            likedAdapter.submitList(liked);
            savedAdapter.submitList(saved);

            boolean any = !liked.isEmpty()
                    || !saved.isEmpty()
                    || !SampleEventsRepository.getUpcomingEvents().isEmpty();
            tvEmpty.setVisibility(any ? View.GONE : View.VISIBLE);
        });

        return view;
    }

    private void openRouteDetails(long routeId) {
        startActivity(new android.content.Intent(requireContext(), RouteDetailsActivity.class)
                .putExtra("route_id", routeId));
    }

    private List<RouteEntity> filterCreatedRoutes(@Nullable List<RouteEntity> routes) {
        List<RouteEntity> out = new ArrayList<>();
        if (routes == null) return out;
        AuthManager auth = AuthManager.getInstance(requireContext());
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

    /** Liked routes are hearted discovery entries (not self-created routes). */
    private List<RouteEntity> filterLikedRoutes(@Nullable List<RouteEntity> routes, @NonNull List<RouteEntity> created) {
        List<RouteEntity> out = new ArrayList<>();
        if (routes == null) return out;
        for (RouteEntity r : routes) {
            if (r == null) continue;
            if (created.contains(r)) continue;
            boolean fromDiscover = r.discoverySourceId != null && !r.discoverySourceId.trim().isEmpty();
            if (r.userSaved || fromDiscover) out.add(r);
        }
        return out;
    }
}
