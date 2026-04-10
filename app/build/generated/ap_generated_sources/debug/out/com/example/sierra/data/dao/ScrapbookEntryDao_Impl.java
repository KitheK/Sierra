package com.example.sierra.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.sierra.data.entity.ScrapbookEntryEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class ScrapbookEntryDao_Impl implements ScrapbookEntryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ScrapbookEntryEntity> __insertionAdapterOfScrapbookEntryEntity;

  public ScrapbookEntryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfScrapbookEntryEntity = new EntityInsertionAdapter<ScrapbookEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `scrapbook_entries` (`id`,`userId`,`title`,`note`,`imageUri`,`routeId`,`activityId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ScrapbookEntryEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.userId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.userId);
        }
        if (entity.title == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.title);
        }
        if (entity.note == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.note);
        }
        if (entity.imageUri == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.imageUri);
        }
        if (entity.routeId == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.routeId);
        }
        if (entity.activityId == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.activityId);
        }
        statement.bindLong(8, entity.createdAt);
      }
    };
  }

  @Override
  public long insert(final ScrapbookEntryEntity entry) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfScrapbookEntryEntity.insertAndReturnId(entry);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<ScrapbookEntryEntity>> getByUser(final String userId) {
    final String _sql = "SELECT * FROM scrapbook_entries WHERE userId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (userId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, userId);
    }
    return __db.getInvalidationTracker().createLiveData(new String[] {"scrapbook_entries"}, false, new Callable<List<ScrapbookEntryEntity>>() {
      @Override
      @Nullable
      public List<ScrapbookEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUri");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfActivityId = CursorUtil.getColumnIndexOrThrow(_cursor, "activityId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<ScrapbookEntryEntity> _result = new ArrayList<ScrapbookEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScrapbookEntryEntity _item;
            _item = new ScrapbookEntryEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfUserId)) {
              _item.userId = null;
            } else {
              _item.userId = _cursor.getString(_cursorIndexOfUserId);
            }
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _item.title = null;
            } else {
              _item.title = _cursor.getString(_cursorIndexOfTitle);
            }
            if (_cursor.isNull(_cursorIndexOfNote)) {
              _item.note = null;
            } else {
              _item.note = _cursor.getString(_cursorIndexOfNote);
            }
            if (_cursor.isNull(_cursorIndexOfImageUri)) {
              _item.imageUri = null;
            } else {
              _item.imageUri = _cursor.getString(_cursorIndexOfImageUri);
            }
            if (_cursor.isNull(_cursorIndexOfRouteId)) {
              _item.routeId = null;
            } else {
              _item.routeId = _cursor.getLong(_cursorIndexOfRouteId);
            }
            if (_cursor.isNull(_cursorIndexOfActivityId)) {
              _item.activityId = null;
            } else {
              _item.activityId = _cursor.getLong(_cursorIndexOfActivityId);
            }
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
