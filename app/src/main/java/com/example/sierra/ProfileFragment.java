package com.example.sierra;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.adapter.ActivityAdapter;
import com.example.sierra.data.repository.ActivityRepository;
import com.example.sierra.data.repository.UserRepository;

public class ProfileFragment extends Fragment {

    private UserRepository userRepository;
    private ActivityRepository activityRepository;
    private ActivityAdapter activityAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        userRepository = new UserRepository(requireActivity().getApplication());
        activityRepository = new ActivityRepository(requireActivity().getApplication());

        userRepository.ensureDefaultProfile();

        RecyclerView rvActivities = view.findViewById(R.id.rv_activities);
        rvActivities.setLayoutManager(new LinearLayoutManager(getContext()));
        activityAdapter = new ActivityAdapter();
        rvActivities.setAdapter(activityAdapter);

        observeData(view);

        return view;
    }

    private void observeData(View view) {
        TextView tvName = view.findViewById(R.id.tv_user_name);
        TextView tvLocation = view.findViewById(R.id.tv_user_location);
        TextView tvTotalRoutes = view.findViewById(R.id.tv_total_routes);
        TextView tvTotalDistance = view.findViewById(R.id.tv_total_distance);
        TextView tvTotalElevation = view.findViewById(R.id.tv_total_elevation);

        userRepository.getProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                tvName.setText(profile.name);
                tvLocation.setText(profile.location);
                tvTotalRoutes.setText(String.valueOf(profile.totalRoutes));
                tvTotalDistance.setText(String.format("%.0f", profile.totalDistanceKm));
                tvTotalElevation.setText(String.format("%.1f km", profile.totalElevationKm));

                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault());
                String year = sdf.format(new java.util.Date(profile.memberSince));
                TextView tvMember = view.findViewById(R.id.tv_member_since);
                tvMember.setText("MEMBER SINCE " + year);
            }
        });

        activityRepository.getRecentActivities(10).observe(getViewLifecycleOwner(), activities -> {
            if (activities != null) {
                activityAdapter.submitList(activities);
            }
        });
    }
}
