package com.example.sierra.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.sierra.data.AppDatabase;
import com.example.sierra.data.dao.UserProfileDao;
import com.example.sierra.data.entity.UserProfileEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    private final UserProfileDao userProfileDao;
    private final ExecutorService executor;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userProfileDao = db.userProfileDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<UserProfileEntity> getProfile() {
        return userProfileDao.getProfile();
    }

    public UserProfileEntity getProfileSync() {
        return userProfileDao.getProfileSync();
    }

    public void createOrUpdateProfile(UserProfileEntity profile) {
        executor.execute(() -> userProfileDao.insert(profile));
    }

    public void updateProfile(UserProfileEntity profile) {
        executor.execute(() -> userProfileDao.update(profile));
    }

    public void incrementRouteCount(long profileId) {
        executor.execute(() -> userProfileDao.incrementRouteCount(profileId));
    }

    public void addDistance(long profileId, double distanceKm) {
        executor.execute(() -> userProfileDao.addDistance(profileId, distanceKm));
    }

    public void addElevation(long profileId, double elevationKm) {
        executor.execute(() -> userProfileDao.addElevation(profileId, elevationKm));
    }

    public void ensureDefaultProfile() {
        executor.execute(() -> {
            UserProfileEntity existing = userProfileDao.getProfileSync();
            if (existing == null) {
                UserProfileEntity profile = new UserProfileEntity();
                profile.name = "Sierra User";
                profile.location = "Unknown Location";
                profile.bio = "Adventure seeker";
                userProfileDao.insert(profile);
            }
        });
    }

    public void syncIdentity(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            return;
        }
        executor.execute(() -> {
            UserProfileEntity existing = userProfileDao.getProfileSync();
            if (existing == null) {
                UserProfileEntity profile = new UserProfileEntity();
                profile.name = displayName;
                profile.location = "Unknown Location";
                profile.bio = "Adventure seeker";
                userProfileDao.insert(profile);
                return;
            }
            existing.name = displayName;
            userProfileDao.update(existing);
        });
    }
}
