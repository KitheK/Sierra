package com.example.sierra.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.sierra.data.entity.RouteEntity;
import java.lang.Class;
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
public final class RouteDao_Impl implements RouteDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<RouteEntity> __insertionAdapterOfRouteEntity;

  private final EntityDeletionOrUpdateAdapter<RouteEntity> __deletionAdapterOfRouteEntity;

  private final EntityDeletionOrUpdateAdapter<RouteEntity> __updateAdapterOfRouteEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteByDiscoverySourceId;

  public RouteDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRouteEntity = new EntityInsertionAdapter<RouteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `routes` (`id`,`name`,`description`,`difficulty`,`activityType`,`distanceMeters`,`estimatedTimeMinutes`,`elevationGainMeters`,`polylineJson`,`waypointsJson`,`startLat`,`startLng`,`locationName`,`rating`,`ratingCount`,`createdAt`,`updatedAt`,`isDraft`,`isPublished`,`creatorName`,`creatorUserId`,`discoverySourceId`,`userSaved`,`tagsJson`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final RouteEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.description == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.description);
        }
        if (entity.difficulty == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.difficulty);
        }
        if (entity.activityType == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.activityType);
        }
        statement.bindDouble(6, entity.distanceMeters);
        statement.bindLong(7, entity.estimatedTimeMinutes);
        statement.bindDouble(8, entity.elevationGainMeters);
        if (entity.polylineJson == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.polylineJson);
        }
        if (entity.waypointsJson == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.waypointsJson);
        }
        statement.bindDouble(11, entity.startLat);
        statement.bindDouble(12, entity.startLng);
        if (entity.locationName == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.locationName);
        }
        statement.bindDouble(14, entity.rating);
        statement.bindLong(15, entity.ratingCount);
        statement.bindLong(16, entity.createdAt);
        statement.bindLong(17, entity.updatedAt);
        final int _tmp = entity.isDraft ? 1 : 0;
        statement.bindLong(18, _tmp);
        final int _tmp_1 = entity.isPublished ? 1 : 0;
        statement.bindLong(19, _tmp_1);
        if (entity.creatorName == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, entity.creatorName);
        }
        if (entity.creatorUserId == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.creatorUserId);
        }
        if (entity.discoverySourceId == null) {
          statement.bindNull(22);
        } else {
          statement.bindString(22, entity.discoverySourceId);
        }
        final int _tmp_2 = entity.userSaved ? 1 : 0;
        statement.bindLong(23, _tmp_2);
        if (entity.tagsJson == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.tagsJson);
        }
      }
    };
    this.__deletionAdapterOfRouteEntity = new EntityDeletionOrUpdateAdapter<RouteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `routes` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final RouteEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfRouteEntity = new EntityDeletionOrUpdateAdapter<RouteEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `routes` SET `id` = ?,`name` = ?,`description` = ?,`difficulty` = ?,`activityType` = ?,`distanceMeters` = ?,`estimatedTimeMinutes` = ?,`elevationGainMeters` = ?,`polylineJson` = ?,`waypointsJson` = ?,`startLat` = ?,`startLng` = ?,`locationName` = ?,`rating` = ?,`ratingCount` = ?,`createdAt` = ?,`updatedAt` = ?,`isDraft` = ?,`isPublished` = ?,`creatorName` = ?,`creatorUserId` = ?,`discoverySourceId` = ?,`userSaved` = ?,`tagsJson` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final RouteEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.description == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.description);
        }
        if (entity.difficulty == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.difficulty);
        }
        if (entity.activityType == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.activityType);
        }
        statement.bindDouble(6, entity.distanceMeters);
        statement.bindLong(7, entity.estimatedTimeMinutes);
        statement.bindDouble(8, entity.elevationGainMeters);
        if (entity.polylineJson == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.polylineJson);
        }
        if (entity.waypointsJson == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.waypointsJson);
        }
        statement.bindDouble(11, entity.startLat);
        statement.bindDouble(12, entity.startLng);
        if (entity.locationName == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.locationName);
        }
        statement.bindDouble(14, entity.rating);
        statement.bindLong(15, entity.ratingCount);
        statement.bindLong(16, entity.createdAt);
        statement.bindLong(17, entity.updatedAt);
        final int _tmp = entity.isDraft ? 1 : 0;
        statement.bindLong(18, _tmp);
        final int _tmp_1 = entity.isPublished ? 1 : 0;
        statement.bindLong(19, _tmp_1);
        if (entity.creatorName == null) {
          statement.bindNull(20);
        } else {
          statement.bindString(20, entity.creatorName);
        }
        if (entity.creatorUserId == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.creatorUserId);
        }
        if (entity.discoverySourceId == null) {
          statement.bindNull(22);
        } else {
          statement.bindString(22, entity.discoverySourceId);
        }
        final int _tmp_2 = entity.userSaved ? 1 : 0;
        statement.bindLong(23, _tmp_2);
        if (entity.tagsJson == null) {
          statement.bindNull(24);
        } else {
          statement.bindString(24, entity.tagsJson);
        }
        statement.bindLong(25, entity.id);
      }
    };
    this.__preparedStmtOfDeleteByDiscoverySourceId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM routes WHERE discoverySourceId = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final RouteEntity route) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfRouteEntity.insertAndReturnId(route);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final RouteEntity route) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfRouteEntity.handle(route);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final RouteEntity route) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfRouteEntity.handle(route);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteByDiscoverySourceId(final String sourceId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteByDiscoverySourceId.acquire();
    int _argIndex = 1;
    if (sourceId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, sourceId);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteByDiscoverySourceId.release(_stmt);
    }
  }

  @Override
  public LiveData<List<RouteEntity>> getAllRoutes() {
    final String _sql = "SELECT * FROM routes ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<RouteEntity>> getRoutesByCreator(final String userId) {
    final String _sql = "SELECT * FROM routes WHERE creatorUserId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (userId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userId);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<RouteEntity>> getPublishedRoutes() {
    final String _sql = "SELECT * FROM routes WHERE isPublished = 1 ORDER BY rating DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<RouteEntity>> getCreatedRoutes(final String userId, final String userName) {
    final String _sql = "SELECT * FROM routes WHERE creatorUserId = ? OR creatorName = ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (userId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userId);
    }
    _argIndex = 2;
    if (userName == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userName);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<RouteEntity>> getMyRoutes(final String userId, final String userName) {
    final String _sql = "SELECT * FROM routes WHERE userSaved = 1 OR creatorUserId = ? OR creatorName = ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (userId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userId);
    }
    _argIndex = 2;
    if (userName == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userName);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<String>> getSavedDiscoverySourceIds() {
    final String _sql = "SELECT discoverySourceId FROM routes WHERE userSaved = 1 AND discoverySourceId IS NOT NULL";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<String>>() {
      @Override
      @Nullable
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            if (_cursor.isNull(0)) {
              _item = null;
            } else {
              _item = _cursor.getString(0);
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
  public RouteEntity getByDiscoverySourceIdSync(final String sourceId) {
    final String _sql = "SELECT * FROM routes WHERE discoverySourceId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sourceId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sourceId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
      final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
      final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
      final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
      final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
      final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
      final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
      final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
      final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
      final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
      final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
      final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
      final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
      final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
      final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
      final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
      final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
      final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
      final RouteEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new RouteEntity();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
        if (_cursor.isNull(_cursorIndexOfDifficulty)) {
          _result.difficulty = null;
        } else {
          _result.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
        }
        if (_cursor.isNull(_cursorIndexOfActivityType)) {
          _result.activityType = null;
        } else {
          _result.activityType = _cursor.getString(_cursorIndexOfActivityType);
        }
        _result.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
        _result.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
        _result.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
        if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
          _result.polylineJson = null;
        } else {
          _result.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
        }
        if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
          _result.waypointsJson = null;
        } else {
          _result.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
        }
        _result.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
        _result.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
        if (_cursor.isNull(_cursorIndexOfLocationName)) {
          _result.locationName = null;
        } else {
          _result.locationName = _cursor.getString(_cursorIndexOfLocationName);
        }
        _result.rating = _cursor.getFloat(_cursorIndexOfRating);
        _result.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
        _result.isDraft = _tmp != 0;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
        _result.isPublished = _tmp_1 != 0;
        if (_cursor.isNull(_cursorIndexOfCreatorName)) {
          _result.creatorName = null;
        } else {
          _result.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
        }
        if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
          _result.creatorUserId = null;
        } else {
          _result.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
        }
        if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
          _result.discoverySourceId = null;
        } else {
          _result.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
        }
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
        _result.userSaved = _tmp_2 != 0;
        if (_cursor.isNull(_cursorIndexOfTagsJson)) {
          _result.tagsJson = null;
        } else {
          _result.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
        }
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<RouteEntity>> getDraftRoutes() {
    final String _sql = "SELECT * FROM routes WHERE isDraft = 1 ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<RouteEntity> getRouteById(final long routeId) {
    final String _sql = "SELECT * FROM routes WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, routeId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<RouteEntity>() {
      @Override
      @Nullable
      public RouteEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final RouteEntity _result;
          if (_cursor.moveToFirst()) {
            _result = new RouteEntity();
            _result.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _result.name = null;
            } else {
              _result.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _result.description = null;
            } else {
              _result.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _result.difficulty = null;
            } else {
              _result.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _result.activityType = null;
            } else {
              _result.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _result.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _result.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _result.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _result.polylineJson = null;
            } else {
              _result.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _result.waypointsJson = null;
            } else {
              _result.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _result.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _result.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _result.locationName = null;
            } else {
              _result.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _result.rating = _cursor.getFloat(_cursorIndexOfRating);
            _result.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _result.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _result.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _result.creatorName = null;
            } else {
              _result.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _result.creatorUserId = null;
            } else {
              _result.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _result.discoverySourceId = null;
            } else {
              _result.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _result.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _result.tagsJson = null;
            } else {
              _result.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<RouteEntity>> getRoutesByType(final String type) {
    final String _sql = "SELECT * FROM routes WHERE activityType = ? AND isPublished = 1 ORDER BY rating DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (type == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, type);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<List<RouteEntity>> searchRoutes(final String query) {
    final String _sql = "SELECT * FROM routes WHERE name LIKE '%' || ? || '%' OR locationName LIKE '%' || ? || '%'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<List<RouteEntity>>() {
      @Override
      @Nullable
      public List<RouteEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDifficulty = CursorUtil.getColumnIndexOrThrow(_cursor, "difficulty");
          final int _cursorIndexOfActivityType = CursorUtil.getColumnIndexOrThrow(_cursor, "activityType");
          final int _cursorIndexOfDistanceMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "distanceMeters");
          final int _cursorIndexOfEstimatedTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedTimeMinutes");
          final int _cursorIndexOfElevationGainMeters = CursorUtil.getColumnIndexOrThrow(_cursor, "elevationGainMeters");
          final int _cursorIndexOfPolylineJson = CursorUtil.getColumnIndexOrThrow(_cursor, "polylineJson");
          final int _cursorIndexOfWaypointsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "waypointsJson");
          final int _cursorIndexOfStartLat = CursorUtil.getColumnIndexOrThrow(_cursor, "startLat");
          final int _cursorIndexOfStartLng = CursorUtil.getColumnIndexOrThrow(_cursor, "startLng");
          final int _cursorIndexOfLocationName = CursorUtil.getColumnIndexOrThrow(_cursor, "locationName");
          final int _cursorIndexOfRating = CursorUtil.getColumnIndexOrThrow(_cursor, "rating");
          final int _cursorIndexOfRatingCount = CursorUtil.getColumnIndexOrThrow(_cursor, "ratingCount");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfIsDraft = CursorUtil.getColumnIndexOrThrow(_cursor, "isDraft");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfCreatorName = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorName");
          final int _cursorIndexOfCreatorUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorUserId");
          final int _cursorIndexOfDiscoverySourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "discoverySourceId");
          final int _cursorIndexOfUserSaved = CursorUtil.getColumnIndexOrThrow(_cursor, "userSaved");
          final int _cursorIndexOfTagsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "tagsJson");
          final List<RouteEntity> _result = new ArrayList<RouteEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RouteEntity _item;
            _item = new RouteEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _item.name = null;
            } else {
              _item.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _item.description = null;
            } else {
              _item.description = _cursor.getString(_cursorIndexOfDescription);
            }
            if (_cursor.isNull(_cursorIndexOfDifficulty)) {
              _item.difficulty = null;
            } else {
              _item.difficulty = _cursor.getString(_cursorIndexOfDifficulty);
            }
            if (_cursor.isNull(_cursorIndexOfActivityType)) {
              _item.activityType = null;
            } else {
              _item.activityType = _cursor.getString(_cursorIndexOfActivityType);
            }
            _item.distanceMeters = _cursor.getDouble(_cursorIndexOfDistanceMeters);
            _item.estimatedTimeMinutes = _cursor.getInt(_cursorIndexOfEstimatedTimeMinutes);
            _item.elevationGainMeters = _cursor.getDouble(_cursorIndexOfElevationGainMeters);
            if (_cursor.isNull(_cursorIndexOfPolylineJson)) {
              _item.polylineJson = null;
            } else {
              _item.polylineJson = _cursor.getString(_cursorIndexOfPolylineJson);
            }
            if (_cursor.isNull(_cursorIndexOfWaypointsJson)) {
              _item.waypointsJson = null;
            } else {
              _item.waypointsJson = _cursor.getString(_cursorIndexOfWaypointsJson);
            }
            _item.startLat = _cursor.getDouble(_cursorIndexOfStartLat);
            _item.startLng = _cursor.getDouble(_cursorIndexOfStartLng);
            if (_cursor.isNull(_cursorIndexOfLocationName)) {
              _item.locationName = null;
            } else {
              _item.locationName = _cursor.getString(_cursorIndexOfLocationName);
            }
            _item.rating = _cursor.getFloat(_cursorIndexOfRating);
            _item.ratingCount = _cursor.getInt(_cursorIndexOfRatingCount);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDraft);
            _item.isDraft = _tmp != 0;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPublished);
            _item.isPublished = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfCreatorName)) {
              _item.creatorName = null;
            } else {
              _item.creatorName = _cursor.getString(_cursorIndexOfCreatorName);
            }
            if (_cursor.isNull(_cursorIndexOfCreatorUserId)) {
              _item.creatorUserId = null;
            } else {
              _item.creatorUserId = _cursor.getString(_cursorIndexOfCreatorUserId);
            }
            if (_cursor.isNull(_cursorIndexOfDiscoverySourceId)) {
              _item.discoverySourceId = null;
            } else {
              _item.discoverySourceId = _cursor.getString(_cursorIndexOfDiscoverySourceId);
            }
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfUserSaved);
            _item.userSaved = _tmp_2 != 0;
            if (_cursor.isNull(_cursorIndexOfTagsJson)) {
              _item.tagsJson = null;
            } else {
              _item.tagsJson = _cursor.getString(_cursorIndexOfTagsJson);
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
  public LiveData<Integer> getRouteCount() {
    final String _sql = "SELECT COUNT(*) FROM routes";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"routes"}, false, new Callable<Integer>() {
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
  public int getRouteCountSync() {
    final String _sql = "SELECT COUNT(*) FROM routes";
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
