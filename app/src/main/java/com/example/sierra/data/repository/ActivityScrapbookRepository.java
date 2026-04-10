package com.example.sierra.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.data.entity.CommunityPostEntity;
import com.example.sierra.model.ActivityScrapbookItem;
import com.example.sierra.util.LocationHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityScrapbookRepository {
    private static final int RECENT_ACTIVITY_LIMIT = 30;
    private final LiveData<List<CommunityPostEntity>> postsLiveData;
    private final LiveData<List<ActivityEntity>> activitiesLiveData;

    public ActivityScrapbookRepository(Application application) {
        CommunityPostRepository postRepository = new CommunityPostRepository(application);
        ActivityRepository activityRepository = new ActivityRepository(application);
        postsLiveData = postRepository.getAll();
        activitiesLiveData = activityRepository.getRecentActivities(RECENT_ACTIVITY_LIMIT);
    }

    public LiveData<List<ActivityScrapbookItem>> getMergedFeed() {
        MediatorLiveData<List<ActivityScrapbookItem>> merged = new MediatorLiveData<>();
        merged.addSource(postsLiveData, posts -> merged.setValue(mergeItems(posts, activitiesLiveData.getValue())));
        merged.addSource(activitiesLiveData, activities -> merged.setValue(mergeItems(postsLiveData.getValue(), activities)));
        return merged;
    }

    private List<ActivityScrapbookItem> mergeItems(List<CommunityPostEntity> posts, List<ActivityEntity> activities) {
        List<ActivityScrapbookItem> items = new ArrayList<>();

        if (posts != null) {
            for (CommunityPostEntity post : posts) {
                String subtitle = (post.userName == null ? "Community Member" : post.userName)
                        + " \u2022 " + formatTimestamp(post.createdAt);
                String details = safe(post.distance) + " \u2022 " + safe(post.elevation) + " \u2022 " + safe(post.duration);
                items.add(new ActivityScrapbookItem(
                        ActivityScrapbookItem.ItemType.COMMUNITY_POST,
                        post.createdAt,
                        safe(post.trailName),
                        subtitle,
                        details,
                        post.imageUri
                ));
            }
        }

        if (activities != null) {
            for (ActivityEntity activity : activities) {
                String title = safe(activity.name).isEmpty() ? safe(activity.activityType) : safe(activity.name);
                String subtitle = "Recorded activity \u2022 " + formatTimestamp(activity.startTime);
                String details = String.format(Locale.US, "%.1f km \u2022 %s \u2022 %.0f m gain",
                        activity.distanceMeters / 1000.0,
                        LocationHelper.formatDuration(activity.durationMillis),
                        activity.elevationGainMeters);
                items.add(new ActivityScrapbookItem(
                        ActivityScrapbookItem.ItemType.RECORDED_ACTIVITY,
                        activity.startTime,
                        title,
                        subtitle,
                        details,
                        null
                ));
            }
        }

        Collections.sort(items, Comparator.comparingLong((ActivityScrapbookItem i) -> i.timestamp).reversed());
        return items;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String formatTimestamp(long timestamp) {
        long diffMinutes = Math.max(1, (System.currentTimeMillis() - timestamp) / 60000L);
        if (diffMinutes < 60) {
            return diffMinutes + "m ago";
        }
        long hours = diffMinutes / 60;
        if (hours < 24) {
            return hours + "h ago";
        }
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(timestamp));
    }
}
