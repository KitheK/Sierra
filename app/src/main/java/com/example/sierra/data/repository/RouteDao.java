package com.example.sierra.data.repository;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.sierra.data.model.Route;
import java.util.List;

@Dao
public interface RouteDao {
    @Query("SELECT * FROM routes")
    LiveData<List<Route>> getAllRoutes();

    @Query("SELECT * FROM routes WHERE id = :id")
    LiveData<Route> getRouteById(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRoute(Route route);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Route> routes);

    @Query("DELETE FROM routes")
    void deleteAll();
}
