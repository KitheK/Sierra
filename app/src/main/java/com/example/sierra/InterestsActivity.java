package com.example.sierra;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InterestsActivity extends AppCompatActivity {

    private int currentPage = 0;
    private static final int TOTAL_PAGES = 3;

    private final List<List<Option>> pages = new ArrayList<>();
    private final Set<String> selectedActivities = new HashSet<>();
    private final Set<String> selectedMotivations = new HashSet<>();
    private final Set<String> selectedSocial = new HashSet<>();

    private RecyclerView rvOptions;
    private OptionsAdapter adapter;
    private TextView tvTitle, tvSubtitle, tvFooterHint;
    private MaterialButton btnContinue;
    private View indicator1, indicator2, indicator3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interests);

        initViews();
        buildPages();
        setupButtons();
        showPage(0);
    }

    private void initViews() {
        rvOptions = findViewById(R.id.rv_interests);
        tvTitle = findViewById(R.id.tv_page_title);
        tvSubtitle = findViewById(R.id.tv_page_subtitle);
        tvFooterHint = findViewById(R.id.tv_footer_hint);
        btnContinue = findViewById(R.id.btn_continue);
        indicator1 = findViewById(R.id.indicator_1);
        indicator2 = findViewById(R.id.indicator_2);
        indicator3 = findViewById(R.id.indicator_3);

        rvOptions.setLayoutManager(new LinearLayoutManager(this));
    }

    private void buildPages() {
        List<Option> activities = new ArrayList<>();
        activities.add(new Option("Hiking", R.drawable.ic_hiking));
        activities.add(new Option("Cycling", R.drawable.ic_bike));
        activities.add(new Option("Running", R.drawable.ic_run));
        activities.add(new Option("Camping", R.drawable.ic_nature));
        activities.add(new Option("Trail Running", R.drawable.ic_run));
        activities.add(new Option("Mountain Biking", R.drawable.ic_bike));
        activities.add(new Option("Rock Climbing", R.drawable.ic_generic));
        activities.add(new Option("Kayaking", R.drawable.ic_generic));
        activities.add(new Option("Backpacking", R.drawable.ic_hiking));

        List<Option> motivations = new ArrayList<>();
        motivations.add(new Option("Exploring new places", R.drawable.ic_explore));
        motivations.add(new Option("Staying fit & healthy", R.drawable.ic_run));
        motivations.add(new Option("Challenging myself", R.drawable.ic_hiking));
        motivations.add(new Option("Enjoying nature", R.drawable.ic_nature));
        motivations.add(new Option("Clearing my mind", R.drawable.ic_generic));
        motivations.add(new Option("Photography & scenery", R.drawable.ic_generic));
        motivations.add(new Option("Tracking my progress", R.drawable.ic_routes));

        List<Option> social = new ArrayList<>();
        social.add(new Option("Solo — I prefer going alone", R.drawable.ic_person));
        social.add(new Option("With a partner or friend", R.drawable.ic_people));
        social.add(new Option("Small group outings", R.drawable.ic_community));
        social.add(new Option("Joining local clubs & events", R.drawable.ic_community));
        social.add(new Option("Following others' routes", R.drawable.ic_routes));
        social.add(new Option("Sharing my own routes", R.drawable.ic_near_me));

        pages.add(activities);
        pages.add(motivations);
        pages.add(social);
    }

    private void setupButtons() {
        btnContinue.setOnClickListener(v -> {
            if (currentPage < TOTAL_PAGES - 1) {
                showPage(currentPage + 1);
            } else {
                saveAll();
                navigateToLocationPermission();
            }
        });

        findViewById(R.id.btn_skip).setOnClickListener(v -> navigateToLocationPermission());

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            if (currentPage > 0) {
                showPage(currentPage - 1);
            } else {
                finish();
            }
        });
    }

    private void showPage(int page) {
        currentPage = page;

        Set<String> currentSelection;
        switch (page) {
            case 0:
                tvTitle.setText("What activities do\nyou enjoy?");
                tvSubtitle.setText("Pick the activities you love — we'll tailor your experience.");
                btnContinue.setText("Continue");
                currentSelection = selectedActivities;
                break;
            case 1:
                tvTitle.setText("What drives you\noutdoors?");
                tvSubtitle.setText("Tell us what makes these activities enjoyable for you.");
                btnContinue.setText("Continue");
                currentSelection = selectedMotivations;
                break;
            default:
                tvTitle.setText("How do you like\nto get out there?");
                tvSubtitle.setText("Let us know how social you'd like your outdoor experience to be.");
                btnContinue.setText("Finish");
                currentSelection = selectedSocial;
                break;
        }

        updateIndicators(page);

        adapter = new OptionsAdapter(pages.get(page), currentSelection);
        rvOptions.setAdapter(adapter);
        rvOptions.scrollToPosition(0);
    }

    private void updateIndicators(int page) {
        int activeColor = ContextCompat.getColor(this, R.color.primary);
        int inactiveColor = ContextCompat.getColor(this, R.color.slate_400);

        indicator1.setBackgroundTintList(android.content.res.ColorStateList.valueOf(page == 0 ? activeColor : inactiveColor));
        indicator2.setBackgroundTintList(android.content.res.ColorStateList.valueOf(page == 1 ? activeColor : inactiveColor));
        indicator3.setBackgroundTintList(android.content.res.ColorStateList.valueOf(page == 2 ? activeColor : inactiveColor));

        indicator1.getLayoutParams().width = dpToPx(page == 0 ? 40 : 24);
        indicator2.getLayoutParams().width = dpToPx(page == 1 ? 40 : 24);
        indicator3.getLayoutParams().width = dpToPx(page == 2 ? 40 : 24);

        indicator1.requestLayout();
        indicator2.requestLayout();
        indicator3.requestLayout();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void saveAll() {
        SharedPreferences prefs = getSharedPreferences("sierra_prefs", MODE_PRIVATE);
        prefs.edit()
                .putStringSet("user_activities", selectedActivities)
                .putStringSet("user_motivations", selectedMotivations)
                .putStringSet("user_social", selectedSocial)
                .apply();
    }

    private void navigateToLocationPermission() {
        Intent intent = new Intent(this, LocationPermissionActivity.class);
        startActivity(intent);
        finish();
    }

    static class Option {
        String name;
        int iconRes;

        Option(String name, int iconRes) {
            this.name = name;
            this.iconRes = iconRes;
        }
    }

    class OptionsAdapter extends RecyclerView.Adapter<OptionsAdapter.VH> {
        private final List<Option> items;
        private final Set<String> selected;

        OptionsAdapter(List<Option> items, Set<String> selected) {
            this.items = items;
            this.selected = selected;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_interest, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Option opt = items.get(position);
            boolean isSelected = selected.contains(opt.name);

            h.tvName.setText(opt.name);
            h.ivIcon.setImageResource(opt.iconRes);
            h.checkIcon.setVisibility(isSelected ? View.VISIBLE : View.GONE);

            h.card.setBackgroundResource(
                    isSelected ? R.drawable.bg_card_selected : R.drawable.bg_card_unselected);

            int iconBgColor = isSelected
                    ? ContextCompat.getColor(h.itemView.getContext(), R.color.primary)
                    : ContextCompat.getColor(h.itemView.getContext(), R.color.primary_light);
            h.iconBg.setBackgroundTintList(android.content.res.ColorStateList.valueOf(iconBgColor));

            int iconTint = isSelected
                    ? ContextCompat.getColor(h.itemView.getContext(), R.color.white)
                    : ContextCompat.getColor(h.itemView.getContext(), R.color.primary);
            h.ivIcon.setImageTintList(android.content.res.ColorStateList.valueOf(iconTint));

            h.card.setOnClickListener(v -> {
                if (selected.contains(opt.name)) {
                    selected.remove(opt.name);
                } else {
                    selected.add(opt.name);
                }
                notifyItemChanged(position);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class VH extends RecyclerView.ViewHolder {
            FrameLayout card;
            FrameLayout iconBg;
            ImageView ivIcon, checkIcon;
            TextView tvName;

            VH(View v) {
                super(v);
                card = v.findViewById(R.id.interest_card);
                iconBg = v.findViewById(R.id.icon_bg);
                ivIcon = v.findViewById(R.id.interest_icon);
                tvName = v.findViewById(R.id.interest_name);
                checkIcon = v.findViewById(R.id.check_icon);
            }
        }
    }
}
