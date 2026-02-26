package com.example.sierra.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.sierra.data.entity.ActivityEntity;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class ActivityDao_Impl implements ActivityDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ActivityEntity> __insertionAdapterOfActivityEntity;

  private final EntityDeletionOrUpdateAdapter<ActivityEntity> __deletionAdapterOfActivityEntity;

  private final EntityDeletionOrUpdateAdapter<ActivityEntity> __updateAdapterOfActivityEntity;

  public ActivityDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfActivityEntity = new EntityInsertionAdapter<ActivityEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `activities` (`id`,`routeId`,`activityType`,`name`,`durationMillis`,`distanceMeters`,`averagePaceMinPerKm`,`elevationGainMeters`,`maxSpeedMps`,`averageSpeedMps`,`pathJson`,`startTime`,`endTime`,`startLat`,`startLng`,`locationName`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ActivityEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.routeId);
        if (entity.activityType == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.activityType);
        }
        if (entity.name == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.name);
        }
        statement.bindLong(5, entity.durationMillis);
        statement.bindDouble(6, entity.distanceMeters);
        statement.bindDouble(7, entity.averagePaceMinPerKm);
        statement.bindDouble(8, entity.elevationGainMeters);
        statement.bindDouble(9, entity.maxSpeedMps);
        statement.bindDouble(10, entity.averageSpeedMps);
        if (entity.pathJson == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.pathJson);
        }
        statement.bindLong(12, entity.startTime);
        statement.bindLong(13, entity.endTime);
        statement.bindDouble(14, entity.startLat);
        statement.bindDouble(15, entity.startLng);
        if (entity.locationName == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.locationName);
        }
      }
    };
    this.__deletionAdapterOfActivityEntity = new EntityDeletionOrUpdateAdapter<ActivityEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `activities` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ActivityEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfActivityEntity = new EntityDeletionOrUpdateAdapter<ActivityEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `activities` SET `id` = ?,`routeId` = ?,`activityType` = ?,`name` = ?,`durationMillis` = ?,`distanceMeters` = ?,`averagePaceMinPerKm` = ?,`elevationGainMeters` = ?,`maxSpeedMps` = ?,`averageSpeedMps` = ?,`pathJson` = ?,`startTime` = ?,`endTime` = ?,`startLat` = ?,`startLng` = ?,`locationName` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ActivityEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.routeId);
        if (entity.activityType == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.activityType);
        }
        if (entity.name == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.name);
        }
        statement.bindLong(5, entity.durationMillis);
        statement.bindDouble(6, entity.distanceMeters);
        statement.bindDouble(7, entity.averagePaceMinPerKm);
        statement.bindDouble(8, entity.elevationGainMeters);
        statement.bindDouble(9, entity.maxSpeedMps);
        statement.bindDouble(10, entity.averageSpeedMps);
        if (entity.pathJson == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.pathJson);
        }
        statement.bindLong(12, entity.startTime);
        statement.bindLong(13, entity.endTime);
        statement.bindDouble(14, entity.startLat);
        statement.bindDouble(15, entity.startLng);
        if (entity.locationName == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.locationName);
        }
        statement.bindLong(17, entity.id);
      }
    };
  }

  @Override
  public long insert(final ActivityEntity activity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfActivityEntity.insertAndReturnId(activity);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final ActivityEntity activity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfActivityEntity.handle(activity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final ActivityEntity activity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfActivityEntity.handle(activity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<ActivityEntity>> getAllActivities() {
    final String _sql = "SELECT * FROM activities ORDER BY startTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<List<ActivityEntity>>() {
      @Override
      @Nullable
      public List<ActivityEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDurationMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMillis");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfAveragePaceMinPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "averagePaceMinPerKm");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfMaxSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "maxSpeedMps");
          final int _cursorIndexOfAverageSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "averageSpeedMps");
          final int _cursorIndexOfPathJson = CursorUtil.getColumnIndexOrThrow(_cursor, "pathJson");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final List<ActivityEntity> _result = new ArrayList<ActivityEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActivityEntity _item;
            _item = new ActivityEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            _item.routeId = _cursor.getLong(_cursorIndexOfRouteId);
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            _item.durationMillis = _cursor.getLong(_cursorIndexOfDurationMillis);
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.averagePaceMinPerKm = _cursor.getDouble(_cursorIndexOfAveragePaceMinPerKm);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            _item.maxSpeedMps = _cursor.getDouble(_cursorIndexOfMaxSpeedMps);
            _item.averageSpeedMps = _cursor.getDouble(_cursorIndexOfAverageSpeedMps);
            if (_cursor.isNull(_cursorIndexOfPathJson)) {
              _item.pathJson = null;
            } else {
              _item.pathJson = _cursor.getString(_cursorIndexOfPathJson);
            }
            _item.startTime = _cursor.getLong(_cursorIndexOfStartTime);
            _item.endTime = _cursor.getLong(_cursorIndexOfEndTime);
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<ActivityEntity> getActivityById(final long activityId) {
    final String _sql = "SELECT * FROM activities WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, activityId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<ActivityEntity>() {
      @Override
      @Nullable
      public ActivityEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDurationMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMillis");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfAveragePaceMinPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "averagePaceMinPerKm");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfMaxSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "maxSpeedMps");
          final int _cursorIndexOfAverageSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "averageSpeedMps");
          final int _cursorIndexOfPathJson = CursorUtil.getColumnIndexOrThrow(_cursor, "pathJson");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final ActivityEntity _result;
          if (_cursor.moveToFirst()) {
            _result = new ActivityEntity();
            _result.id = _cursor.getLong(_cursorIndexOfId);
            _result.routeId = _cursor.getLong(_cursorIndexOfRouteId);
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _result.activityType = null;
            } else {
              _result.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _result.name = null;
            } else {
              _result.name = _cursor.getString(_cursorIndexOfName);
            }
            _result.durationMillis = _cursor.getLong(_cursorIndexOfDurationMillis);
            _result.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _result.averagePaceMinPerKm = _cursor.getDouble(_cursorIndexOfAveragePaceMinPerKm);
            _result.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            _result.maxSpeedMps = _cursor.getDouble(_cursorIndexOfMaxSpeedMps);
            _result.averageSpeedMps = _cursor.getDouble(_cursorIndexOfAverageSpeedMps);
            if (_cursor.isNull(_cursorIndexOfPathJson)) {
              _result.pathJson = null;
            } else {
              _result.pathJson = _cursor.getString(_cursorIndexOfPathJson);
            }
            _result.startTime = _cursor.getLong(_cursorIndexOfStartTime);
            _result.endTime = _cursor.getLong(_cursorIndexOfEndTime);
            _result.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _result.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _result.locationName = null;
            } else {
              _result.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<ActivityEntity>> getActivitiesByType(final String type) {
    final String _sql = "SELECT * FROM activities WHERE activityType = ? ORDER BY startTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (type == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, type);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<List<ActivityEntity>>() {
      @Override
      @Nullable
      public List<ActivityEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDurationMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMillis");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfAveragePaceMinPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "averagePaceMinPerKm");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfMaxSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "maxSpeedMps");
          final int _cursorIndexOfAverageSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "averageSpeedMps");
          final int _cursorIndexOfPathJson = CursorUtil.getColumnIndexOrThrow(_cursor, "pathJson");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final List<ActivityEntity> _result = new ArrayList<ActivityEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActivityEntity _item;
            _item = new ActivityEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            _item.routeId = _cursor.getLong(_cursorIndexOfRouteId);
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            _item.durationMillis = _cursor.getLong(_cursorIndexOfDurationMillis);
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.averagePaceMinPerKm = _cursor.getDouble(_cursorIndexOfAveragePaceMinPerKm);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            _item.maxSpeedMps = _cursor.getDouble(_cursorIndexOfMaxSpeedMps);
            _item.averageSpeedMps = _cursor.getDouble(_cursorIndexOfAverageSpeedMps);
            if (_cursor.isNull(_cursorIndexOfPathJson)) {
              _item.pathJson = null;
            } else {
              _item.pathJson = _cursor.getString(_cursorIndexOfPathJson);
            }
            _item.startTime = _cursor.getLong(_cursorIndexOfStartTime);
            _item.endTime = _cursor.getLong(_cursorIndexOfEndTime);
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<ActivityEntity>> getRecentActivities(final int limit) {
    final String _sql = "SELECT * FROM activities ORDER BY startTime DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<List<ActivityEntity>>() {
      @Override
      @Nullable
      public List<ActivityEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDurationMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMillis");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfAveragePaceMinPerKm = CursorUtil.getColumnIndexOrThrow(_cursor, "averagePaceMinPerKm");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfMaxSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "maxSpeedMps");
          final int _cursorIndexOfAverageSpeedMps = CursorUtil.getColumnIndexOrThrow(_cursor, "averageSpeedMps");
          final int _cursorIndexOfPathJson = CursorUtil.getColumnIndexOrThrow(_cursor, "pathJson");
          final int _cursorIndexOfStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "startTime");
          final int _cursorIndexOfEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "endTime");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final List<ActivityEntity> _result = new ArrayList<ActivityEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActivityEntity _item;
            _item = new ActivityEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            _item.routeId = _cursor.getLong(_cursorIndexOfRouteId);
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            _item.durationMillis = _cursor.getLong(_cursorIndexOfDurationMillis);
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.averagePaceMinPerKm = _cursor.getDouble(_cursorIndexOfAveragePaceMinPerKm);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            _item.maxSpeedMps = _cursor.getDouble(_cursorIndexOfMaxSpeedMps);
            _item.averageSpeedMps = _cursor.getDouble(_cursorIndexOfAverageSpeedMps);
            if (_cursor.isNull(_cursorIndexOfPathJson)) {
              _item.pathJson = null;
            } else {
              _item.pathJson = _cursor.getString(_cursorIndexOfPathJson);
            }
            _item.startTime = _cursor.getLong(_cursorIndexOfStartTime);
            _item.endTime = _cursor.getLong(_cursorIndexOfEndTime);
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<Double> getTotalDistance() {
    final String _sql = "SELECT SUM(distanceMeters) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<Double> getTotalElevation() {
    final String _sql = "SELECT SUM(elevationGainMeters) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<Integer> getActivityCount() {
    final String _sql = "SELECT COUNT(*) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<Double> getWeeklyDistance(final long weekStart) {
    final String _sql = "SELECT SUM(distanceMeters) FROM activities WHERE startTime >= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, weekStart);
    return __db.getInvalidationTracker().createLiveData(new String[] {"activities"}, false, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public double getDayDistanceSync(final long dayStart, final long dayEnd) {
    final String _sql = "SELECT SUM(distanceMeters) FROM activities WHERE startTime >= ? AND startTime < ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dayStart);
    _argIndex = 2;
    _statement.bindLong(_argIndex, dayEnd);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final double _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getDouble(0);
      } else {
        _result = 0.0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public double getMaxSingleDistanceSync() {
    final String _sql = "SELECT MAX(distanceMeters) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final double _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getDouble(0);
      } else {
        _result = 0.0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public double getTotalDistanceSync() {
    final String _sql = "SELECT SUM(distanceMeters) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final double _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getDouble(0);
      } else {
        _result = 0.0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public double getTotalElevationSync() {
    final String _sql = "SELECT SUM(elevationGainMeters) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final double _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getDouble(0);
      } else {
        _result = 0.0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getActivityCountSync() {
    final String _sql = "SELECT COUNT(*) FROM activities";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
