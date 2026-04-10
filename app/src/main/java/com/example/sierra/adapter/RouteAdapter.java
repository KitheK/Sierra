package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.R;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.util.DistanceFormat;

public class RouteAdapter extends ListAdapter<RouteEntity, RouteAdapter.ViewHolder> {

    private OnRouteClickListener listener;

    public interface OnRouteClickListener {
        void onRouteClick(RouteEntity route);
    }

    public RouteAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnRouteClickListener(OnRouteClickListener listener) {
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<RouteEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<RouteEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull RouteEntity oldItem, @NonNull RouteEntity newItem) {
                    return oldItem.id == newItem.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull RouteEntity oldItem, @NonNull RouteEntity newItem) {
                    return oldItem.name.equals(newItem.name) &&
                            oldItem.distanceMeters == newItem.distanceMeters &&
                            oldItem.isPublished == newItem.isPublished;
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_route, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RouteEntity route = getItem(position);
        holder.bind(route);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvDescription;
        private final TextView tvDistance;
        private final TextView tvDifficulty;
        private final TextView tvEstTime;
        private final TextView tvStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_route_name);
            tvDescription = itemView.findViewById(R.id.tv_route_description);
            tvDistance = itemView.findViewById(R.id.tv_distance);
            tvDifficulty = itemView.findViewById(R.id.tv_difficulty);
            tvEstTime = itemView.findViewById(R.id.tv_est_time);
            tvStatus = itemView.findViewById(R.id.tv_status);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onRouteClick(getItem(pos));
                }
            });
        }

        void bind(RouteEntity route) {
            tvName.setText(route.name != null ? route.name : "Untitled");
            tvDescription.setText(route.description != null && !route.description.isEmpty()
                    ? route.description : route.locationName != null ? route.locationName : "No description");
            tvDistance.setText(DistanceFormat.formatKm(route.distanceMeters));
            tvDifficulty.setText(route.difficulty != null ? route.difficulty : "Moderate");

            int hours = route.estimatedTimeMinutes / 60;
            int mins = route.estimatedTimeMinutes % 60;
            if (hours > 0) {
                tvEstTime.setText(String.format("%dh %dm", hours, mins));
            } else {
                tvEstTime.setText(String.format("%dm", mins));
            }

            if (tvStatus != null) {
                if (route.userSaved && route.discoverySourceId != null && !route.discoverySourceId.isEmpty()) {
                    tvStatus.setText("Saved");
                    tvStatus.setBackgroundResource(R.drawable.bg_difficulty_badge);
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.primary));
                } else if (route.isPublished) {
                    tvStatus.setText("Published");
                    tvStatus.setBackgroundResource(R.drawable.bg_difficulty_badge);
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.primary));
                } else {
                    tvStatus.setText("Draft");
                    tvStatus.setBackgroundResource(R.drawable.bg_status_badge);
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.slate_500));
                }
            }
        }
    }
}
