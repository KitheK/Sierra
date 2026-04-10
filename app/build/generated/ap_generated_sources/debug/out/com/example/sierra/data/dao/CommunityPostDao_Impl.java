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
import com.example.sierra.data.entity.CommunityPostEntity;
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
public final class CommunityPostDao_Impl implements CommunityPostDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CommunityPostEntity> __insertionAdapterOfCommunityPostEntity;

  public CommunityPostDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCommunityPostEntity = new EntityInsertionAdapter<CommunityPostEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `community_posts` (`id`,`userId`,`userName`,`trailName`,`distance`,`elevation`,`duration`,`imageUri`,`createdAt`,`likes`,`comments`,`shares`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CommunityPostEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.userId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.userId);
        }
        if (entity.userName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.userName);
        }
        if (entity.trailName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.trailName);
        }
        if (entity.distance == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.distance);
        }
        if (entity.elevation == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.elevation);
        }
        if (entity.duration == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.duration);
        }
        if (entity.imageUri == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.imageUri);
        }
        statement.bindLong(9, entity.createdAt);
        statement.bindLong(10, entity.likes);
        statement.bindLong(11, entity.comments);
        statement.bindLong(12, entity.shares);
      }
    };
  }

  @Override
  public long insert(final CommunityPostEntity post) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfCommunityPostEntity.insertAndReturnId(post);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<CommunityPostEntity>> getAll() {
    final String _sql = "SELECT * FROM community_posts ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"community_posts"}, false, new Callable<List<CommunityPostEntity>>() {
      @Override
      @Nullable
      public List<CommunityPostEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfUserName = CursorUtil.getColumnIndexOrThrow(_cursor, "userName");
          final int _cursorIndexOfTrailName = CursorUtil.getColumnIndexOrThrow(_cursor, "trailName");
          final int _cursorIndexOfDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "distance");
          final int _cursorIndexOfElevation = CursorUtil.getColumnIndexOrThrow(_cursor, "elevation");
          final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
          final int _cursorIndexOfImageUri = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUri");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfLikes = CursorUtil.getColumnIndexOrThrow(_cursor, "likes");
          final int _cursorIndexOfComments = CursorUtil.getColumnIndexOrThrow(_cursor, "comments");
          final int _cursorIndexOfShares = CursorUtil.getColumnIndexOrThrow(_cursor, "shares");
          final List<CommunityPostEntity> _result = new ArrayList<CommunityPostEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CommunityPostEntity _item;
            _item = new CommunityPostEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfUserId)) {
              _item.userId = null;
            } else {
              _item.userId = _cursor.getString(_cursorIndexOfUserId);
            }
            if (_cursor.isNull(_cursorIndexOfUserName)) {
              _item.userName = null;
            } else {
              _item.userName = _cursor.getString(_cursorIndexOfUserName);
            }
            if (_cursor.isNull(_cursorIndexOfTrailName)) {
              _item.trailName = null;
            } else {
              _item.trailName = _cursor.getString(_cursorIndexOfTrailName);
            }
            if (_cursor.isNull(_cursorIndexOfDistance)) {
              _item.distance = null;
            } else {
              _item.distance = _cursor.getString(_cursorIndexOfDistance);
            }
            if (_cursor.isNull(_cursorIndexOfElevation)) {
              _item.elevation = null;
            } else {
              _item.elevation = _cursor.getString(_cursorIndexOfElevation);
            }
            if (_cursor.isNull(_cursorIndexOfDuration)) {
              _item.duration = null;
            } else {
              _item.duration = _cursor.getString(_cursorIndexOfDuration);
            }
            if (_cursor.isNull(_cursorIndexOfImageUri)) {
              _item.imageUri = null;
            } else {
              _item.imageUri = _cursor.getString(_cursorIndexOfImageUri);
            }
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.likes = _cursor.getInt(_cursorIndexOfLikes);
            _item.comments = _cursor.getInt(_cursorIndexOfComments);
            _item.shares = _cursor.getInt(_cursorIndexOfShares);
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
  public int getCountSync() {
    final String _sql = "SELECT COUNT(*) FROM community_posts";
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
