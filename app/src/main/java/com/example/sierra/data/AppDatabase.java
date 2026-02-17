package com.example.sierra.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.example.sierra.data.converter.Converters;
import com.example.sierra.data.dao.ActivityDao;
import com.example.sierra.data.dao.RouteDao;
import com.example.sierra.data.dao.UserProfileDao;
import com.example.sierra.data.entity.ActivityEntity;
import com.example.sierra.data.entity.RouteEntity;
import com.example.sierra.data.entity.UserProfileEntity;

@Database(entities = {RouteEntity.class, ActivityEntity.class, UserProfileEntity.class}, version = 1, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract RouteDao routeDao();
    public abstract ActivityDao activityDao();
    public abstract UserProfileDao userProfileDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "sierra_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
