package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.R;
import com.example.sierra.data.model.CuratedRoute;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CuratedRouteAdapter extends ListAdapter<CuratedRoute, CuratedRouteAdapter.ViewHolder> {

    private String selectedRouteId;
    private OnRouteClickListener onRouteClickListener;

    public interface OnRouteClickListener {
        void onRouteClicked(CuratedRoute route);
    }

    public CuratedRouteAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnRouteClickListener(OnRouteClickListener listener) {
        this.onRouteClickListener = listener;
    }

    public void setSelectedRouteId(String routeId) {
        if (routeId == null || routeId.equals(selectedRouteId)) return;
        
        String previousSelected = selectedRouteId;
        selectedRouteId = routeId;
        
        // Find positions to update only specific items
        for (int i = 0; i < getItemCount(); i++) {
            String id = getItem(i).getId();
            if (id.equals(previousSelected) || id.equals(selectedRouteId)) {
                notifyItemChanged(i, "SELECTION_CHANGE");
            }
        }
    }

    public void updateRoutes(List<CuratedRoute> routes) {
        submitList(routes == null ? new ArrayList<>() : new ArrayList<>(routes));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_curated_route, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CuratedRoute route = getItem(position);
        holder.bind(route, route.getId().equals(selectedRouteId));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (payloads.contains("SELECTION_CHANGE")) {
            CuratedRoute route = getItem(position);
            holder.updateSelectionState(route.getId().equals(selectedRouteId));
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView cardRoute;
        private final TextView tvRouteName;
        private final TextView tvRouteDescription;
        private final TextView tvRouteDistance;
        private final TextView tvRouteTime;
        private final TextView tvRouteDifficulty;
        private final TextView tvRouteActivity;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoute = itemView.findViewById(R.id.card_route);
            tvRouteName = itemView.findViewById(R.id.tv_route_name);
            tvRouteDescription = itemView.findViewById(R.id.tv_route_description);
            tvRouteDistance = itemView.findViewById(R.id.tv_route_distance);
            tvRouteTime = itemView.findViewById(R.id.tv_route_time);
            tvRouteDifficulty = itemView.findViewById(R.id.tv_route_difficulty);
            tvRouteActivity = itemView.findViewById(R.id.tv_route_activity);
        }

        void bind(CuratedRoute route, boolean selected) {
            tvRouteName.setText(route.getName());
            tvRouteDescription.setText(route.getDescription());
            tvRouteDistance.setText(String.format("%.1f km", route.getDistanceMeters() / 1000.0));
            tvRouteTime.setText(route.getEstimatedTimeMinutes() + " min");
            tvRouteDifficulty.setText(route.getDifficulty().toUpperCase());
            tvRouteActivity.setText(route.getActivityType().toUpperCase());

            updateSelectionState(selected);
            
            cardRoute.setOnClickListener(v -> {
                if (onRouteClickListener != null) {
                    onRouteClickListener.onRouteClicked(route);
                }
            });
        }

        void updateSelectionState(boolean selected) {
            int strokeColor = ContextCompat.getColor(
                    itemView.getContext(),
                    selected ? R.color.primary : R.color.slate_400
            );
            int strokeWidth = selected ? 3 : 1;
            cardRoute.setStrokeColor(strokeColor);
            cardRoute.setStrokeWidth(strokeWidth);
            cardRoute.setZ(selected ? 4f : 0f); // Slight elevation for selected
        }
    }

    private static final DiffUtil.ItemCallback<CuratedRoute> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CuratedRoute>() {
                @Override
                public boolean areItemsTheSame(@NonNull CuratedRoute oldItem, @NonNull CuratedRoute newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CuratedRoute oldItem, @NonNull CuratedRoute newItem) {
                    return oldItem.getName().equals(newItem.getName())
                            && oldItem.getDescription().equals(newItem.getDescription())
                            && oldItem.getDistanceMeters() == newItem.getDistanceMeters()
                            && oldItem.getEstimatedTimeMinutes() == newItem.getEstimatedTimeMinutes()
                            && oldItem.getDifficulty().equals(newItem.getDifficulty())
                            && oldItem.getActivityType().equals(newItem.getActivityType());
                }
            };
}