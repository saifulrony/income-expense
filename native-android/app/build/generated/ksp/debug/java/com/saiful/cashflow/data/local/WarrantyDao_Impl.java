package com.saiful.cashflow.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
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
public final class WarrantyDao_Impl implements WarrantyDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WarrantyEntity> __insertionAdapterOfWarrantyEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public WarrantyDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWarrantyEntity = new EntityInsertionAdapter<WarrantyEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `warranties` (`id`,`productName`,`storeName`,`purchaseDateMs`,`durationMonths`,`expiryDateMs`,`note`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WarrantyEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getProductName());
        statement.bindString(3, entity.getStoreName());
        statement.bindLong(4, entity.getPurchaseDateMs());
        statement.bindLong(5, entity.getDurationMonths());
        statement.bindLong(6, entity.getExpiryDateMs());
        statement.bindString(7, entity.getNote());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM warranties WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final WarrantyEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWarrantyEntity.insert(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<WarrantyEntity>> observeAll() {
    final String _sql = "SELECT * FROM warranties ORDER BY expiryDateMs ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"warranties"}, new Callable<List<WarrantyEntity>>() {
      @Override
      @NonNull
      public List<WarrantyEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "productName");
          final int _cursorIndexOfStoreName = CursorUtil.getColumnIndexOrThrow(_cursor, "storeName");
          final int _cursorIndexOfPurchaseDateMs = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDateMs");
          final int _cursorIndexOfDurationMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMonths");
          final int _cursorIndexOfExpiryDateMs = CursorUtil.getColumnIndexOrThrow(_cursor, "expiryDateMs");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<WarrantyEntity> _result = new ArrayList<WarrantyEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WarrantyEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpProductName;
            _tmpProductName = _cursor.getString(_cursorIndexOfProductName);
            final String _tmpStoreName;
            _tmpStoreName = _cursor.getString(_cursorIndexOfStoreName);
            final long _tmpPurchaseDateMs;
            _tmpPurchaseDateMs = _cursor.getLong(_cursorIndexOfPurchaseDateMs);
            final int _tmpDurationMonths;
            _tmpDurationMonths = _cursor.getInt(_cursorIndexOfDurationMonths);
            final long _tmpExpiryDateMs;
            _tmpExpiryDateMs = _cursor.getLong(_cursorIndexOfExpiryDateMs);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _item = new WarrantyEntity(_tmpId,_tmpProductName,_tmpStoreName,_tmpPurchaseDateMs,_tmpDurationMonths,_tmpExpiryDateMs,_tmpNote);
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
