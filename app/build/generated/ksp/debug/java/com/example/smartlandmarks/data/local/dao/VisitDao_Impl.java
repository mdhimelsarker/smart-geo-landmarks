package com.example.smartlandmarks.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.smartlandmarks.data.local.entity.VisitEntity;
import java.lang.Class;
import java.lang.Double;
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
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class VisitDao_Impl implements VisitDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<VisitEntity> __insertionAdapterOfVisitEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateVisitByJobId;

  public VisitDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVisitEntity = new EntityInsertionAdapter<VisitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `visit_history` (`localId`,`landmarkId`,`landmarkTitle`,`visitTime`,`distance`,`jobId`,`status`,`errorMessage`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VisitEntity entity) {
        statement.bindLong(1, entity.getLocalId());
        statement.bindLong(2, entity.getLandmarkId());
        statement.bindString(3, entity.getLandmarkTitle());
        statement.bindLong(4, entity.getVisitTime());
        if (entity.getDistance() == null) {
          statement.bindNull(5);
        } else {
          statement.bindDouble(5, entity.getDistance());
        }
        if (entity.getJobId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getJobId());
        }
        statement.bindString(7, entity.getStatus());
        if (entity.getErrorMessage() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getErrorMessage());
        }
      }
    };
    this.__preparedStmtOfUpdateVisitByJobId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE visit_history SET status = ?, distance = ?, errorMessage = ? WHERE jobId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertVisit(final VisitEntity visit, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfVisitEntity.insertAndReturnId(visit);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateVisitByJobId(final long jobId, final String status, final Double distance,
      final String errorMessage, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateVisitByJobId.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        if (distance == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindDouble(_argIndex, distance);
        }
        _argIndex = 3;
        if (errorMessage == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, errorMessage);
        }
        _argIndex = 4;
        _stmt.bindLong(_argIndex, jobId);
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
          __preparedStmtOfUpdateVisitByJobId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<VisitEntity>> getAllVisits() {
    final String _sql = "SELECT * FROM visit_history ORDER BY visitTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"visit_history"}, new Callable<List<VisitEntity>>() {
      @Override
      @NonNull
      public List<VisitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfLandmarkId = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkId");
          final int _cursorIndexOfLandmarkTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkTitle");
          final int _cursorIndexOfVisitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "visitTime");
          final int _cursorIndexOfDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "distance");
          final int _cursorIndexOfJobId = CursorUtil.getColumnIndexOrThrow(_cursor, "jobId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final List<VisitEntity> _result = new ArrayList<VisitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VisitEntity _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final long _tmpLandmarkId;
            _tmpLandmarkId = _cursor.getLong(_cursorIndexOfLandmarkId);
            final String _tmpLandmarkTitle;
            _tmpLandmarkTitle = _cursor.getString(_cursorIndexOfLandmarkTitle);
            final long _tmpVisitTime;
            _tmpVisitTime = _cursor.getLong(_cursorIndexOfVisitTime);
            final Double _tmpDistance;
            if (_cursor.isNull(_cursorIndexOfDistance)) {
              _tmpDistance = null;
            } else {
              _tmpDistance = _cursor.getDouble(_cursorIndexOfDistance);
            }
            final Long _tmpJobId;
            if (_cursor.isNull(_cursorIndexOfJobId)) {
              _tmpJobId = null;
            } else {
              _tmpJobId = _cursor.getLong(_cursorIndexOfJobId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            _item = new VisitEntity(_tmpLocalId,_tmpLandmarkId,_tmpLandmarkTitle,_tmpVisitTime,_tmpDistance,_tmpJobId,_tmpStatus,_tmpErrorMessage);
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
  public Object getVisitByJobId(final long jobId,
      final Continuation<? super VisitEntity> $completion) {
    final String _sql = "SELECT * FROM visit_history WHERE jobId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, jobId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<VisitEntity>() {
      @Override
      @Nullable
      public VisitEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfLandmarkId = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkId");
          final int _cursorIndexOfLandmarkTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkTitle");
          final int _cursorIndexOfVisitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "visitTime");
          final int _cursorIndexOfDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "distance");
          final int _cursorIndexOfJobId = CursorUtil.getColumnIndexOrThrow(_cursor, "jobId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final VisitEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final long _tmpLandmarkId;
            _tmpLandmarkId = _cursor.getLong(_cursorIndexOfLandmarkId);
            final String _tmpLandmarkTitle;
            _tmpLandmarkTitle = _cursor.getString(_cursorIndexOfLandmarkTitle);
            final long _tmpVisitTime;
            _tmpVisitTime = _cursor.getLong(_cursorIndexOfVisitTime);
            final Double _tmpDistance;
            if (_cursor.isNull(_cursorIndexOfDistance)) {
              _tmpDistance = null;
            } else {
              _tmpDistance = _cursor.getDouble(_cursorIndexOfDistance);
            }
            final Long _tmpJobId;
            if (_cursor.isNull(_cursorIndexOfJobId)) {
              _tmpJobId = null;
            } else {
              _tmpJobId = _cursor.getLong(_cursorIndexOfJobId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            _result = new VisitEntity(_tmpLocalId,_tmpLandmarkId,_tmpLandmarkTitle,_tmpVisitTime,_tmpDistance,_tmpJobId,_tmpStatus,_tmpErrorMessage);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingVisits(final Continuation<? super List<VisitEntity>> $completion) {
    final String _sql = "SELECT * FROM visit_history WHERE status = 'pending'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<VisitEntity>>() {
      @Override
      @NonNull
      public List<VisitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLocalId = CursorUtil.getColumnIndexOrThrow(_cursor, "localId");
          final int _cursorIndexOfLandmarkId = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkId");
          final int _cursorIndexOfLandmarkTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarkTitle");
          final int _cursorIndexOfVisitTime = CursorUtil.getColumnIndexOrThrow(_cursor, "visitTime");
          final int _cursorIndexOfDistance = CursorUtil.getColumnIndexOrThrow(_cursor, "distance");
          final int _cursorIndexOfJobId = CursorUtil.getColumnIndexOrThrow(_cursor, "jobId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final List<VisitEntity> _result = new ArrayList<VisitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VisitEntity _item;
            final long _tmpLocalId;
            _tmpLocalId = _cursor.getLong(_cursorIndexOfLocalId);
            final long _tmpLandmarkId;
            _tmpLandmarkId = _cursor.getLong(_cursorIndexOfLandmarkId);
            final String _tmpLandmarkTitle;
            _tmpLandmarkTitle = _cursor.getString(_cursorIndexOfLandmarkTitle);
            final long _tmpVisitTime;
            _tmpVisitTime = _cursor.getLong(_cursorIndexOfVisitTime);
            final Double _tmpDistance;
            if (_cursor.isNull(_cursorIndexOfDistance)) {
              _tmpDistance = null;
            } else {
              _tmpDistance = _cursor.getDouble(_cursorIndexOfDistance);
            }
            final Long _tmpJobId;
            if (_cursor.isNull(_cursorIndexOfJobId)) {
              _tmpJobId = null;
            } else {
              _tmpJobId = _cursor.getLong(_cursorIndexOfJobId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            _item = new VisitEntity(_tmpLocalId,_tmpLandmarkId,_tmpLandmarkTitle,_tmpVisitTime,_tmpDistance,_tmpJobId,_tmpStatus,_tmpErrorMessage);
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
