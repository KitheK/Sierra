package com.example.sierra.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.sierra.data.entity.GroupEntity;

import java.util.List;

@Dao
public interface GroupDao {
    @Insert
    long insert(GroupEntity group);

    @Query("SELECT * FROM groups ORDER BY createdAt DESC")
    LiveData<List<GroupEntity>> getAll();

    @Query("SELECT COUNT(*) FROM groups")
    int getCountSync();
}
