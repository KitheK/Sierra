package com.example.sierra.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sierra.R;
import com.example.sierra.model.Group;
import java.util.ArrayList;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.ViewHolder> {
    private static final int TYPE_GROUP = 0;
    private static final int TYPE_ADD = 1;

    private final List<Group> groups = new ArrayList<>();
    private Runnable onAddClickListener;
    private boolean showAddAction;

    public GroupAdapter(List<Group> groups) {
        if (groups != null) {
            this.groups.addAll(groups);
        }
    }

    public void submitList(List<Group> updatedGroups) {
        groups.clear();
        if (updatedGroups != null) {
            groups.addAll(updatedGroups);
        }
        notifyDataSetChanged();
    }

    public void setOnAddClickListener(Runnable onAddClickListener) {
        this.onAddClickListener = onAddClickListener;
    }

    public void setShowAddAction(boolean showAddAction) {
        this.showAddAction = showAddAction;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return showAddAction && position == groups.size() ? TYPE_ADD : TYPE_GROUP;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = viewType == TYPE_ADD ? R.layout.item_group_add : R.layout.item_group;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_ADD) {
            holder.itemView.setOnClickListener(v -> {
                if (onAddClickListener != null) onAddClickListener.run();
            });
            return;
        }
        Group group = groups.get(position);
        if (holder.tvName != null) holder.tvName.setText(group.name);
        if (holder.ivIcon != null) holder.ivIcon.setImageResource(group.iconResId);
        holder.itemView.setOnClickListener(null);
    }

    @Override
    public int getItemCount() {
        return groups.size() + (showAddAction ? 1 : 0);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvName;

        ViewHolder(View view) {
            super(view);
            ivIcon = view.findViewById(R.id.iv_group);
            tvName = view.findViewById(R.id.tv_group_name);
        }
    }
}
