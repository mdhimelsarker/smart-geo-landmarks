package com.example.smartlandmarks.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.smartlandmarks.data.local.entity.PendingVisitEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PendingVisitDao_Impl implements PendingVisitDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PendingVisitEntity> __insertionAdapterOfPendingVisitEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdatePendingVisitJobId;

  private final SharedSQLiteStatement __preparedStmtOfDeletePendingVisit;

  public PendingVisitDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPendingVisitEntity = new EntityInsertionAdapter<PendingVisitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `pending_visits` (`localId`,`landmarkId`,`userLatitude`,`userLongitude`,`createdAt`,`syncStatus`,`jobId`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PendingVisitEntity entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindLong(2, entity.getLandmarkId());
        statement.bindDouble(3, entity.getUserLatitude());
        statement.bindDouble(4, entity.getUserLongitude());
        statement.bindLong(5, entity.getCreatedAt());
        statement.bindString(6, entity.getSyncStatus());
        if (entity.getJobId() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getJobId());
        }
      }
    };
    this.__preparedStmtOfUpdatePendingVisitJobId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE pending_visits SET jobId = ?, syncStatus = ? WHERE localId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeletePendingVisit = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM pending_visits WHERE localId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertPendingVisit(final PendingVisitEntity pendingVisit,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPendingVisitEntity.insertAndReturnId(pendingVisit);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updatePendingVisitJobId(final long localId, final long jobId,
      final String syncStatus, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdatePendingVisitJobId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, jobId);
        _argIndex = 2;
        _stmt.bindString(_argIndex, syncStatus);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, localId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdatePendingVisitJobId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deletePendingVisit(final long localId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeletePendingVisit.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, localId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeletePendingVisit.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getUnsentQueuedVisits(
      final Continuation<? super List<PendingVisitEntity>> $completion) {
    final String _sql = "SELECT * FROM pending_visits WHERE syncStatus = 'queued'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PendingVisitEntity>>() {
      @Override
      @NonNull
      public List<PendingVisitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfLandmarkId = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkId");
          final int _cursorIndexOfUserLatitude = CursorUtil.getColumnIndexOrThrow(_cursor, "userLatitude");
          final int _cursorIndexOfUserLongitude = CursorUtil.getColumnIndexOrThrow(_cursor, "userLongitude");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final int _cursorIndexOfJobId = CursorUtil.getColumnIndexOrThrow(_cursor, "jobId");
          final List<PendingVisitEntity> _result = new ArrayList<PendingVisitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PendingVisitEntity _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final long _tmpLandmarkId;
            _tmpLandmarkId = _cursor.getLong(_cursorIndexOfLandmarkId);
            final double _tmpUserLatitude;
            _tmpUserLatitude = _cursor.getDouble(_cursorIndexOfUserLatitude);
            final double _tmpUserLongitude;
            _tmpUserLongitude = _cursor.getDouble(_cursorIndexOfUserLongitude);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final String _tmpSyncStatus;
            _tmpSyncStatus = _cursor.getString(_cursorIndexOfSyncStatus);
            final Long _tmpJobId;
            if (_cursor.isNull(_cursorIndexOfJobId)) {
              _tmpJobId = null;
            } else {
              _tmpJobId = _cursor.getLong(_cursorIndexOfJobId);
            }
            _item = new PendingVisitEntity(_tmpLocalId,_tmpLandmarkId,_tmpUserLatitude,_tmpUserLongitude,_tmpCreatedAt,_tmpSyncStatus,_tmpJobId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
