package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.R;
import com.example.sierra.model.FeedPost;
import java.util.List;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.ViewHolder> {

    private final List<FeedPost> posts;

    public FeedAdapter(List<FeedPost> posts) {
        this.posts = posts;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_feed_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedPost post = posts.get(position);

        holder.tvUserName.setText(post.userName);
        holder.tvPostInfo.setText(post.timeAgo + " • " + post.trailName);
        holder.tvDistance.setText(String.format("%.1f mi", post.distanceMiles));
        holder.tvElevation.setText(post.elevationFt + " ft");
        holder.tvTime.setText(post.duration);
        holder.tvLikes.setText("♥ " + post.likes);
        holder.tvComments.setText("💬 " + post.comments);
        holder.tvShares.setText(post.shares + " shares");
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvUserName;
        final TextView tvPostInfo;
        final TextView tvDistance;
        final TextView tvElevation;
        final TextView tvTime;
        final TextView tvLikes;
        final TextView tvComments;
        final TextView tvShares;

        ViewHolder(View view) {
            super(view);
            tvUserName = view.findViewById(R.id.tv_user_name);
            tvPostInfo = view.findViewById(R.id.tv_post_info);
            tvDistance = view.findViewById(R.id.tv_distance);
            tvElevation = view.findViewById(R.id.tv_elevation);
            tvTime = view.findViewById(R.id.tv_time);
            tvLikes = view.findViewById(R.id.tv_likes);
            tvComments = view.findViewById(R.id.tv_comments);
            tvShares = view.findViewById(R.id.tv_shares);
        }
    }
}
