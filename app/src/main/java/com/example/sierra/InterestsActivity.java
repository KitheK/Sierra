package com.example.sierra;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class InterestsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interests);

        RecyclerView rvInterests = findViewById(R.id.rv_interests);
        rvInterests.setLayoutManager(new LinearLayoutManager(this));

        List<Interest> interests = new ArrayList<>();
        interests.add(new Interest("Running", R.drawable.ic_run, true));
        interests.add(new Interest("Hiking", R.drawable.ic_hiking, true));
        interests.add(new Interest("Cycling", R.drawable.ic_bike, false));
        interests.add(new Interest("Nature", R.drawable.ic_nature, false));

        InterestsAdapter adapter = new InterestsAdapter(interests);
        rvInterests.setAdapter(adapter);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        findViewById(R.id.btn_continue).setOnClickListener(v -> {
            StringBuilder selected = new StringBuilder();
            for (Interest interest : interests) {
                if (interest.isSelected) {
                    if (selected.length() > 0) selected.append(",");
                    selected.append(interest.name);
                }
            }

            SharedPreferences prefs = getSharedPreferences("sierra_prefs", MODE_PRIVATE);
            prefs.edit().putString("interests", selected.toString()).apply();

            startActivity(new Intent(this, LocationPermissionActivity.class));
        });

        findViewById(R.id.btn_skip).setOnClickListener(v -> {
            startActivity(new Intent(this, LocationPermissionActivity.class));
        });
    }

    static class Interest {
        String name;
        int iconRes;
        boolean isSelected;

        Interest(String name, int iconRes, boolean isSelected) {
            this.name = name;
            this.iconRes = iconRes;
            this.isSelected = isSelected;
        }
    }

    class InterestsAdapter extends RecyclerView.Adapter<InterestsAdapter.ViewHolder> {
        List<Interest> items;

        InterestsAdapter(List<Interest> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_interest, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Interest item = items.get(position);
            holder.name.setText(item.name);
            holder.icon.setImageResource(item.iconRes);

            if (item.isSelected) {
                holder.card.setStrokeColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_light));
                holder.checkIcon.setVisibility(View.VISIBLE);
            } else {
                holder.card.setStrokeColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.slate_400));
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
                holder.checkIcon.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                item.isSelected = !item.isSelected;
                notifyItemChanged(position);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView name;
            ImageView icon;
            ImageView checkIcon;
            MaterialCardView card;

            ViewHolder(View view) {
                super(view);
                name = view.findViewById(R.id.interest_name);
                icon = view.findViewById(R.id.interest_icon);
                checkIcon = view.findViewById(R.id.check_icon);
                card = view.findViewById(R.id.interest_card);
            }
        }
    }
}
