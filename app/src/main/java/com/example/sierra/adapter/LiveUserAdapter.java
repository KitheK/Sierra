package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.R;
import com.example.sierra.model.LiveUser;

import java.util.ArrayList;
import java.util.List;

public class LiveUserAdapter extends RecyclerView.Adapter<LiveUserAdapter.ViewHolder> {
    private final List<LiveUser> users = new ArrayList<>();

    public LiveUserAdapter(List<LiveUser> users) {
        if (users != null) this.users.addAll(users);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_live_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LiveUser user = users.get(position);
        holder.tvName.setText(user.name);
        holder.tvTrail.setText(user.trail);
        holder.onlineIndicator.setVisibility(user.online ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvTrail;
        final View onlineIndicator;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_live_name);
            tvTrail = itemView.findViewById(R.id.tv_live_trail);
            onlineIndicator = itemView.findViewById(R.id.view_online_indicator);
        }
    }
}
