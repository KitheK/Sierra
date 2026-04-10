package com.example.sierra.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.sierra.data.entity.DiscoveryRoutesCacheEntity;

@Dao
public interface DiscoveryRoutesCacheDao {

    @Query("SELECT * FROM discovery_routes_cache WHERE cacheKey = :key LIMIT 1")
    DiscoveryRoutesCacheEntity getByKey(String key);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(DiscoveryRoutesCacheEntity entity);

    @Query("DELETE FROM discovery_routes_cache WHERE fetchedAtMillis < :olderThanMillis")
    void deleteOlderThan(long olderThanMillis);
}
