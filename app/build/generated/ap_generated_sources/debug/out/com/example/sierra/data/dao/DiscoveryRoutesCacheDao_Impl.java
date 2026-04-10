package com.example.sierra.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.sierra.data.entity.DiscoveryRoutesCacheEntity;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class DiscoveryRoutesCacheDao_Impl implements DiscoveryRoutesCacheDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DiscoveryRoutesCacheEntity> __insertionAdapterOfDiscoveryRoutesCacheEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOlderThan;

  public DiscoveryRoutesCacheDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDiscoveryRoutesCacheEntity = new EntityInsertionAdapter<DiscoveryRoutesCacheEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `discovery_routes_cache` (`cacheKey`,`fetchedAtMillis`,`routesJson`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final DiscoveryRoutesCacheEntity entity) {
        if (entity.cacheKey == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.cacheKey);
        }
        statement.bindLong(2, entity.fetchedAtMillis);
        if (entity.routesJson == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.routesJson);
        }
      }
    };
    this.__preparedStmtOfDeleteOlderThan = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM discovery_routes_cache WHERE fetchedAtMillis < ?";
        return _query;
      }
    };
  }

  @Override
  public void insert(final DiscoveryRoutesCacheEntity entity) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfDiscoveryRoutesCacheEntity.insert(entity);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteOlderThan(final long olderThanMillis) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOlderThan.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, olderThanMillis);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteOlderThan.release(_stmt);
    }
  }

  @Override
  public DiscoveryRoutesCacheEntity getByKey(final String key) {
    final String _sql = "SELECT * FROM discovery_routes_cache WHERE cacheKey = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (key == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, key);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCacheKey = CursorUtil.getColumnIndexOrThrow(_cursor, "cacheKey");
      final int _cursorIndexOfFetchedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "fetchedAtMillis");
      final int _cursorIndexOfRoutesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "routesJson");
      final DiscoveryRoutesCacheEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new DiscoveryRoutesCacheEntity();
        if (_cursor.isNull(_cursorIndexOfCacheKey)) {
          _result.cacheKey = null;
        } else {
          _result.cacheKey = _cursor.getString(_cursorIndexOfCacheKey);
        }
        _result.fetchedAtMillis = _cursor.getLong(_cursorIndexOfFetchedAtMillis);
        if (_cursor.isNull(_cursorIndexOfRoutesJson)) {
          _result.routesJson = null;
        } else {
          _result.routesJson = _cursor.getString(_cursorIndexOfRoutesJson);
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
