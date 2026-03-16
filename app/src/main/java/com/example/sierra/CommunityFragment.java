package com.example.sierra;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CommunityFragment extends Fragment {

    public CommunityFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_community, container, false);

        setupGroups(view);
        setupEvents(view);
        setupFeed(view);

        return view;
    }

    private void setupGroups(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_groups);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            // Adapter would be set here
        }
    }

    private void setupEvents(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_events);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(getContext()));
            // Adapter would be set here
        }
    }

    private void setupFeed(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_feed);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(getContext()));
            // Adapter would be set here
        }
    }
}