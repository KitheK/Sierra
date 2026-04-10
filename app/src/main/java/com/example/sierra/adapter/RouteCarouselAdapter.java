package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.R;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.ui.RoutePolylinePreviewView;
import com.example.sierra.util.DistanceFormat;
import com.example.sierra.util.TilesetGeometryConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RouteCarouselAdapter extends RecyclerView.Adapter<RouteCarouselAdapter.VH> {

    public interface OnRouteClickListener {
        void onRouteClick(RouteEntity route);
    }

    private final List<RouteEntity> routes = new ArrayList<>();
    private OnRouteClickListener listener;

    public void submitList(List<RouteEntity> list) {
        routes.clear();
        if (list != null) routes.addAll(list);
        notifyDataSetChanged();
    }

    public void setOnRouteClickListener(OnRouteClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_route_carousel, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        RouteEntity route = routes.get(position);
        holder.tvName.setText(route.name != null ? route.name : "Untitled");
        holder.tvDescription.setText(route.description != null && !route.description.isEmpty()
                ? route.description
                : (route.locationName != null ? route.locationName : "No description"));
        holder.tvDistance.setText(DistanceFormat.formatKm(route.distanceMeters));
        holder.tvDifficulty.setText(route.difficulty != null ? route.difficulty : "Moderate");
        String geometry = TilesetGeometryConverter.polylineJsonToLineStringGeoJson(route.polylineJson);
        holder.preview.setRouteGeometryGeoJson(geometry != null ? geometry : "");
        int h = route.estimatedTimeMinutes / 60;
        int m = route.estimatedTimeMinutes % 60;
        holder.tvTime.setText(h > 0 ? String.format(Locale.US, "%dh %dm", h, m) : String.format(Locale.US, "%dm", m));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRouteClick(route);
        });
    }

    @Override
    public int getItemCount() {
        return routes.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDescription;
        final TextView tvDistance;
        final TextView tvDifficulty;
        final TextView tvTime;
        final RoutePolylinePreviewView preview;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_route_name);
            tvDescription = itemView.findViewById(R.id.tv_route_description);
            tvDistance = itemView.findViewById(R.id.tv_distance);
            tvDifficulty = itemView.findViewById(R.id.tv_difficulty);
            tvTime = itemView.findViewById(R.id.tv_est_time);
            preview = itemView.findViewById(R.id.route_thumbnail);
        }
    }
}
