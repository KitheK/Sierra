package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.sierra.R;
import com.example.sierra.model.FeedPost;
import java.util.ArrayList;
import java.util.List;

public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.ViewHolder> {

    private final List<FeedPost> posts = new ArrayList<>();
    private OnPostActionListener actionListener;

    public interface OnPostActionListener {
        void onAddToScrapbook(FeedPost post);
    }

    public FeedAdapter(List<FeedPost> posts) {
        if (posts != null) {
            this.posts.addAll(posts);
        }
    }

    public void submitList(List<FeedPost> updatedPosts) {
        posts.clear();
        if (updatedPosts != null) {
            posts.addAll(updatedPosts);
        }
        notifyDataSetChanged();
    }

    public void setOnPostActionListener(OnPostActionListener listener) {
        this.actionListener = listener;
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
        holder.tvDistance.setText(post.distance);
        holder.tvElevation.setText(post.elevation);
        holder.tvTime.setText(post.duration);
        holder.tvLikes.setText("♥ " + post.likes);
        holder.tvComments.setText("💬 " + post.comments);
        holder.tvShares.setText(post.shares + " shares");

        if (post.imageUri != null && !post.imageUri.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(post.imageUri)
                    .centerCrop()
                    .into(holder.ivPostPhoto);
        } else {
            holder.ivPostPhoto.setImageDrawable(null);
            holder.ivPostPhoto.setBackgroundColor(holder.itemView.getContext().getResources().getColor(R.color.primary));
        }

        holder.btnMore.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onAddToScrapbook(post);
            }
        });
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
        final ImageView ivPostPhoto;
        final View btnMore;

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
            ivPostPhoto = view.findViewById(R.id.iv_post_photo);
            btnMore = view.findViewById(R.id.btn_post_more);
        }
    }
}
