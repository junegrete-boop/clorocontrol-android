package cl.duoc.cloro.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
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
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AlertaDao_Impl implements AlertaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Alerta> __insertionAdapterOfAlerta;

  private final EntityDeletionOrUpdateAdapter<Alerta> __updateAdapterOfAlerta;

  public AlertaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAlerta = new EntityInsertionAdapter<Alerta>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `alertas` (`id`,`codigoPunto`,`ppm`,`desviacion`,`gravedad`,`fecha`,`estado`,`fechaCierre`,`cerradaPor`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Alerta entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCodigoPunto());
        statement.bindDouble(3, entity.getPpm());
        statement.bindString(4, entity.getDesviacion());
        statement.bindString(5, entity.getGravedad());
        statement.bindLong(6, entity.getFecha());
        statement.bindString(7, entity.getEstado());
        if (entity.getFechaCierre() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getFechaCierre());
        }
        if (entity.getCerradaPor() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCerradaPor());
        }
      }
    };
    this.__updateAdapterOfAlerta = new EntityDeletionOrUpdateAdapter<Alerta>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `alertas` SET `id` = ?,`codigoPunto` = ?,`ppm` = ?,`desviacion` = ?,`gravedad` = ?,`fecha` = ?,`estado` = ?,`fechaCierre` = ?,`cerradaPor` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Alerta entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCodigoPunto());
        statement.bindDouble(3, entity.getPpm());
        statement.bindString(4, entity.getDesviacion());
        statement.bindString(5, entity.getGravedad());
        statement.bindLong(6, entity.getFecha());
        statement.bindString(7, entity.getEstado());
        if (entity.getFechaCierre() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getFechaCierre());
        }
        if (entity.getCerradaPor() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCerradaPor());
        }
        statement.bindLong(10, entity.getId());
      }
    };
  }

  @Override
  public Object insertar(final Alerta a, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfAlerta.insertAndReturnId(a);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object actualizar(final Alerta a, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfAlerta.handle(a);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Alerta>> observarTodas() {
    final String _sql = "SELECT * FROM alertas ORDER BY fecha DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"alertas"}, new Callable<List<Alerta>>() {
      @Override
      @NonNull
      public List<Alerta> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfDesviacion = CursorUtil.getColumnIndexOrThrow(_cursor, "desviacion");
          final int _cursorIndexOfGravedad = CursorUtil.getColumnIndexOrThrow(_cursor, "gravedad");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfFechaCierre = CursorUtil.getColumnIndexOrThrow(_cursor, "fechaCierre");
          final int _cursorIndexOfCerradaPor = CursorUtil.getColumnIndexOrThrow(_cursor, "cerradaPor");
          final List<Alerta> _result = new ArrayList<Alerta>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Alerta _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final String _tmpDesviacion;
            _tmpDesviacion = _cursor.getString(_cursorIndexOfDesviacion);
            final String _tmpGravedad;
            _tmpGravedad = _cursor.getString(_cursorIndexOfGravedad);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final Long _tmpFechaCierre;
            if (_cursor.isNull(_cursorIndexOfFechaCierre)) {
              _tmpFechaCierre = null;
            } else {
              _tmpFechaCierre = _cursor.getLong(_cursorIndexOfFechaCierre);
            }
            final String _tmpCerradaPor;
            if (_cursor.isNull(_cursorIndexOfCerradaPor)) {
              _tmpCerradaPor = null;
            } else {
              _tmpCerradaPor = _cursor.getString(_cursorIndexOfCerradaPor);
            }
            _item = new Alerta(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpDesviacion,_tmpGravedad,_tmpFecha,_tmpEstado,_tmpFechaCierre,_tmpCerradaPor);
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
  public Flow<Alerta> observar(final long id) {
    final String _sql = "SELECT * FROM alertas WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"alertas"}, new Callable<Alerta>() {
      @Override
      @Nullable
      public Alerta call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfDesviacion = CursorUtil.getColumnIndexOrThrow(_cursor, "desviacion");
          final int _cursorIndexOfGravedad = CursorUtil.getColumnIndexOrThrow(_cursor, "gravedad");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfFechaCierre = CursorUtil.getColumnIndexOrThrow(_cursor, "fechaCierre");
          final int _cursorIndexOfCerradaPor = CursorUtil.getColumnIndexOrThrow(_cursor, "cerradaPor");
          final Alerta _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final String _tmpDesviacion;
            _tmpDesviacion = _cursor.getString(_cursorIndexOfDesviacion);
            final String _tmpGravedad;
            _tmpGravedad = _cursor.getString(_cursorIndexOfGravedad);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final Long _tmpFechaCierre;
            if (_cursor.isNull(_cursorIndexOfFechaCierre)) {
              _tmpFechaCierre = null;
            } else {
              _tmpFechaCierre = _cursor.getLong(_cursorIndexOfFechaCierre);
            }
            final String _tmpCerradaPor;
            if (_cursor.isNull(_cursorIndexOfCerradaPor)) {
              _tmpCerradaPor = null;
            } else {
              _tmpCerradaPor = _cursor.getString(_cursorIndexOfCerradaPor);
            }
            _result = new Alerta(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpDesviacion,_tmpGravedad,_tmpFecha,_tmpEstado,_tmpFechaCierre,_tmpCerradaPor);
          } else {
            _result = null;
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
  public Object obtener(final long id, final Continuation<? super Alerta> $completion) {
    final String _sql = "SELECT * FROM alertas WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Alerta>() {
      @Override
      @Nullable
      public Alerta call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfDesviacion = CursorUtil.getColumnIndexOrThrow(_cursor, "desviacion");
          final int _cursorIndexOfGravedad = CursorUtil.getColumnIndexOrThrow(_cursor, "gravedad");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfFechaCierre = CursorUtil.getColumnIndexOrThrow(_cursor, "fechaCierre");
          final int _cursorIndexOfCerradaPor = CursorUtil.getColumnIndexOrThrow(_cursor, "cerradaPor");
          final Alerta _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final String _tmpDesviacion;
            _tmpDesviacion = _cursor.getString(_cursorIndexOfDesviacion);
            final String _tmpGravedad;
            _tmpGravedad = _cursor.getString(_cursorIndexOfGravedad);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final Long _tmpFechaCierre;
            if (_cursor.isNull(_cursorIndexOfFechaCierre)) {
              _tmpFechaCierre = null;
            } else {
              _tmpFechaCierre = _cursor.getLong(_cursorIndexOfFechaCierre);
            }
            final String _tmpCerradaPor;
            if (_cursor.isNull(_cursorIndexOfCerradaPor)) {
              _tmpCerradaPor = null;
            } else {
              _tmpCerradaPor = _cursor.getString(_cursorIndexOfCerradaPor);
            }
            _result = new Alerta(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpDesviacion,_tmpGravedad,_tmpFecha,_tmpEstado,_tmpFechaCierre,_tmpCerradaPor);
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
  public Object abiertaDe(final String codigo, final String desviacion,
      final Continuation<? super Alerta> $completion) {
    final String _sql = "SELECT * FROM alertas WHERE codigoPunto = ? AND desviacion = ? AND estado != 'CERRADA' LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, codigo);
    _argIndex = 2;
    _statement.bindString(_argIndex, desviacion);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Alerta>() {
      @Override
      @Nullable
      public Alerta call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfDesviacion = CursorUtil.getColumnIndexOrThrow(_cursor, "desviacion");
          final int _cursorIndexOfGravedad = CursorUtil.getColumnIndexOrThrow(_cursor, "gravedad");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfFechaCierre = CursorUtil.getColumnIndexOrThrow(_cursor, "fechaCierre");
          final int _cursorIndexOfCerradaPor = CursorUtil.getColumnIndexOrThrow(_cursor, "cerradaPor");
          final Alerta _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final String _tmpDesviacion;
            _tmpDesviacion = _cursor.getString(_cursorIndexOfDesviacion);
            final String _tmpGravedad;
            _tmpGravedad = _cursor.getString(_cursorIndexOfGravedad);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final Long _tmpFechaCierre;
            if (_cursor.isNull(_cursorIndexOfFechaCierre)) {
              _tmpFechaCierre = null;
            } else {
              _tmpFechaCierre = _cursor.getLong(_cursorIndexOfFechaCierre);
            }
            final String _tmpCerradaPor;
            if (_cursor.isNull(_cursorIndexOfCerradaPor)) {
              _tmpCerradaPor = null;
            } else {
              _tmpCerradaPor = _cursor.getString(_cursorIndexOfCerradaPor);
            }
            _result = new Alerta(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpDesviacion,_tmpGravedad,_tmpFecha,_tmpEstado,_tmpFechaCierre,_tmpCerradaPor);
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
