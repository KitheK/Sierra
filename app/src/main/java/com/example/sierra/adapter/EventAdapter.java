package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.R;
import com.example.sierra.model.Event;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    private final List<Event> events;

    public EventAdapter(List<Event> events) {
        this.events = events;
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
        holder.tvDay.setText(String.valueOf(event.day));

        holder.btnJoin.setOnClickListener(v ->
                Toast.makeText(v.getContext(), "Joined " + event.name, Toast.LENGTH_SHORT).show());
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
        final View btnJoin;

        ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.tv_event_name);
            tvLocation = view.findViewById(R.id.tv_event_location);
            tvMonth = view.findViewById(R.id.tv_event_month);
            tvDay = view.findViewById(R.id.tv_event_day);
            btnJoin = view.findViewById(R.id.btn_join);
        }
    }
}
