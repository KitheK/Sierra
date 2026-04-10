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

public class EventCarouselAdapter extends RecyclerView.Adapter<EventCarouselAdapter.VH> {

    private final List<Event> events = new ArrayList<>();
    private final Set<String> joinedEventKeys = new HashSet<>();

    public EventCarouselAdapter(List<Event> events) {
        if (events != null) this.events.addAll(events);
    }

    public void submitList(List<Event> list) {
        events.clear();
        if (list != null) events.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event_carousel, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Event event = events.get(position);
        holder.tvName.setText(event.name);
        holder.tvLocation.setText(event.location);
        holder.tvMonth.setText(event.month);
        holder.tvDay.setText(event.day);
        String natureTag = inferNatureTag(event);
        holder.tvType.setText(natureTag);
        setTagIcon(holder.tvType, natureTagToIconRes(natureTag));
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

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvLocation;
        final TextView tvMonth;
        final TextView tvDay;
        final TextView tvType;
        final View btnJoin;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_event_name);
            tvLocation = itemView.findViewById(R.id.tv_event_location);
            tvMonth = itemView.findViewById(R.id.tv_event_month);
            tvDay = itemView.findViewById(R.id.tv_event_day);
            tvType = itemView.findViewById(R.id.tv_event_type);
            btnJoin = itemView.findViewById(R.id.btn_join);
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

    private static int natureTagToIconRes(String tag) {
        if ("Lake".equalsIgnoreCase(tag)) return R.drawable.ic_lake_custom;
        if ("Mountain".equalsIgnoreCase(tag)) return R.drawable.ic_nature;
        if ("Park".equalsIgnoreCase(tag)) return R.drawable.ic_park_custom;
        return R.drawable.ic_hiking;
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
