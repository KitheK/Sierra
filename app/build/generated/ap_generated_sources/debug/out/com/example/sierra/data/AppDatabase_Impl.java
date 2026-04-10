package com.example.sierra.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.example.sierra.data.dao.ActivityDao;
import com.example.sierra.data.dao.ActivityDao_Impl;
import com.example.sierra.data.dao.CommunityPostDao;
import com.example.sierra.data.dao.CommunityPostDao_Impl;
import com.example.sierra.data.dao.DiscoveryRoutesCacheDao;
import com.example.sierra.data.dao.DiscoveryRoutesCacheDao_Impl;
import com.example.sierra.data.dao.GroupDao;
import com.example.sierra.data.dao.GroupDao_Impl;
import com.example.sierra.data.dao.RouteDao;
import com.example.sierra.data.dao.RouteDao_Impl;
import com.example.sierra.data.dao.ScrapbookEntryDao;
import com.example.sierra.data.dao.ScrapbookEntryDao_Impl;
import com.example.sierra.data.dao.UserProfileDao;
import com.example.sierra.data.dao.UserProfileDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile RouteDao _routeDao;

  private volatile ActivityDao _activityDao;

  private volatile UserProfileDao _userProfileDao;

  private volatile GroupDao _groupDao;

  private volatile CommunityPostDao _communityPostDao;

  private volatile ScrapbookEntryDao _scrapbookEntryDao;

  private volatile DiscoveryRoutesCacheDao _discoveryRoutesCacheDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(6) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `routes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT, `description` TEXT, `difficulty` TEXT, `activityType` TEXT, `distanceMeters` REAL NOT NULL, `estimatedTimeMinutes` INTEGER NOT NULL, `elevationGainMeters` REAL NOT NULL, `polylineJson` TEXT, `waypointsJson` TEXT, `startLat` REAL NOT NULL, `startLng` REAL NOT NULL, `locationName` TEXT, `rating` REAL NOT NULL, `ratingCount` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isDraft` INTEGER NOT NULL, `isPublished` INTEGER NOT NULL, `creatorName` TEXT, `creatorUserId` TEXT, `discoverySourceId` TEXT, `userSaved` INTEGER NOT NULL, `tagsJson` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `activities` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `routeId` INTEGER NOT NULL, `activityType` TEXT, `name` TEXT, `durationMillis` INTEGER NOT NULL, `distanceMeters` REAL NOT NULL, `averagePaceMinPerKm` REAL NOT NULL, `elevationGainMeters` REAL NOT NULL, `maxSpeedMps` REAL NOT NULL, `averageSpeedMps` REAL NOT NULL, `pathJson` TEXT, `startTime` INTEGER NOT NULL, `endTime` INTEGER NOT NULL, `startLat` REAL NOT NULL, `startLng` REAL NOT NULL, `locationName` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `user_profile` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT, `bio` TEXT, `location` TEXT, `avatarPath` TEXT, `totalRoutes` INTEGER NOT NULL, `totalDistanceKm` REAL NOT NULL, `totalElevationKm` REAL NOT NULL, `memberSince` INTEGER NOT NULL, `interests` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `groups` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT, `description` TEXT, `ownerUserId` TEXT, `memberCount` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `community_posts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` TEXT, `userName` TEXT, `trailName` TEXT, `distance` TEXT, `elevation` TEXT, `duration` TEXT, `imageUri` TEXT, `createdAt` INTEGER NOT NULL, `likes` INTEGER NOT NULL, `comments` INTEGER NOT NULL, `shares` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `scrapbook_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` TEXT, `title` TEXT, `note` TEXT, `imageUri` TEXT, `routeId` INTEGER, `activityId` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `discovery_routes_cache` (`cacheKey` TEXT NOT NULL, `fetchedAtMillis` INTEGER NOT NULL, `routesJson` TEXT NOT NULL, PRIMARY KEY(`cacheKey`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '488283cf79c193339a9c9f54f5affb89')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `routes`");
        db.execSQL("DROP TABLE IF EXISTS `activities`");
        db.execSQL("DROP TABLE IF EXISTS `user_profile`");
        db.execSQL("DROP TABLE IF EXISTS `groups`");
        db.execSQL("DROP TABLE IF EXISTS `community_posts`");
        db.execSQL("DROP TABLE IF EXISTS `scrapbook_entries`");
        db.execSQL("DROP TABLE IF EXISTS `discovery_routes_cache`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsRoutes = new HashMap<String, TableInfo.Column>(24);
        _columnsRoutes.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("difficulty", new TableInfo.Column("difficulty", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("activityType", new TableInfo.Column("activityType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("distanceMeters", new TableInfo.Column("distanceMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("estimatedTimeMinutes", new TableInfo.Column("estimatedTimeMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("elevationGainMeters", new TableInfo.Column("elevationGainMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("polylineJson", new TableInfo.Column("polylineJson", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("waypointsJson", new TableInfo.Column("waypointsJson", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("startLat", new TableInfo.Column("startLat", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("startLng", new TableInfo.Column("startLng", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("locationName", new TableInfo.Column("locationName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("rating", new TableInfo.Column("rating", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("ratingCount", new TableInfo.Column("ratingCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("isDraft", new TableInfo.Column("isDraft", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("isPublished", new TableInfo.Column("isPublished", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("creatorName", new TableInfo.Column("creatorName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("creatorUserId", new TableInfo.Column("creatorUserId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("discoverySourceId", new TableInfo.Column("discoverySourceId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("userSaved", new TableInfo.Column("userSaved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRoutes.put("tagsJson", new TableInfo.Column("tagsJson", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRoutes = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRoutes = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRoutes = new TableInfo("routes", _columnsRoutes, _foreignKeysRoutes, _indicesRoutes);
        final TableInfo _existingRoutes = TableInfo.read(db, "routes");
        if (!_infoRoutes.equals(_existingRoutes)) {
          return new RoomOpenHelper.ValidationResult(false, "routes(com.example.sierra.data.entity.RouteEntity).\n"
                  + " Expected:\n" + _infoRoutes + "\n"
                  + " Found:\n" + _existingRoutes);
        }
        final HashMap<String, TableInfo.Column> _columnsActivities = new HashMap<String, TableInfo.Column>(16);
        _columnsActivities.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("routeId", new TableInfo.Column("routeId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("activityType", new TableInfo.Column("activityType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("durationMillis", new TableInfo.Column("durationMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("distanceMeters", new TableInfo.Column("distanceMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("averagePaceMinPerKm", new TableInfo.Column("averagePaceMinPerKm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("elevationGainMeters", new TableInfo.Column("elevationGainMeters", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("maxSpeedMps", new TableInfo.Column("maxSpeedMps", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("averageSpeedMps", new TableInfo.Column("averageSpeedMps", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("pathJson", new TableInfo.Column("pathJson", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("startTime", new TableInfo.Column("startTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("endTime", new TableInfo.Column("endTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("startLat", new TableInfo.Column("startLat", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("startLng", new TableInfo.Column("startLng", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivities.put("locationName", new TableInfo.Column("locationName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysActivities = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesActivities = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoActivities = new TableInfo("activities", _columnsActivities, _foreignKeysActivities, _indicesActivities);
        final TableInfo _existingActivities = TableInfo.read(db, "activities");
        if (!_infoActivities.equals(_existingActivities)) {
          return new RoomOpenHelper.ValidationResult(false, "activities(com.example.sierra.data.entity.ActivityEntity).\n"
                  + " Expected:\n" + _infoActivities + "\n"
                  + " Found:\n" + _existingActivities);
        }
        final HashMap<String, TableInfo.Column> _columnsUserProfile = new HashMap<String, TableInfo.Column>(10);
        _columnsUserProfile.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("bio", new TableInfo.Column("bio", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("location", new TableInfo.Column("location", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("avatarPath", new TableInfo.Column("avatarPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("totalRoutes", new TableInfo.Column("totalRoutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("totalDistanceKm", new TableInfo.Column("totalDistanceKm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("totalElevationKm", new TableInfo.Column("totalElevationKm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("memberSince", new TableInfo.Column("memberSince", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfile.put("interests", new TableInfo.Column("interests", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUserProfile = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUserProfile = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUserProfile = new TableInfo("user_profile", _columnsUserProfile, _foreignKeysUserProfile, _indicesUserProfile);
        final TableInfo _existingUserProfile = TableInfo.read(db, "user_profile");
        if (!_infoUserProfile.equals(_existingUserProfile)) {
          return new RoomOpenHelper.ValidationResult(false, "user_profile(com.example.sierra.data.entity.UserProfileEntity).\n"
                  + " Expected:\n" + _infoUserProfile + "\n"
                  + " Found:\n" + _existingUserProfile);
        }
        final HashMap<String, TableInfo.Column> _columnsGroups = new HashMap<String, TableInfo.Column>(6);
        _columnsGroups.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGroups.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGroups.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGroups.put("ownerUserId", new TableInfo.Column("ownerUserId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGroups.put("memberCount", new TableInfo.Column("memberCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsGroups.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysGroups = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesGroups = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoGroups = new TableInfo("groups", _columnsGroups, _foreignKeysGroups, _indicesGroups);
        final TableInfo _existingGroups = TableInfo.read(db, "groups");
        if (!_infoGroups.equals(_existingGroups)) {
          return new RoomOpenHelper.ValidationResult(false, "groups(com.example.sierra.data.entity.GroupEntity).\n"
                  + " Expected:\n" + _infoGroups + "\n"
                  + " Found:\n" + _existingGroups);
        }
        final HashMap<String, TableInfo.Column> _columnsCommunityPosts = new HashMap<String, TableInfo.Column>(12);
        _columnsCommunityPosts.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("userId", new TableInfo.Column("userId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("userName", new TableInfo.Column("userName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("trailName", new TableInfo.Column("trailName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("distance", new TableInfo.Column("distance", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("elevation", new TableInfo.Column("elevation", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("duration", new TableInfo.Column("duration", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("imageUri", new TableInfo.Column("imageUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("likes", new TableInfo.Column("likes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("comments", new TableInfo.Column("comments", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCommunityPosts.put("shares", new TableInfo.Column("shares", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCommunityPosts = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCommunityPosts = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCommunityPosts = new TableInfo("community_posts", _columnsCommunityPosts, _foreignKeysCommunityPosts, _indicesCommunityPosts);
        final TableInfo _existingCommunityPosts = TableInfo.read(db, "community_posts");
        if (!_infoCommunityPosts.equals(_existingCommunityPosts)) {
          return new RoomOpenHelper.ValidationResult(false, "community_posts(com.example.sierra.data.entity.CommunityPostEntity).\n"
                  + " Expected:\n" + _infoCommunityPosts + "\n"
                  + " Found:\n" + _existingCommunityPosts);
        }
        final HashMap<String, TableInfo.Column> _columnsScrapbookEntries = new HashMap<String, TableInfo.Column>(8);
        _columnsScrapbookEntries.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("userId", new TableInfo.Column("userId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("title", new TableInfo.Column("title", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("note", new TableInfo.Column("note", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("imageUri", new TableInfo.Column("imageUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("routeId", new TableInfo.Column("routeId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("activityId", new TableInfo.Column("activityId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScrapbookEntries.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysScrapbookEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesScrapbookEntries = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoScrapbookEntries = new TableInfo("scrapbook_entries", _columnsScrapbookEntries, _foreignKeysScrapbookEntries, _indicesScrapbookEntries);
        final TableInfo _existingScrapbookEntries = TableInfo.read(db, "scrapbook_entries");
        if (!_infoScrapbookEntries.equals(_existingScrapbookEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "scrapbook_entries(com.example.sierra.data.entity.ScrapbookEntryEntity).\n"
                  + " Expected:\n" + _infoScrapbookEntries + "\n"
                  + " Found:\n" + _existingScrapbookEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsDiscoveryRoutesCache = new HashMap<String, TableInfo.Column>(3);
        _columnsDiscoveryRoutesCache.put("cacheKey", new TableInfo.Column("cacheKey", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDiscoveryRoutesCache.put("fetchedAtMillis", new TableInfo.Column("fetchedAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDiscoveryRoutesCache.put("routesJson", new TableInfo.Column("routesJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDiscoveryRoutesCache = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDiscoveryRoutesCache = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDiscoveryRoutesCache = new TableInfo("discovery_routes_cache", _columnsDiscoveryRoutesCache, _foreignKeysDiscoveryRoutesCache, _indicesDiscoveryRoutesCache);
        final TableInfo _existingDiscoveryRoutesCache = TableInfo.read(db, "discovery_routes_cache");
        if (!_infoDiscoveryRoutesCache.equals(_existingDiscoveryRoutesCache)) {
          return new RoomOpenHelper.ValidationResult(false, "discovery_routes_cache(com.example.sierra.data.entity.DiscoveryRoutesCacheEntity).\n"
                  + " Expected:\n" + _infoDiscoveryRoutesCache + "\n"
                  + " Found:\n" + _existingDiscoveryRoutesCache);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "488283cf79c193339a9c9f54f5affb89", "cf000481ca91cd5c3499f30aa2d4ff37");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "routes","activities","user_profile","groups","community_posts","scrapbook_entries","discovery_routes_cache");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `routes`");
      _db.execSQL("DELETE FROM `activities`");
      _db.execSQL("DELETE FROM `user_profile`");
      _db.execSQL("DELETE FROM `groups`");
      _db.execSQL("DELETE FROM `community_posts`");
      _db.execSQL("DELETE FROM `scrapbook_entries`");
      _db.execSQL("DELETE FROM `discovery_routes_cache`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(RouteDao.class, RouteDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ActivityDao.class, ActivityDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UserProfileDao.class, UserProfileDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(GroupDao.class, GroupDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CommunityPostDao.class, CommunityPostDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ScrapbookEntryDao.class, ScrapbookEntryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DiscoveryRoutesCacheDao.class, DiscoveryRoutesCacheDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public RouteDao routeDao() {
    if (_routeDao != null) {
      return _routeDao;
    } else {
      synchronized(this) {
        if(_routeDao == null) {
          _routeDao = new RouteDao_Impl(this);
        }
        return _routeDao;
      }
    }
  }

  @Override
  public ActivityDao activityDao() {
    if (_activityDao != null) {
      return _activityDao;
    } else {
      synchronized(this) {
        if(_activityDao == null) {
          _activityDao = new ActivityDao_Impl(this);
        }
        return _activityDao;
      }
    }
  }

  @Override
  public UserProfileDao userProfileDao() {
    if (_userProfileDao != null) {
      return _userProfileDao;
    } else {
      synchronized(this) {
        if(_userProfileDao == null) {
          _userProfileDao = new UserProfileDao_Impl(this);
        }
        return _userProfileDao;
      }
    }
  }

  @Override
  public GroupDao groupDao() {
    if (_groupDao != null) {
      return _groupDao;
    } else {
      synchronized(this) {
        if(_groupDao == null) {
          _groupDao = new GroupDao_Impl(this);
        }
        return _groupDao;
      }
    }
  }

  @Override
  public CommunityPostDao communityPostDao() {
    if (_communityPostDao != null) {
      return _communityPostDao;
    } else {
      synchronized(this) {
        if(_communityPostDao == null) {
          _communityPostDao = new CommunityPostDao_Impl(this);
        }
        return _communityPostDao;
      }
    }
  }

  @Override
  public ScrapbookEntryDao scrapbookEntryDao() {
    if (_scrapbookEntryDao != null) {
      return _scrapbookEntryDao;
    } else {
      synchronized(this) {
        if(_scrapbookEntryDao == null) {
          _scrapbookEntryDao = new ScrapbookEntryDao_Impl(this);
        }
        return _scrapbookEntryDao;
      }
    }
  }

  @Override
  public DiscoveryRoutesCacheDao discoveryRoutesCacheDao() {
    if (_discoveryRoutesCacheDao != null) {
      return _discoveryRoutesCacheDao;
    } else {
      synchronized(this) {
        if(_discoveryRoutesCacheDao == null) {
          _discoveryRoutesCacheDao = new DiscoveryRoutesCacheDao_Impl(this);
        }
        return _discoveryRoutesCacheDao;
      }
    }
  }
}
