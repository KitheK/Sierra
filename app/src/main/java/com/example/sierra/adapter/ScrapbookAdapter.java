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
import com.example.sierra.data.entity.ScrapbookEntryEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScrapbookAdapter extends RecyclerView.Adapter<ScrapbookAdapter.ViewHolder> {
    private final List<ScrapbookEntryEntity> entries = new ArrayList<>();

    public void submitList(List<ScrapbookEntryEntity> updatedEntries) {
        entries.clear();
        if (updatedEntries != null) {
            entries.addAll(updatedEntries);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_scrapbook_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScrapbookEntryEntity entry = entries.get(position);
        holder.tvTitle.setText(entry.title);
        holder.tvNote.setText(entry.note == null ? "" : entry.note);
        String date = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date(entry.createdAt));
        holder.tvMeta.setText("Saved " + date + " • routeId=" + safeId(entry.routeId) + " • activityId=" + safeId(entry.activityId));

        if (entry.imageUri != null && !entry.imageUri.isEmpty()) {
            Glide.with(holder.itemView.getContext()).load(entry.imageUri).centerCrop().into(holder.ivImage);
        } else {
            holder.ivImage.setImageDrawable(null);
            holder.ivImage.setBackgroundColor(holder.itemView.getContext().getResources().getColor(R.color.primary_light_strong));
        }
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    private String safeId(Long value) {
        return value == null ? "-" : String.valueOf(value);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImage;
        final TextView tvTitle;
        final TextView tvNote;
        final TextView tvMeta;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_scrapbook_photo);
            tvTitle = itemView.findViewById(R.id.tv_scrapbook_title);
            tvNote = itemView.findViewById(R.id.tv_scrapbook_note);
            tvMeta = itemView.findViewById(R.id.tv_scrapbook_meta);
        }
    }
}
