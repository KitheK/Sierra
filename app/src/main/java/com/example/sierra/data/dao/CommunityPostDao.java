package com.example.sierra.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.sierra.data.entity.CommunityPostEntity;

import java.util.List;

@Dao
public interface CommunityPostDao {
    @Insert
    long insert(CommunityPostEntity post);

    @Query("SELECT * FROM community_posts ORDER BY createdAt DESC")
    LiveData<List<CommunityPostEntity>> getAll();

    @Query("SELECT COUNT(*) FROM community_posts")
    int getCountSync();
}
