package com.example.sierra.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sierra.data.entity.ActivityEntity;
import java.util.List;

@Dao
public interface ActivityDao {

    @Insert
    long insert(ActivityEntity activity);

    @Update
    void update(ActivityEntity activity);

    @Delete
    void delete(ActivityEntity activity);

    @Query("SELECT * FROM activities ORDER BY startTime DESC")
    LiveData<List<ActivityEntity>> getAllActivities();

    @Query("SELECT * FROM activities WHERE id = :activityId")
    LiveData<ActivityEntity> getActivityById(long activityId);

    @Query("SELECT * FROM activities WHERE activityType = :type ORDER BY startTime DESC")
    LiveData<List<ActivityEntity>> getActivitiesByType(String type);

    @Query("SELECT * FROM activities ORDER BY startTime DESC LIMIT :limit")
    LiveData<List<ActivityEntity>> getRecentActivities(int limit);

    @Query("SELECT SUM(distanceMeters) FROM activities")
    LiveData<Double> getTotalDistance();

    @Query("SELECT SUM(elevationGainMeters) FROM activities")
    LiveData<Double> getTotalElevation();

    @Query("SELECT COUNT(*) FROM activities")
    LiveData<Integer> getActivityCount();

    @Query("SELECT SUM(distanceMeters) FROM activities WHERE startTime >= :weekStart")
    LiveData<Double> getWeeklyDistance(long weekStart);

    @Query("SELECT SUM(distanceMeters) FROM activities WHERE startTime >= :dayStart AND startTime < :dayEnd")
    double getDayDistanceSync(long dayStart, long dayEnd);

    @Query("SELECT MAX(distanceMeters) FROM activities")
    double getMaxSingleDistanceSync();

    @Query("SELECT SUM(distanceMeters) FROM activities")
    double getTotalDistanceSync();

    @Query("SELECT SUM(elevationGainMeters) FROM activities")
    double getTotalElevationSync();

    @Query("SELECT COUNT(*) FROM activities")
    int getActivityCountSync();
}
