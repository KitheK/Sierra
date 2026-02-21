package com.example.sierra.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sierra.data.entity.RouteEntity;
import java.util.List;

@Dao
public interface RouteDao {

    @Insert
    long insert(RouteEntity route);

    @Update
    void update(RouteEntity route);

    @Delete
    void delete(RouteEntity route);

    @Query("SELECT * FROM routes ORDER BY createdAt DESC")
    LiveData<List<RouteEntity>> getAllRoutes();

    @Query("SELECT * FROM routes WHERE isPublished = 1 ORDER BY rating DESC")
    LiveData<List<RouteEntity>> getPublishedRoutes();

    @Query("SELECT * FROM routes WHERE isDraft = 1 ORDER BY updatedAt DESC")
    LiveData<List<RouteEntity>> getDraftRoutes();

    @Query("SELECT * FROM routes WHERE id = :routeId")
    LiveData<RouteEntity> getRouteById(long routeId);

    @Query("SELECT * FROM routes WHERE activityType = :type AND isPublished = 1 ORDER BY rating DESC")
    LiveData<List<RouteEntity>> getRoutesByType(String type);

    @Query("SELECT * FROM routes WHERE name LIKE '%' || :query || '%' OR locationName LIKE '%' || :query || '%'")
    LiveData<List<RouteEntity>> searchRoutes(String query);

    @Query("SELECT COUNT(*) FROM routes")
    LiveData<Integer> getRouteCount();

    @Query("SELECT COUNT(*) FROM routes")
    int getRouteCountSync();
}
