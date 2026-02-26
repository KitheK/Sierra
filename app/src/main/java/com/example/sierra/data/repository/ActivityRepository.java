package com.example.sierra.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.ActivityDao;
import com.example.sierra.data.entity.ActivityEntity;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ActivityRepository {

    private final ActivityDao activityDao;
    private final ExecutorService executor;

    public ActivityRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        activityDao = db.activityDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<ActivityEntity>> getAllActivities() {
        return activityDao.getAllActivities();
    }

    public LiveData<ActivityEntity> getActivityById(long id) {
        return activityDao.getActivityById(id);
    }

    public LiveData<List<ActivityEntity>> getRecentActivities(int limit) {
        return activityDao.getRecentActivities(limit);
    }

    public LiveData<List<ActivityEntity>> getActivitiesByType(String type) {
        return activityDao.getActivitiesByType(type);
    }

    public LiveData<Double> getTotalDistance() {
        return activityDao.getTotalDistance();
    }

    public LiveData<Double> getTotalElevation() {
        return activityDao.getTotalElevation();
    }

    public LiveData<Integer> getActivityCount() {
        return activityDao.getActivityCount();
    }

    public void insert(ActivityEntity activity, InsertCallback callback) {
        executor.execute(() -> {
            long id = activityDao.insert(activity);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(ActivityEntity activity) {
        executor.execute(() -> activityDao.update(activity));
    }

    public void delete(ActivityEntity activity) {
        executor.execute(() -> activityDao.delete(activity));
    }

    public LiveData<Double> getWeeklyDistance(long weekStart) {
        return activityDao.getWeeklyDistance(weekStart);
    }

    public void getDayDistance(long dayStart, long dayEnd, DayDistanceCallback callback) {
        executor.execute(() -> {
            double d = activityDao.getDayDistanceSync(dayStart, dayEnd);
            callback.onResult(d);
        });
    }

    public void getStatsSnapshot(StatsSnapshotCallback callback) {
        executor.execute(() -> {
            int count = activityDao.getActivityCountSync();
            double totalDist = activityDao.getTotalDistanceSync();
            double totalElev = activityDao.getTotalElevationSync();
            double maxSingle = activityDao.getMaxSingleDistanceSync();
            callback.onResult(count, totalDist, totalElev, maxSingle);
        });
    }

    public interface InsertCallback {
        void onInserted(long id);
    }

    public interface DayDistanceCallback {
        void onResult(double distanceMeters);
    }

    public interface StatsSnapshotCallback {
        void onResult(int activityCount, double totalDistMeters, double totalElevMeters, double maxSingleDistMeters);
    }
}
