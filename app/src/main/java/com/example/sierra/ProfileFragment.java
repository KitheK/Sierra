package com.example.sierra;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sierra.adapter.ActivityScrapbookAdapter;
import com.example.sierra.adapter.EventAdapter;
import com.example.sierra.adapter.RouteAdapter;
import com.example.sierra.model.ActivityScrapbookItem;
import com.example.sierra.model.Event;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.auth.AuthManager;
import com.example.sierra.data.repository.ActivityRepository;
import com.example.sierra.data.repository.ActivityScrapbookRepository;
import com.example.sierra.data.repository.RouteRepository;
import com.example.sierra.data.repository.SampleEventsRepository;
import com.example.sierra.data.repository.UserRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileFragment extends Fragment {
    private static final String TAG = "ProfileFragment";

    private UserRepository userRepository;
    private ActivityRepository activityRepository;
    private ActivityScrapbookRepository activityScrapbookRepository;
    private RouteRepository routeRepository;
    private ActivityScrapbookAdapter activityScrapbookAdapter;
    private RouteAdapter routeAdapter;
    private EventAdapter upcomingEventsAdapter;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String currentUserId = "local_user";
    private String currentUserName = "Sierra User";
    private LiveData<List<ActivityScrapbookItem>> mergedFeedLiveData;
    private LiveData<List<RouteEntity>> allRoutesLiveData;

    /** 0 = Activity, 1 = My Routes (with sub-tabs). */
    private int selectedTabIndex = 0;
    /** Under My Routes: 0 upcoming events, 1 created, 2 saved (hearted discovery). */
    private int myRoutesSubIndex = 0;
    private List<TabItem> tabItems;

    private LinearLayout barChartContainer, dayLabelsContainer, achievementsContainer;
    private LinearLayout achievementsSection;
    private LinearLayout weeklyActivitySection;
    private View scrollMyRoutesSubtabs;
    private TextView chipMyUpcoming, chipMyCreated, chipMySaved;
    private TextView tvUpcomingEventsHeader;
    private RecyclerView rvActivities, rvTabs, rvUpcomingEvents;
    private LinearLayout emptyState;
    private TextView tvEmptyMessage;

    static class TabItem {
        String name;
        TabItem(String name) { this.name = name; }
    }

    static class Achievement {
        String name;
        int iconRes;
        boolean unlocked;

        Achievement(String name, int iconRes, boolean unlocked) {
            this.name = name;
            this.iconRes = iconRes;
            this.unlocked = unlocked;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        userRepository = new UserRepository(requireActivity().getApplication());
        activityRepository = new ActivityRepository(requireActivity().getApplication());
        activityScrapbookRepository = new ActivityScrapbookRepository(requireActivity().getApplication());
        routeRepository = new RouteRepository(requireActivity().getApplication());
        AuthManager authManager = AuthManager.getInstance(requireContext());
        currentUserId = authManager.getCurrentUserId();
        currentUserName = authManager.getCurrentUserName();

        userRepository.ensureDefaultProfile();

        barChartContainer = view.findViewById(R.id.bar_chart_container);
        dayLabelsContainer = view.findViewById(R.id.day_labels_container);
        achievementsContainer = view.findViewById(R.id.achievements_container);
        achievementsSection = view.findViewById(R.id.achievements_section);
        weeklyActivitySection = view.findViewById(R.id.weekly_activity_section);
        scrollMyRoutesSubtabs = view.findViewById(R.id.scroll_my_routes_subtabs);
        chipMyUpcoming = view.findViewById(R.id.chip_my_upcoming);
        chipMyCreated = view.findViewById(R.id.chip_my_created);
        chipMySaved = view.findViewById(R.id.chip_my_saved);
        tvUpcomingEventsHeader = view.findViewById(R.id.tv_upcoming_events_header);
        rvActivities = view.findViewById(R.id.rv_activities);
        rvUpcomingEvents = view.findViewById(R.id.rv_upcoming_events);
        rvTabs = view.findViewById(R.id.rv_profile_tabs);
        emptyState = view.findViewById(R.id.empty_state);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);

        scrollMyRoutesSubtabs.setVisibility(View.GONE);
        tvUpcomingEventsHeader.setVisibility(View.GONE);
        rvUpcomingEvents.setVisibility(View.GONE);

        view.findViewById(R.id.btn_settings).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));
        view.findViewById(R.id.btn_open_scrapbook).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ScrapbookActivity.class)));
        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        view.findViewById(R.id.btn_share).setOnClickListener(v -> shareProfile(view));

        setupTabs();
        setupActivityList();
        observeData(view);
        buildWeeklyChart();
        buildAchievements();

        return view;
    }

    private void setupTabs() {
        tabItems = Arrays.asList(
                new TabItem("Activity")
        );
        rvTabs.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvTabs.setAdapter(new TabAdapter());
    }

    private void setupMyRoutesSubTabs() {
        chipMyUpcoming.setOnClickListener(v -> setMyRoutesSubIndex(0));
        chipMyCreated.setOnClickListener(v -> setMyRoutesSubIndex(1));
        chipMySaved.setOnClickListener(v -> setMyRoutesSubIndex(2));
    }

    private void setMyRoutesSubIndex(int index) {
        myRoutesSubIndex = index;
        applyMyRoutesChipStyles();
        if (selectedTabIndex == 1) {
            applyMyRoutesSubContent();
        }
    }

    private void applyMyRoutesChipStyles() {
        TextView[] chips = {chipMyUpcoming, chipMyCreated, chipMySaved};
        for (int i = 0; i < chips.length; i++) {
            boolean sel = i == myRoutesSubIndex;
            chips[i].setBackgroundResource(sel ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            chips[i].setTextColor(ContextCompat.getColor(requireContext(), sel ? R.color.white : R.color.text_light));
        }
    }

    private void shareProfile(View root) {
        TextView tvName = root.findViewById(R.id.tv_user_name);
        TextView tvLocation = root.findViewById(R.id.tv_user_location);
        TextView tvRoutes = root.findViewById(R.id.tv_total_routes);
        TextView tvDistance = root.findViewById(R.id.tv_total_distance);

        String summary = "Check out my Sierra profile!\n"
                + "Name: " + tvName.getText() + "\n"
                + "Location: " + tvLocation.getText() + "\n"
                + "Routes: " + tvRoutes.getText() + "\n"
                + "Distance: " + tvDistance.getText() + "\n"
                + "Join me on Sierra.";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Sierra Profile");
        shareIntent.putExtra(Intent.EXTRA_TEXT, summary);
        startActivity(Intent.createChooser(shareIntent, "Share profile"));
    }

    private void setupActivityList() {
        rvActivities.setLayoutManager(new LinearLayoutManager(getContext()));
        activityScrapbookAdapter = new ActivityScrapbookAdapter();
        routeAdapter = new RouteAdapter();
        routeAdapter.setOnRouteClickListener(route -> {
            Intent i = new Intent(requireContext(), RouteDetailsActivity.class);
            i.putExtra("route_id", route.id);
            startActivity(i);
        });
        rvActivities.setAdapter(activityScrapbookAdapter);
    }

    private void observeData(View view) {
        TextView tvName = view.findViewById(R.id.tv_user_name);
        TextView tvLocation = view.findViewById(R.id.tv_user_location);
        TextView tvTotalRoutes = view.findViewById(R.id.tv_total_routes);
        TextView tvTotalDistance = view.findViewById(R.id.tv_total_distance);
        TextView tvTotalElevation = view.findViewById(R.id.tv_total_elevation);
        TextView tvMember = view.findViewById(R.id.tv_member_since);

        userRepository.getProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                tvName.setText(profile.name);
                tvLocation.setText(profile.location);
                tvTotalRoutes.setText(String.valueOf(profile.totalRoutes));
                applyDistanceLabel(tvTotalDistance, profile.totalDistanceKm);
                double elevMeters = profile.totalElevationKm * 1000.0;
                tvTotalElevation.setText(String.format(Locale.US, "%.0f", elevMeters));

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy", Locale.getDefault());
                String year = sdf.format(new Date(profile.memberSince));
                tvMember.setText("MEMBER SINCE " + year);
            }
        });

        observeTabSources();
        loadTabContent();
    }

    /** Figma-style: bold distance value with smaller, muted " km" suffix. */
    private void applyDistanceLabel(TextView tv, double totalDistanceKm) {
        String num = String.format(Locale.US, "%.0f", totalDistanceKm);
        String suffix = " km";
        SpannableString ss = new SpannableString(num + suffix);
        int secondary = ContextCompat.getColor(requireContext(), R.color.slate_500);
        ss.setSpan(new RelativeSizeSpan(0.58f), num.length(), ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(secondary), num.length(), ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tv.setText(ss);
    }

    private void observeTabSources() {
        mergedFeedLiveData = activityScrapbookRepository.getMergedFeed();
        mergedFeedLiveData.observe(getViewLifecycleOwner(), items -> {
            if (selectedTabIndex != 0) return;
            if (items != null && !items.isEmpty()) {
                activityScrapbookAdapter.submitList(items);
                emptyState.setVisibility(View.GONE);
                rvActivities.setVisibility(View.VISIBLE);
            } else {
                emptyState.setVisibility(View.VISIBLE);
                rvActivities.setVisibility(View.GONE);
                tvEmptyMessage.setText("No scrapbook activity yet. Post or record an activity.");
            }
        });

    }

    private void loadTabContent() {
        Log.i(TAG, "loadTabContent tab=" + selectedTabIndex);
        scrollMyRoutesSubtabs.setVisibility(View.GONE);
        tvUpcomingEventsHeader.setVisibility(View.GONE);
        rvUpcomingEvents.setVisibility(View.GONE);
        weeklyActivitySection.setVisibility(View.VISIBLE);

        rvActivities.setAdapter(activityScrapbookAdapter);
        List<ActivityScrapbookItem> items = mergedFeedLiveData != null ? mergedFeedLiveData.getValue() : null;
        if (items != null && !items.isEmpty()) {
            activityScrapbookAdapter.submitList(items);
            emptyState.setVisibility(View.GONE);
            rvActivities.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.VISIBLE);
            rvActivities.setVisibility(View.GONE);
            tvEmptyMessage.setText("No scrapbook activity yet. Post or record an activity.");
        }
    }

    private void applyMyRoutesSubContent() {
        rvActivities.setAdapter(routeAdapter);
        List<RouteEntity> all = allRoutesLiveData != null ? allRoutesLiveData.getValue() : null;

        if (myRoutesSubIndex == 0) {
            tvUpcomingEventsHeader.setVisibility(View.VISIBLE);
            rvUpcomingEvents.setVisibility(View.VISIBLE);
            rvActivities.setVisibility(View.GONE);
            List<Event> ev = SampleEventsRepository.getUpcomingEvents();
            upcomingEventsAdapter.submitList(ev);
            if (ev != null && !ev.isEmpty()) {
                emptyState.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.VISIBLE);
                tvEmptyMessage.setText("No upcoming events.");
            }
            return;
        }

        tvUpcomingEventsHeader.setVisibility(View.GONE);
        rvUpcomingEvents.setVisibility(View.GONE);
        rvActivities.setVisibility(View.VISIBLE);

        List<RouteEntity> list;
        String emptyMsg;
        if (myRoutesSubIndex == 1) {
            list = filterCreatedRoutes(all);
            emptyMsg = "No routes created yet.";
        } else {
            list = filterSavedRoutes(all);
            emptyMsg = "No saved routes yet. Heart routes on Discover.";
        }
        if (!list.isEmpty()) {
            routeAdapter.submitList(list);
            emptyState.setVisibility(View.GONE);
            rvActivities.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.VISIBLE);
            rvActivities.setVisibility(View.GONE);
            tvEmptyMessage.setText(emptyMsg);
        }
    }

    private List<RouteEntity> filterCreatedRoutes(@Nullable List<RouteEntity> routes) {
        List<RouteEntity> out = new ArrayList<>();
        if (routes == null) return out;
        for (RouteEntity r : routes) {
            if (r == null) continue;
            if (isCreatedByCurrentUser(r)) {
                out.add(r);
            }
        }
        return out;
    }

    /** Saved from Discover (hearted / discovery rows), excluding routes you created yourself. */
    private List<RouteEntity> filterSavedRoutes(@Nullable List<RouteEntity> routes) {
        List<RouteEntity> out = new ArrayList<>();
        if (routes == null) return out;
        for (RouteEntity r : routes) {
            if (r == null) continue;
            if (isCreatedByCurrentUser(r)) continue;
            boolean fromDiscover = r.discoverySourceId != null && !r.discoverySourceId.trim().isEmpty();
            if (r.userSaved || fromDiscover) {
                out.add(r);
            }
        }
        return out;
    }

    private boolean isCreatedByCurrentUser(RouteEntity route) {
        if (route == null) return false;
        boolean byId = route.creatorUserId != null && route.creatorUserId.equals(currentUserId);
        boolean byName = route.creatorName != null && route.creatorName.equals(currentUserName);
        return byId || byName;
    }

    private void buildWeeklyChart() {
        String[] dayLabels = {"M", "T", "W", "T", "F", "S", "S"};

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        int today = cal.get(Calendar.DAY_OF_WEEK);
        int mondayOffset = (today == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - today);
        cal.add(Calendar.DAY_OF_YEAR, mondayOffset);

        long[] dayStarts = new long[7];
        long[] dayEnds = new long[7];
        for (int i = 0; i < 7; i++) {
            dayStarts[i] = cal.getTimeInMillis();
            cal.add(Calendar.DAY_OF_YEAR, 1);
            dayEnds[i] = cal.getTimeInMillis();
        }

        final int todayIndex = -mondayOffset;

        activityRepository.getStatsSnapshot((actCount, totalDist, totalElev, maxSingle) -> {
            double[] dailyDistances = new double[7];
            final int[] completedQueries = {0};

            for (int i = 0; i < 7; i++) {
                final int idx = i;
                activityRepository.getDayDistance(dayStarts[i], dayEnds[i], dist -> {
                    dailyDistances[idx] = dist;
                    completedQueries[0]++;
                    if (completedQueries[0] == 7) {
                        mainHandler.post(() -> renderBarChart(dailyDistances, dayLabels, todayIndex));
                    }
                });
            }
        });

        dayLabelsContainer.removeAllViews();
        for (String label : dayLabels) {
            TextView tv = new TextView(getContext());
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            tv.setGravity(Gravity.CENTER);
            tv.setText(label);
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.slate_500));
            tv.setTextSize(11);
            dayLabelsContainer.addView(tv);
        }
    }

    private void renderBarChart(double[] distances, String[] labels, int todayIndex) {
        barChartContainer.removeAllViews();

        double maxDist = 1;
        for (double d : distances) {
            if (d > maxDist) maxDist = d;
        }

        for (int i = 0; i < 7; i++) {
            LinearLayout col = new LinearLayout(getContext());
            LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            colParams.setMargins(4, 0, 4, 0);
            col.setLayoutParams(colParams);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            col.setOrientation(LinearLayout.VERTICAL);

            View bar = new View(getContext());
            int barHeightDp;
            if (distances[i] > 0) {
                barHeightDp = Math.max(8, (int) (100 * distances[i] / maxDist));
            } else {
                barHeightDp = 8;
            }
            float density = getResources().getDisplayMetrics().density;
            int barHeightPx = (int) (barHeightDp * density);
            int barWidthPx = (int) (24 * density);

            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(barWidthPx, barHeightPx);
            bar.setLayoutParams(barParams);

            if (distances[i] > 0) {
                boolean isToday = i == todayIndex;
                if (isToday) {
                    bar.setBackgroundResource(R.drawable.bg_bar);
                } else {
                    bar.setBackgroundResource(R.drawable.bg_bar);
                    bar.setAlpha(0.5f);
                }
            } else {
                bar.setBackgroundResource(R.drawable.bg_bar_empty);
            }

            col.addView(bar);
            barChartContainer.addView(col);
        }
    }

    private void buildAchievements() {
        activityRepository.getStatsSnapshot((activityCount, totalDistMeters, totalElevMeters, maxSingleDistMeters) -> {
            List<Achievement> achievements = new ArrayList<>();

            double totalDistKm = totalDistMeters / 1000.0;
            double totalElevKm = totalElevMeters / 1000.0;
            double maxSingleKm = maxSingleDistMeters / 1000.0;

            // Summit Seeker: 1000m total elevation
            achievements.add(new Achievement("Summit\nSeeker", R.drawable.ic_elevation, totalElevMeters >= 1000));

            // Trail Blazer: 10 activities
            achievements.add(new Achievement("Trail\nBlazer", R.drawable.ic_hiking, activityCount >= 10));

            // Wilderness Pro: 100km total distance
            achievements.add(new Achievement("Wilderness\nPro", R.drawable.ic_nature, totalDistKm >= 100));

            // Marathon Miler: single activity >= 42.2km
            achievements.add(new Achievement("Marathon\nMiler", R.drawable.ic_run, maxSingleKm >= 42.195));

            // Century Rider: single bike >= 100km
            achievements.add(new Achievement("Century\nRider", R.drawable.ic_bike, totalDistKm >= 500));

            // First Steps: 1 activity
            achievements.add(new Achievement("First\nSteps", R.drawable.ic_explore, activityCount >= 1));

            mainHandler.post(() -> {
                if (!isAdded()) return;
                achievementsSection.setVisibility(View.VISIBLE);

                achievementsContainer.removeAllViews();
                LayoutInflater inflater = LayoutInflater.from(getContext());

                for (Achievement ach : achievements) {
                    View item = inflater.inflate(R.layout.item_achievement, achievementsContainer, false);
                    ImageView icon = item.findViewById(R.id.iv_achievement_icon);
                    TextView name = item.findViewById(R.id.tv_achievement_name);
                    FrameLayout bg = item.findViewById(R.id.achievement_bg);

                    name.setText(ach.name);
                    icon.setImageResource(ach.unlocked ? ach.iconRes : R.drawable.ic_lock);

                    if (ach.unlocked) {
                        bg.setBackgroundResource(R.drawable.bg_achievement_circle);
                        icon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary));
                    } else {
                        bg.setBackgroundResource(R.drawable.bg_achievement_locked);
                        icon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.slate_400));
                    }

                    achievementsContainer.addView(item);
                }
            });
        });
    }

    /* ──────────── Tab Adapter ──────────── */

    private class TabAdapter extends RecyclerView.Adapter<TabAdapter.VH> {

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_filter_chip, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            TabItem tab = tabItems.get(position);
            boolean selected = position == selectedTabIndex;

            holder.tvText.setText(tab.name);
            holder.ivIcon.setVisibility(View.GONE);

            if (selected) {
                holder.container.setBackgroundResource(R.drawable.bg_chip_selected);
                holder.tvText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.white));
            } else {
                holder.container.setBackgroundResource(R.drawable.bg_chip_unselected);
                holder.tvText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_light));
            }

            holder.container.setOnClickListener(v -> {
                int prev = selectedTabIndex;
                selectedTabIndex = holder.getAdapterPosition();
                notifyItemChanged(prev);
                notifyItemChanged(selectedTabIndex);
                loadTabContent();
            });
        }

        @Override
        public int getItemCount() {
            return tabItems.size();
        }

        class VH extends RecyclerView.ViewHolder {
            LinearLayout container;
            ImageView ivIcon;
            TextView tvText;

            VH(@NonNull View itemView) {
                super(itemView);
                container = itemView.findViewById(R.id.chip_container);
                ivIcon = itemView.findViewById(R.id.chip_icon);
                tvText = itemView.findViewById(R.id.chip_text);
            }
        }
    }
}
