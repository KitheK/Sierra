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
import com.example.sierra.data.entity.UserProfileEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class UserProfileDao_Impl implements UserProfileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserProfileEntity> __insertionAdapterOfUserProfileEntity;

  private final EntityDeletionOrUpdateAdapter<UserProfileEntity> __updateAdapterOfUserProfileEntity;

  private final SharedSQLiteStatement __preparedStmtOfIncrementRouteCount;

  private final SharedSQLiteStatement __preparedStmtOfAddDistance;

  private final SharedSQLiteStatement __preparedStmtOfAddElevation;

  public UserProfileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserProfileEntity = new EntityInsertionAdapter<UserProfileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `user_profile` (`id`,`name`,`bio`,`location`,`avatarPath`,`totalRoutes`,`totalDistanceKm`,`totalElevationKm`,`memberSince`,`interests`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final UserProfileEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.bio == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.bio);
        }
        if (entity.location == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.location);
        }
        if (entity.avatarPath == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.avatarPath);
        }
        statement.bindLong(6, entity.totalRoutes);
        statement.bindDouble(7, entity.totalDistanceKm);
        statement.bindDouble(8, entity.totalElevationKm);
        statement.bindLong(9, entity.memberSince);
        if (entity.interests == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.interests);
        }
      }
    };
    this.__updateAdapterOfUserProfileEntity = new EntityDeletionOrUpdateAdapter<UserProfileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `user_profile` SET `id` = ?,`name` = ?,`bio` = ?,`location` = ?,`avatarPath` = ?,`totalRoutes` = ?,`totalDistanceKm` = ?,`totalElevationKm` = ?,`memberSince` = ?,`interests` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final UserProfileEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.bio == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.bio);
        }
        if (entity.location == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.location);
        }
        if (entity.avatarPath == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.avatarPath);
        }
        statement.bindLong(6, entity.totalRoutes);
        statement.bindDouble(7, entity.totalDistanceKm);
        statement.bindDouble(8, entity.totalElevationKm);
        statement.bindLong(9, entity.memberSince);
        if (entity.interests == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.interests);
        }
        statement.bindLong(11, entity.id);
      }
    };
    this.__preparedStmtOfIncrementRouteCount = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE user_profile SET totalRoutes = totalRoutes + 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfAddDistance = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE user_profile SET totalDistanceKm = totalDistanceKm + ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfAddElevation = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE user_profile SET totalElevationKm = totalElevationKm + ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final UserProfileEntity profile) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfUserProfileEntity.insertAndReturnId(profile);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final UserProfileEntity profile) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfUserProfileEntity.handle(profile);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void incrementRouteCount(final long profileId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementRouteCount.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, profileId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfIncrementRouteCount.release(_stmt);
    }
  }

  @Override
  public void addDistance(final long profileId, final double distanceKm) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfAddDistance.acquire();
    int _argIndex = 1;
    _stmt.bindDouble(_argIndex, distanceKm);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, profileId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfAddDistance.release(_stmt);
    }
  }

  @Override
  public void addElevation(final long profileId, final double elevationKm) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfAddElevation.acquire();
    int _argIndex = 1;
    _stmt.bindDouble(_argIndex, elevationKm);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, profileId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfAddElevation.release(_stmt);
    }
  }

  @Override
  public LiveData<UserProfileEntity> getProfile() {
    final String _sql = "SELECT * FROM user_profile LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"user_profile"}, false, new Callable<UserProfileEntity>() {
      @Override
      @Nullable
      public UserProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBio = CursorUtil.getColumnIndexOrThrow(_cursor, "bio");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfAvatarPath = CursorUtil.getColumnIndexOrThrow(_cursor, "avatarPath");
          final int _cursorIndexOfTotalRoutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalRoutes");
          final int _cursorIndexOfTotalDistanceKm = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDistanceKm");
          final int _cursorIndexOfTotalElevationKm = CursorUtil.getColumnIndexOrThrow(_cursor, "totalElevationKm");
          final int _cursorIndexOfMemberSince = CursorUtil.getColumnIndexOrThrow(_cursor, "memberSince");
          final int _cursorIndexOfInterests = CursorUtil.getColumnIndexOrThrow(_cursor, "interests");
          final UserProfileEntity _result;
          if (_cursor.moveToFirst()) {
            _result = new UserProfileEntity();
            _result.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfName)) {
              _result.name = null;
            } else {
              _result.name = _cursor.getString(_cursorIndexOfName);
            }
            if (_cursor.isNull(_cursorIndexOfBio)) {
              _result.bio = null;
            } else {
              _result.bio = _cursor.getString(_cursorIndexOfBio);
            }
            if (_cursor.isNull(_cursorIndexOfLocation)) {
              _result.location = null;
            } else {
              _result.location = _cursor.getString(_cursorIndexOfLocation);
            }
            if (_cursor.isNull(_cursorIndexOfAvatarPath)) {
              _result.avatarPath = null;
            } else {
              _result.avatarPath = _cursor.getString(_cursorIndexOfAvatarPath);
            }
            _result.totalRoutes = _cursor.getInt(_cursorIndexOfTotalRoutes);
            _result.totalDistanceKm = _cursor.getDouble(_cursorIndexOfTotalDistanceKm);
            _result.totalElevationKm = _cursor.getDouble(_cursorIndexOfTotalElevationKm);
            _result.memberSince = _cursor.getLong(_cursorIndexOfMemberSince);
            if (_cursor.isNull(_cursorIndexOfInterests)) {
              _result.interests = null;
            } else {
              _result.interests = _cursor.getString(_cursorIndexOfInterests);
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
  public UserProfileEntity getProfileSync() {
    final String _sql = "SELECT * FROM user_profile LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfBio = CursorUtil.getColumnIndexOrThrow(_cursor, "bio");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfAvatarPath = CursorUtil.getColumnIndexOrThrow(_cursor, "avatarPath");
      final int _cursorIndexOfTotalRoutes = CursorUtil.getColumnIndexOrThrow(_cursor, "totalRoutes");
      final int _cursorIndexOfTotalDistanceKm = CursorUtil.getColumnIndexOrThrow(_cursor, "totalDistanceKm");
      final int _cursorIndexOfTotalElevationKm = CursorUtil.getColumnIndexOrThrow(_cursor, "totalElevationKm");
      final int _cursorIndexOfMemberSince = CursorUtil.getColumnIndexOrThrow(_cursor, "memberSince");
      final int _cursorIndexOfInterests = CursorUtil.getColumnIndexOrThrow(_cursor, "interests");
      final UserProfileEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new UserProfileEntity();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfBio)) {
          _result.bio = null;
        } else {
          _result.bio = _cursor.getString(_cursorIndexOfBio);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _result.location = null;
        } else {
          _result.location = _cursor.getString(_cursorIndexOfLocation);
        }
        if (_cursor.isNull(_cursorIndexOfAvatarPath)) {
          _result.avatarPath = null;
        } else {
          _result.avatarPath = _cursor.getString(_cursorIndexOfAvatarPath);
        }
        _result.totalRoutes = _cursor.getInt(_cursorIndexOfTotalRoutes);
        _result.totalDistanceKm = _cursor.getDouble(_cursorIndexOfTotalDistanceKm);
        _result.totalElevationKm = _cursor.getDouble(_cursorIndexOfTotalElevationKm);
        _result.memberSince = _cursor.getLong(_cursorIndexOfMemberSince);
        if (_cursor.isNull(_cursorIndexOfInterests)) {
          _result.interests = null;
        } else {
          _result.interests = _cursor.getString(_cursorIndexOfInterests);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
