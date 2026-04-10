package com.example.sierra.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.ScrapbookEntryDao;
import com.example.sierra.data.entity.ScrapbookEntryEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScrapbookRepository {
    private final ScrapbookEntryDao scrapbookEntryDao;
    private final ExecutorService executor;

    public ScrapbookRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        scrapbookEntryDao = db.scrapbookEntryDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<ScrapbookEntryEntity>> getByUser(String userId) {
        return scrapbookEntryDao.getByUser(userId);
    }

    public void insert(ScrapbookEntryEntity entry) {
        executor.execute(() -> scrapbookEntryDao.insert(entry));
    }
}
