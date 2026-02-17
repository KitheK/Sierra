package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.R;
import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.util.LocationHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ActivityAdapter extends ListAdapter<ActivityEntity, ActivityAdapter.ViewHolder> {

    private static final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d", Locale.getDefault());

    public ActivityAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<ActivityEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ActivityEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull ActivityEntity oldItem, @NonNull ActivityEntity newItem) {
                    return oldItem.id == newItem.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull ActivityEntity oldItem, @NonNull ActivityEntity newItem) {
                    return oldItem.distanceMeters == newItem.distanceMeters &&
                            oldItem.durationMillis == newItem.durationMillis;
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvDetails;
        private final ImageView ivIcon;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_activity_name);
            tvDetails = itemView.findViewById(R.id.tv_activity_details);
            ivIcon = itemView.findViewById(R.id.iv_activity_icon);
        }

        void bind(ActivityEntity activity) {
            String name = activity.name != null && !activity.name.isEmpty()
                    ? activity.name
                    : (activity.activityType != null ? activity.activityType : "Activity");
            tvName.setText(name);

            String distance = String.format("%.1f km", activity.distanceMeters / 1000.0);
            String duration = LocationHelper.formatDuration(activity.durationMillis);
            String date = dateFormat.format(new Date(activity.startTime));
            tvDetails.setText(date + " • " + distance + " • " + duration);

            if (activity.activityType != null) {
                switch (activity.activityType.toLowerCase()) {
                    case "run":
                        ivIcon.setImageResource(R.drawable.ic_run);
                        break;
                    case "hike":
                        ivIcon.setImageResource(R.drawable.ic_hiking);
                        break;
                    case "bike":
                        ivIcon.setImageResource(R.drawable.ic_bike);
                        break;
                    default:
                        ivIcon.setImageResource(R.drawable.ic_run);
                        break;
                }
            }
        }
    }
}
