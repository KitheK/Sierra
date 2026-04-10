package com.example.sierra.adapter;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sierra.R;
import com.example.sierra.model.ActivityScrapbookItem;

import java.util.ArrayList;
import java.util.List;

public class ActivityScrapbookAdapter extends RecyclerView.Adapter<ActivityScrapbookAdapter.ViewHolder> {
    private final List<ActivityScrapbookItem> items = new ArrayList<>();

    public void submitList(List<ActivityScrapbookItem> updatedItems) {
        items.clear();
        if (updatedItems != null) {
            items.addAll(updatedItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity_scrapbook, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvType;
        private final TextView tvTitle;
        private final TextView tvSubtitle;
        private final TextView tvDetails;
        private final ImageView ivPhoto;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tv_scrapbook_type);
            tvTitle = itemView.findViewById(R.id.tv_scrapbook_title);
            tvSubtitle = itemView.findViewById(R.id.tv_scrapbook_subtitle);
            tvDetails = itemView.findViewById(R.id.tv_scrapbook_details);
            ivPhoto = itemView.findViewById(R.id.iv_scrapbook_photo);
        }

        void bind(ActivityScrapbookItem item) {
            tvTitle.setText(item.title);
            tvSubtitle.setText(item.subtitle);
            tvDetails.setText(item.detailLine);

            if (item.type == ActivityScrapbookItem.ItemType.COMMUNITY_POST) {
                tvType.setText("Community Post");
            } else {
                tvType.setText("Recorded Activity");
            }

            if (item.imageUri != null && !item.imageUri.trim().isEmpty()) {
                ivPhoto.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext())
                        .load(Uri.parse(item.imageUri))
                        .centerCrop()
                        .into(ivPhoto);
            } else {
                ivPhoto.setVisibility(View.GONE);
            }
        }
    }
}
