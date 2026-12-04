package com.example.smartlandmarks.data.local;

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
import com.example.smartlandmarks.data.local.dao.LandmarkDao;
import com.example.smartlandmarks.data.local.dao.LandmarkDao_Impl;
import com.example.smartlandmarks.data.local.dao.PendingVisitDao;
import com.example.smartlandmarks.data.local.dao.PendingVisitDao_Impl;
import com.example.smartlandmarks.data.local.dao.VisitDao;
import com.example.smartlandmarks.data.local.dao.VisitDao_Impl;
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
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LandmarkDatabase_Impl extends LandmarkDatabase {
  private volatile LandmarkDao _landmarkDao;

  private volatile VisitDao _visitDao;

  private volatile PendingVisitDao _pendingVisitDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `landmarks` (`id` INTEGER NOT NULL, `title` TEXT NOT NULL, `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `image` TEXT, `score` REAL NOT NULL, `visitCount` INTEGER NOT NULL, `averageDistance` REAL, `isActive` INTEGER NOT NULL, `lastUpdated` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `visit_history` (`localId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `landmarkId` INTEGER NOT NULL, `landmarkTitle` TEXT NOT NULL, `visitTime` INTEGER NOT NULL, `distance` REAL, `jobId` INTEGER, `status` TEXT NOT NULL, `errorMessage` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `pending_visits` (`localId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `landmarkId` INTEGER NOT NULL, `userLatitude` REAL NOT NULL, `userLongitude` REAL NOT NULL, `createdAt` INTEGER NOT NULL, `syncStatus` TEXT NOT NULL, `jobId` INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '67b9a69161ba057eb7ee7eaddc33ef4e')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `landmarks`");
        db.execSQL("DROP TABLE IF EXISTS `visit_history`");
        db.execSQL("DROP TABLE IF EXISTS `pending_visits`");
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
        final HashMap<String, TableInfo.Column> _columnsLandmarks = new HashMap<String, TableInfo.Column>(10);
        _columnsLandmarks.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("latitude", new TableInfo.Column("latitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("longitude", new TableInfo.Column("longitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("image", new TableInfo.Column("image", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("score", new TableInfo.Column("score", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("visitCount", new TableInfo.Column("visitCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("averageDistance", new TableInfo.Column("averageDistance", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLandmarks.put("lastUpdated", new TableInfo.Column("lastUpdated", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLandmarks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLandmarks = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLandmarks = new TableInfo("landmarks", _columnsLandmarks, _foreignKeysLandmarks, _indicesLandmarks);
        final TableInfo _existingLandmarks = TableInfo.read(db, "landmarks");
        if (!_infoLandmarks.equals(_existingLandmarks)) {
          return new RoomOpenHelper.ValidationResult(false, "landmarks(com.example.smartlandmarks.data.local.entity.LandmarkEntity).\n"
                  + " Expected:\n" + _infoLandmarks + "\n"
                  + " Found:\n" + _existingLandmarks);
        }
        final HashMap<String, TableInfo.Column> _columnsVisitHistory = new HashMap<String, TableInfo.Column>(8);
        _columnsVisitHistory.put("localId", new TableInfo.Column("localId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("landmarkId", new TableInfo.Column("landmarkId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("landmarkTitle", new TableInfo.Column("landmarkTitle", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("visitTime", new TableInfo.Column("visitTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("distance", new TableInfo.Column("distance", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("jobId", new TableInfo.Column("jobId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsVisitHistory.put("errorMessage", new TableInfo.Column("errorMessage", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysVisitHistory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesVisitHistory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoVisitHistory = new TableInfo("visit_history", _columnsVisitHistory, _foreignKeysVisitHistory, _indicesVisitHistory);
        final TableInfo _existingVisitHistory = TableInfo.read(db, "visit_history");
        if (!_infoVisitHistory.equals(_existingVisitHistory)) {
          return new RoomOpenHelper.ValidationResult(false, "visit_history(com.example.smartlandmarks.data.local.entity.VisitEntity).\n"
                  + " Expected:\n" + _infoVisitHistory + "\n"
                  + " Found:\n" + _existingVisitHistory);
        }
        final HashMap<String, TableInfo.Column> _columnsPendingVisits = new HashMap<String, TableInfo.Column>(7);
        _columnsPendingVisits.put("localId", new TableInfo.Column("localId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingVisits.put("landmarkId", new TableInfo.Column("landmarkId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingVisits.put("userLatitude", new TableInfo.Column("userLatitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingVisits.put("userLongitude", new TableInfo.Column("userLongitude", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingVisits.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingVisits.put("syncStatus", new TableInfo.Column("syncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingVisits.put("jobId", new TableInfo.Column("jobId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPendingVisits = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPendingVisits = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPendingVisits = new TableInfo("pending_visits", _columnsPendingVisits, _foreignKeysPendingVisits, _indicesPendingVisits);
        final TableInfo _existingPendingVisits = TableInfo.read(db, "pending_visits");
        if (!_infoPendingVisits.equals(_existingPendingVisits)) {
          return new RoomOpenHelper.ValidationResult(false, "pending_visits(com.example.smartlandmarks.data.local.entity.PendingVisitEntity).\n"
                  + " Expected:\n" + _infoPendingVisits + "\n"
                  + " Found:\n" + _existingPendingVisits);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "67b9a69161ba057eb7ee7eaddc33ef4e", "75d8b23e24d33c2c0f5ad5602f7442dd");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "landmarks","visit_history","pending_visits");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `landmarks`");
      _db.execSQL("DELETE FROM `visit_history`");
      _db.execSQL("DELETE FROM `pending_visits`");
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
    _typeConvertersMap.put(LandmarkDao.class, LandmarkDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(VisitDao.class, VisitDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PendingVisitDao.class, PendingVisitDao_Impl.getRequiredConverters());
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
  public LandmarkDao landmarkDao() {
    if (_landmarkDao != null) {
      return _landmarkDao;
    } else {
      synchronized(this) {
        if(_landmarkDao == null) {
          _landmarkDao = new LandmarkDao_Impl(this);
        }
        return _landmarkDao;
      }
    }
  }

  @Override
  public VisitDao visitDao() {
    if (_visitDao != null) {
      return _visitDao;
    } else {
      synchronized(this) {
        if(_visitDao == null) {
          _visitDao = new VisitDao_Impl(this);
        }
        return _visitDao;
      }
    }
  }

  @Override
  public PendingVisitDao pendingVisitDao() {
    if (_pendingVisitDao != null) {
      return _pendingVisitDao;
    } else {
      synchronized(this) {
        if(_pendingVisitDao == null) {
          _pendingVisitDao = new PendingVisitDao_Impl(this);
        }
        return _pendingVisitDao;
      }
    }
  }
}
