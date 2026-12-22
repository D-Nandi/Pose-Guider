package com.poseguider.app.data.local;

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
import java.lang.Class;
import java.lang.Exception;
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
public final class PoseGuideDao_Impl implements PoseGuideDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PoseGuideEntity> __insertionAdapterOfPoseGuideEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteGuideById;

  public PoseGuideDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPoseGuideEntity = new EntityInsertionAdapter<PoseGuideEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `pose_guides` (`id`,`title`,`category`,`framingHint`,`aspectRatio`,`landmarksJson`,`vectorSvgPath`,`referenceImagePath`,`isCustom`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PoseGuideEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getCategory());
        statement.bindString(4, entity.getFramingHint());
        statement.bindString(5, entity.getAspectRatio());
        statement.bindString(6, entity.getLandmarksJson());
        statement.bindString(7, entity.getVectorSvgPath());
        if (entity.getReferenceImagePath() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getReferenceImagePath());
        }
        final int _tmp = entity.isCustom() ? 1 : 0;
        statement.bindLong(9, _tmp);
        statement.bindLong(10, entity.getCreatedAt());
      }
    };
    this.__preparedStmtOfDeleteGuideById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM pose_guides WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertGuide(final PoseGuideEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPoseGuideEntity.insert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteGuideById(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteGuideById.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfDeleteGuideById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PoseGuideEntity>> getGuidesByCategory(final String category) {
    final String _sql = "SELECT * FROM pose_guides WHERE category = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pose_guides"}, new Callable<List<PoseGuideEntity>>() {
      @Override
      @NonNull
      public List<PoseGuideEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFramingHint = CursorUtil.getColumnIndexOrThrow(_cursor, "framingHint");
          final int _cursorIndexOfAspectRatio = CursorUtil.getColumnIndexOrThrow(_cursor, "aspectRatio");
          final int _cursorIndexOfLandmarksJson = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarksJson");
          final int _cursorIndexOfVectorSvgPath = CursorUtil.getColumnIndexOrThrow(_cursor, "vectorSvgPath");
          final int _cursorIndexOfReferenceImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceImagePath");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PoseGuideEntity> _result = new ArrayList<PoseGuideEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PoseGuideEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpFramingHint;
            _tmpFramingHint = _cursor.getString(_cursorIndexOfFramingHint);
            final String _tmpAspectRatio;
            _tmpAspectRatio = _cursor.getString(_cursorIndexOfAspectRatio);
            final String _tmpLandmarksJson;
            _tmpLandmarksJson = _cursor.getString(_cursorIndexOfLandmarksJson);
            final String _tmpVectorSvgPath;
            _tmpVectorSvgPath = _cursor.getString(_cursorIndexOfVectorSvgPath);
            final String _tmpReferenceImagePath;
            if (_cursor.isNull(_cursorIndexOfReferenceImagePath)) {
              _tmpReferenceImagePath = null;
            } else {
              _tmpReferenceImagePath = _cursor.getString(_cursorIndexOfReferenceImagePath);
            }
            final boolean _tmpIsCustom;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PoseGuideEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpFramingHint,_tmpAspectRatio,_tmpLandmarksJson,_tmpVectorSvgPath,_tmpReferenceImagePath,_tmpIsCustom,_tmpCreatedAt);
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
  public Flow<List<PoseGuideEntity>> getAllGuides() {
    final String _sql = "SELECT * FROM pose_guides ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pose_guides"}, new Callable<List<PoseGuideEntity>>() {
      @Override
      @NonNull
      public List<PoseGuideEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFramingHint = CursorUtil.getColumnIndexOrThrow(_cursor, "framingHint");
          final int _cursorIndexOfAspectRatio = CursorUtil.getColumnIndexOrThrow(_cursor, "aspectRatio");
          final int _cursorIndexOfLandmarksJson = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarksJson");
          final int _cursorIndexOfVectorSvgPath = CursorUtil.getColumnIndexOrThrow(_cursor, "vectorSvgPath");
          final int _cursorIndexOfReferenceImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceImagePath");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PoseGuideEntity> _result = new ArrayList<PoseGuideEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PoseGuideEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpFramingHint;
            _tmpFramingHint = _cursor.getString(_cursorIndexOfFramingHint);
            final String _tmpAspectRatio;
            _tmpAspectRatio = _cursor.getString(_cursorIndexOfAspectRatio);
            final String _tmpLandmarksJson;
            _tmpLandmarksJson = _cursor.getString(_cursorIndexOfLandmarksJson);
            final String _tmpVectorSvgPath;
            _tmpVectorSvgPath = _cursor.getString(_cursorIndexOfVectorSvgPath);
            final String _tmpReferenceImagePath;
            if (_cursor.isNull(_cursorIndexOfReferenceImagePath)) {
              _tmpReferenceImagePath = null;
            } else {
              _tmpReferenceImagePath = _cursor.getString(_cursorIndexOfReferenceImagePath);
            }
            final boolean _tmpIsCustom;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PoseGuideEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpFramingHint,_tmpAspectRatio,_tmpLandmarksJson,_tmpVectorSvgPath,_tmpReferenceImagePath,_tmpIsCustom,_tmpCreatedAt);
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
  public Object getGuideById(final String id,
      final Continuation<? super PoseGuideEntity> $completion) {
    final String _sql = "SELECT * FROM pose_guides WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PoseGuideEntity>() {
      @Override
      @Nullable
      public PoseGuideEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFramingHint = CursorUtil.getColumnIndexOrThrow(_cursor, "framingHint");
          final int _cursorIndexOfAspectRatio = CursorUtil.getColumnIndexOrThrow(_cursor, "aspectRatio");
          final int _cursorIndexOfLandmarksJson = CursorUtil.getColumnIndexOrThrow(_cursor, "landmarksJson");
          final int _cursorIndexOfVectorSvgPath = CursorUtil.getColumnIndexOrThrow(_cursor, "vectorSvgPath");
          final int _cursorIndexOfReferenceImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "referenceImagePath");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final PoseGuideEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpFramingHint;
            _tmpFramingHint = _cursor.getString(_cursorIndexOfFramingHint);
            final String _tmpAspectRatio;
            _tmpAspectRatio = _cursor.getString(_cursorIndexOfAspectRatio);
            final String _tmpLandmarksJson;
            _tmpLandmarksJson = _cursor.getString(_cursorIndexOfLandmarksJson);
            final String _tmpVectorSvgPath;
            _tmpVectorSvgPath = _cursor.getString(_cursorIndexOfVectorSvgPath);
            final String _tmpReferenceImagePath;
            if (_cursor.isNull(_cursorIndexOfReferenceImagePath)) {
              _tmpReferenceImagePath = null;
            } else {
              _tmpReferenceImagePath = _cursor.getString(_cursorIndexOfReferenceImagePath);
            }
            final boolean _tmpIsCustom;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new PoseGuideEntity(_tmpId,_tmpTitle,_tmpCategory,_tmpFramingHint,_tmpAspectRatio,_tmpLandmarksJson,_tmpVectorSvgPath,_tmpReferenceImagePath,_tmpIsCustom,_tmpCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
