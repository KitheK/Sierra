package com.example.sierra.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.sierra.data.entity.ScrapbookEntryEntity;

import java.util.List;

@Dao
public interface ScrapbookEntryDao {
    @Insert
    long insert(ScrapbookEntryEntity entry);

    @Query("SELECT * FROM scrapbook_entries WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<ScrapbookEntryEntity>> getByUser(String userId);
}
