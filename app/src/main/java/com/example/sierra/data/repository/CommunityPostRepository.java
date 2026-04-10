package com.example.sierra.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.CommunityPostDao;
import com.example.sierra.data.entity.CommunityPostEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CommunityPostRepository {
    private final CommunityPostDao postDao;
    private final ExecutorService executor;

    public CommunityPostRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        postDao = db.communityPostDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<CommunityPostEntity>> getAll() {
        return postDao.getAll();
    }

    public void insert(CommunityPostEntity post) {
        executor.execute(() -> postDao.insert(post));
    }

    public void seedDefaultsIfEmpty() {
        executor.execute(() -> {
            if (postDao.getCountSync() > 0) return;

            CommunityPostEntity first = new CommunityPostEntity();
            first.userId = "seed_1";
            first.userName = "Kithe Kisia";
            first.trailName = "Poo Poo Point Trail";
            first.distance = "7.2 mi";
            first.elevation = "566 m";
            first.duration = "2h 15m";
            first.likes = 124;
            first.comments = 12;
            first.shares = 32;
            postDao.insert(first);

            CommunityPostEntity second = new CommunityPostEntity();
            second.userId = "seed_2";
            second.userName = "Sarah Chen";
            second.trailName = "Rattlesnake Ledge";
            second.distance = "4.0 mi";
            second.elevation = "354 m";
            second.duration = "1h 45m";
            second.likes = 89;
            second.comments = 6;
            second.shares = 14;
            postDao.insert(second);
        });
    }
}
