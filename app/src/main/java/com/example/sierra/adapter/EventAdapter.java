package com.example.sierra.adapter;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.R;
import com.example.sierra.UpcomingHikeDetailsActivity;
import com.example.sierra.model.Event;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    private final List<Event> events = new ArrayList<>();
    private final Set<String> joinedEventKeys = new HashSet<>();

    public EventAdapter(List<Event> events) {
        if (events != null) {
            this.events.addAll(events);
        }
    }

    public void submitList(List<Event> updatedEvents) {
        events.clear();
        if (updatedEvents != null) {
            events.addAll(updatedEvents);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = events.get(position);
        holder.tvName.setText(event.name);
        holder.tvLocation.setText(event.location);
        holder.tvMonth.setText(event.month);
        holder.tvDay.setText(event.day);
        String natureTag = inferNatureTag(event);
        String difficulty = inferDifficulty(event);
        holder.tvType.setText(natureTag);
        holder.tvDifficulty.setText(difficulty);
        setTagIcon(holder.tvType, natureTagToIconRes(natureTag));
        setTagIcon(holder.tvDifficulty, difficultyToIconRes(difficulty));
        String eventKey = buildEventKey(event);
        bindJoinButton(holder.btnJoin, joinedEventKeys.contains(eventKey));

        holder.btnJoin.setOnClickListener(v -> {
            joinedEventKeys.add(eventKey);
            bindJoinButton(holder.btnJoin, true);
            Toast.makeText(v.getContext(), "Joined " + event.name, Toast.LENGTH_SHORT).show();
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), UpcomingHikeDetailsActivity.class);
            intent.putExtra(UpcomingHikeDetailsActivity.EXTRA_EVENT_NAME, event.name);
            intent.putExtra(UpcomingHikeDetailsActivity.EXTRA_EVENT_LOCATION, event.location);
            intent.putExtra(UpcomingHikeDetailsActivity.EXTRA_EVENT_MONTH, event.month);
            intent.putExtra(UpcomingHikeDetailsActivity.EXTRA_EVENT_DAY, event.day);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvLocation;
        final TextView tvMonth;
        final TextView tvDay;
        final TextView tvType;
        final TextView tvDifficulty;
        final View btnJoin;

        ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.tv_event_name);
            tvLocation = view.findViewById(R.id.tv_event_location);
            tvMonth = view.findViewById(R.id.tv_event_month);
            tvDay = view.findViewById(R.id.tv_event_day);
            tvType = view.findViewById(R.id.tv_event_type);
            tvDifficulty = view.findViewById(R.id.tv_event_difficulty);
            btnJoin = view.findViewById(R.id.btn_join);
        }
    }

    private static String inferNatureTag(Event event) {
        String text = ((event.name == null ? "" : event.name) + " " +
                (event.location == null ? "" : event.location)).toLowerCase();
        if (text.contains("lake")) return "Lake";
        if (text.contains("mount") || text.contains("peak")) return "Mountain";
        if (text.contains("park")) return "Park";
        return "Nature";
    }

    private static String inferDifficulty(Event event) {
        String text = (event.name == null ? "" : event.name).toLowerCase();
        if (text.contains("summit") || text.contains("alpine") || text.contains("challenge")) {
            return "Hard";
        }
        if (text.contains("family") || text.contains("beginner") || text.contains("easy")) {
            return "Easy";
        }
        return "Moderate";
    }

    private static int natureTagToIconRes(String tag) {
        if ("Lake".equalsIgnoreCase(tag)) return R.drawable.ic_lake_custom;
        if ("Mountain".equalsIgnoreCase(tag)) return R.drawable.ic_nature;
        if ("Park".equalsIgnoreCase(tag)) return R.drawable.ic_park_custom;
        return R.drawable.ic_hiking;
    }

    private static int difficultyToIconRes(String difficulty) {
        if ("Easy".equalsIgnoreCase(difficulty)) return R.drawable.ic_difficulty_easy_custom;
        if ("Hard".equalsIgnoreCase(difficulty)) return R.drawable.ic_hiking;
        return R.drawable.ic_difficulty_moderate_custom;
    }

    private static void setTagIcon(TextView tv, int iconRes) {
        Drawable icon = AppCompatResources.getDrawable(tv.getContext(), iconRes);
        tv.setCompoundDrawablePadding(6);
        tv.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
    }

    private static String buildEventKey(Event event) {
        return (event.name == null ? "" : event.name) + "|" +
                (event.month == null ? "" : event.month) + "|" +
                (event.day == null ? "" : event.day);
    }

    private static void bindJoinButton(View buttonView, boolean joined) {
        if (!(buttonView instanceof com.google.android.material.button.MaterialButton)) {
            return;
        }
        com.google.android.material.button.MaterialButton button =
                (com.google.android.material.button.MaterialButton) buttonView;
        int bg = ContextCompat.getColor(button.getContext(), joined ? R.color.primary_light_strong : R.color.primary_light);
        int fg = ContextCompat.getColor(button.getContext(), R.color.primary);
        button.setText(joined ? "Joined" : "Join");
        button.setIconResource(joined ? R.drawable.ic_check_circle : R.drawable.ic_near_me);
        button.setBackgroundTintList(ColorStateList.valueOf(bg));
        button.setTextColor(fg);
        button.setIconTint(ColorStateList.valueOf(fg));
    }
}
