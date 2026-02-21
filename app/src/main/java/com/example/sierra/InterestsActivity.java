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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class InterestsActivity extends AppCompatActivity {

    private List<Interest> interests;
    private InterestsAdapter adapter;
    private List<String> selectedInterests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interests);

        setupInterests();
        setupRecyclerView();
        setupButtons();
    }

    private void setupInterests() {
        interests = new ArrayList<>();
        interests.add(new Interest("Hiking", R.drawable.ic_hiking));
        interests.add(new Interest("Cycling", R.drawable.ic_bike));
        interests.add(new Interest("Running", R.drawable.ic_run));
        interests.add(new Interest("Camping", R.drawable.ic_nature));
        interests.add(new Interest("Photography", R.drawable.ic_generic));
        interests.add(new Interest("Bird Watching", R.drawable.ic_generic));
        interests.add(new Interest("Rock Climbing", R.drawable.ic_generic));
        interests.add(new Interest("Kayaking", R.drawable.ic_generic));
        interests.add(new Interest("Fishing", R.drawable.ic_generic));
        interests.add(new Interest("Trail Running", R.drawable.ic_run));
        interests.add(new Interest("Mountain Biking", R.drawable.ic_bike));
        interests.add(new Interest("Backpacking", R.drawable.ic_hiking));
    }

    private void setupRecyclerView() {
        RecyclerView rv = findViewById(R.id.rv_interests);
        rv.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new InterestsAdapter();
        rv.setAdapter(adapter);
    }

    private void setupButtons() {
        MaterialButton btnContinue = findViewById(R.id.btn_continue);
        TextView btnSkip = findViewById(R.id.btn_skip);
        View btnBack = findViewById(R.id.btn_back);

        btnContinue.setOnClickListener(v -> {
            saveInterests();
            navigateToLocationPermission();
        });

        btnSkip.setOnClickListener(v -> navigateToLocationPermission());
        
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void saveInterests() {
        SharedPreferences prefs = getSharedPreferences("sierra_prefs", MODE_PRIVATE);
        prefs.edit().putStringSet("user_interests", new java.util.HashSet<>(selectedInterests)).apply();
    }

    private void navigateToLocationPermission() {
        Intent intent = new Intent(this, LocationPermissionActivity.class);
        startActivity(intent);
        finish();
    }

    static class Interest {
        String name;
        int iconRes;
        boolean isSelected = false;

        Interest(String name, int iconRes) {
            this.name = name;
            this.iconRes = iconRes;
        }
    }

    class InterestsAdapter extends RecyclerView.Adapter<InterestsAdapter.ViewHolder> {
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_interest, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Interest interest = interests.get(position);
            holder.tvName.setText(interest.name);
            holder.ivIcon.setImageResource(interest.iconRes);
            holder.itemView.setSelected(interest.isSelected);
            holder.itemView.setAlpha(interest.isSelected ? 1.0f : 0.6f);

            holder.itemView.setOnClickListener(v -> {
                interest.isSelected = !interest.isSelected;
                if (interest.isSelected) {
                    selectedInterests.add(interest.name);
                } else {
                    selectedInterests.remove(interest.name);
                }
                notifyItemChanged(position);
            });
        }

        @Override
        public int getItemCount() {
            return interests.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivIcon;
            TextView tvName;

            ViewHolder(View v) {
                super(v);
                ivIcon = v.findViewById(R.id.interest_icon);
                tvName = v.findViewById(R.id.interest_name);
            }
        }
    }
}
