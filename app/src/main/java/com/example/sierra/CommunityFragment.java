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
import com.example.sierra.adapter.EventAdapter;
import com.example.sierra.adapter.FeedAdapter;
import com.example.sierra.adapter.GroupAdapter;
import com.example.sierra.model.Event;
import com.example.sierra.model.FeedPost;
import com.example.sierra.model.Group;
import java.util.ArrayList;
import java.util.List;

public class CommunityFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_community, container, false);

        setupGroups(view);
        setupEvents(view);
        setupFeed(view);

        return view;
    }

    private void setupGroups(View view) {
        RecyclerView rvGroups = view.findViewById(R.id.rv_groups);
        rvGroups.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        List<Group> groups = new ArrayList<>();
        groups.add(new Group("Trail Runners", 128, R.drawable.ic_run));
        groups.add(new Group("Weekend Hikers", 256, R.drawable.ic_hiking));
        groups.add(new Group("Cycling Club", 87, R.drawable.ic_bike));
        groups.add(new Group("Nature Lovers", 342, R.drawable.ic_nature));
        groups.add(new Group("Beginners", 198, R.drawable.ic_hiking));

        rvGroups.setAdapter(new GroupAdapter(groups));
    }

    private void setupEvents(View view) {
        RecyclerView rvEvents = view.findViewById(R.id.rv_events);
        rvEvents.setLayoutManager(new LinearLayoutManager(getContext()));

        List<Event> events = new ArrayList<>();
        events.add(new Event("Morning Trail Run", "Riverside Park", "MAR", 15));
        events.add(new Event("Mountain Cleanup Hike", "Pine Ridge Trail", "MAR", 22));
        events.add(new Event("City Cycling Tour", "Downtown Loop", "APR", 5));

        rvEvents.setAdapter(new EventAdapter(events));
    }

    private void setupFeed(View view) {
        RecyclerView rvFeed = view.findViewById(R.id.rv_feed);
        rvFeed.setLayoutManager(new LinearLayoutManager(getContext()));

        List<FeedPost> posts = new ArrayList<>();
        posts.add(new FeedPost("Sarah K.", "2h ago", "Pine Ridge Loop",
                7.8, 1250, "2h 45m", 24, 8, 3));
        posts.add(new FeedPost("Mike R.", "5h ago", "Riverside Trail",
                4.2, 320, "1h 15m", 18, 5, 2));
        posts.add(new FeedPost("Emma L.", "Yesterday", "Mountain View Circuit",
                12.1, 2800, "4h 30m", 56, 14, 7));

        rvFeed.setAdapter(new FeedAdapter(posts));
    }
}
