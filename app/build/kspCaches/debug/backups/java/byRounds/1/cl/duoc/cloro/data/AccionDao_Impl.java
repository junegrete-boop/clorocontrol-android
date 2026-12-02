package cl.duoc.cloro.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AccionDao_Impl implements AccionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Accion> __insertionAdapterOfAccion;

  public AccionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAccion = new EntityInsertionAdapter<Accion>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `acciones` (`id`,`alertaId`,`codigoPunto`,`descripcion`,`responsable`,`fecha`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Accion entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getAlertaId());
        statement.bindString(3, entity.getCodigoPunto());
        statement.bindString(4, entity.getDescripcion());
        statement.bindString(5, entity.getResponsable());
        statement.bindLong(6, entity.getFecha());
      }
    };
  }

  @Override
  public Object insertar(final Accion a, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfAccion.insertAndReturnId(a);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Accion>> observarDe(final long alertaId) {
    final String _sql = "SELECT * FROM acciones WHERE alertaId = ? ORDER BY fecha DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, alertaId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"acciones"}, new Callable<List<Accion>>() {
      @Override
      @NonNull
      public List<Accion> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAlertaId = CursorUtil.getColumnIndexOrThrow(_cursor, "alertaId");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfResponsable = CursorUtil.getColumnIndexOrThrow(_cursor, "responsable");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final List<Accion> _result = new ArrayList<Accion>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Accion _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpAlertaId;
            _tmpAlertaId = _cursor.getLong(_cursorIndexOfAlertaId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final String _tmpResponsable;
            _tmpResponsable = _cursor.getString(_cursorIndexOfResponsable);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            _item = new Accion(_tmpId,_tmpAlertaId,_tmpCodigoPunto,_tmpDescripcion,_tmpResponsable,_tmpFecha);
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
  public Object contar(final long alertaId, final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM acciones WHERE alertaId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, alertaId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
