package com.example.sierra.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sierra.data.entity.UserProfileEntity;

@Dao
public interface UserProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UserProfileEntity profile);

    @Update
    void update(UserProfileEntity profile);

    @Query("SELECT * FROM user_profile LIMIT 1")
    LiveData<UserProfileEntity> getProfile();

    @Query("SELECT * FROM user_profile LIMIT 1")
    UserProfileEntity getProfileSync();

    @Query("UPDATE user_profile SET totalRoutes = totalRoutes + 1 WHERE id = :profileId")
    void incrementRouteCount(long profileId);

    @Query("UPDATE user_profile SET totalDistanceKm = totalDistanceKm + :distanceKm WHERE id = :profileId")
    void addDistance(long profileId, double distanceKm);

    @Query("UPDATE user_profile SET totalElevationKm = totalElevationKm + :elevationKm WHERE id = :profileId")
    void addElevation(long profileId, double elevationKm);
}
