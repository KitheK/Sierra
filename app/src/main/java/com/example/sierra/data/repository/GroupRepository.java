package com.example.sierra.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.GroupDao;
import com.example.sierra.data.entity.GroupEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GroupRepository {
    private final GroupDao groupDao;
    private final ExecutorService executor;

    public GroupRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        groupDao = db.groupDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<GroupEntity>> getAll() {
        return groupDao.getAll();
    }

    public void insert(GroupEntity group) {
        executor.execute(() -> groupDao.insert(group));
    }

    public void seedDefaultsIfEmpty() {
        executor.execute(() -> {
            if (groupDao.getCountSync() > 0) return;
            String[] names = {"UBCO Runners", "Ogopogo Hikers", "Downtown Group", "CS Hiking Group"};
            for (String name : names) {
                GroupEntity group = new GroupEntity();
                group.name = name;
                group.description = "Community trail group";
                group.ownerUserId = "seed";
                group.memberCount = 20;
                groupDao.insert(group);
            }
        });
    }
}
