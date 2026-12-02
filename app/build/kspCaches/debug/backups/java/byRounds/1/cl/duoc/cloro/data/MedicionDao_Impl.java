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
import java.lang.Double;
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
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MedicionDao_Impl implements MedicionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Medicion> __insertionAdapterOfMedicion;

  private final EntityDeletionOrUpdateAdapter<Medicion> __updateAdapterOfMedicion;

  public MedicionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMedicion = new EntityInsertionAdapter<Medicion>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `mediciones` (`id`,`codigoPunto`,`ppm`,`fecha`,`estado`,`origen`,`sincronizada`,`lat`,`lon`,`autor`,`nota`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Medicion entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCodigoPunto());
        statement.bindDouble(3, entity.getPpm());
        statement.bindLong(4, entity.getFecha());
        statement.bindString(5, entity.getEstado());
        statement.bindString(6, entity.getOrigen());
        final int _tmp = entity.getSincronizada() ? 1 : 0;
        statement.bindLong(7, _tmp);
        if (entity.getLat() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getLat());
        }
        if (entity.getLon() == null) {
          statement.bindNull(9);
        } else {
          statement.bindDouble(9, entity.getLon());
        }
        statement.bindString(10, entity.getAutor());
        statement.bindString(11, entity.getNota());
      }
    };
    this.__updateAdapterOfMedicion = new EntityDeletionOrUpdateAdapter<Medicion>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `mediciones` SET `id` = ?,`codigoPunto` = ?,`ppm` = ?,`fecha` = ?,`estado` = ?,`origen` = ?,`sincronizada` = ?,`lat` = ?,`lon` = ?,`autor` = ?,`nota` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Medicion entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCodigoPunto());
        statement.bindDouble(3, entity.getPpm());
        statement.bindLong(4, entity.getFecha());
        statement.bindString(5, entity.getEstado());
        statement.bindString(6, entity.getOrigen());
        final int _tmp = entity.getSincronizada() ? 1 : 0;
        statement.bindLong(7, _tmp);
        if (entity.getLat() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getLat());
        }
        if (entity.getLon() == null) {
          statement.bindNull(9);
        } else {
          statement.bindDouble(9, entity.getLon());
        }
        statement.bindString(10, entity.getAutor());
        statement.bindString(11, entity.getNota());
        statement.bindLong(12, entity.getId());
      }
    };
  }

  @Override
  public Object insertar(final Medicion m, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMedicion.insertAndReturnId(m);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertarTodas(final List<Medicion> lista,
      final Continuation<? super List<Long>> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<List<Long>>() {
      @Override
      @NonNull
      public List<Long> call() throws Exception {
        __db.beginTransaction();
        try {
          final List<Long> _result = __insertionAdapterOfMedicion.insertAndReturnIdsList(lista);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object actualizar(final Medicion m, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMedicion.handle(m);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Medicion>> observarUltimas() {
    final String _sql = "SELECT * FROM mediciones WHERE id IN (SELECT MAX(id) FROM mediciones GROUP BY codigoPunto)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"mediciones"}, new Callable<List<Medicion>>() {
      @Override
      @NonNull
      public List<Medicion> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfOrigen = CursorUtil.getColumnIndexOrThrow(_cursor, "origen");
          final int _cursorIndexOfSincronizada = CursorUtil.getColumnIndexOrThrow(_cursor, "sincronizada");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLon = CursorUtil.getColumnIndexOrThrow(_cursor, "lon");
          final int _cursorIndexOfAutor = CursorUtil.getColumnIndexOrThrow(_cursor, "autor");
          final int _cursorIndexOfNota = CursorUtil.getColumnIndexOrThrow(_cursor, "nota");
          final List<Medicion> _result = new ArrayList<Medicion>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medicion _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final String _tmpOrigen;
            _tmpOrigen = _cursor.getString(_cursorIndexOfOrigen);
            final boolean _tmpSincronizada;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSincronizada);
            _tmpSincronizada = _tmp != 0;
            final Double _tmpLat;
            if (_cursor.isNull(_cursorIndexOfLat)) {
              _tmpLat = null;
            } else {
              _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            }
            final Double _tmpLon;
            if (_cursor.isNull(_cursorIndexOfLon)) {
              _tmpLon = null;
            } else {
              _tmpLon = _cursor.getDouble(_cursorIndexOfLon);
            }
            final String _tmpAutor;
            _tmpAutor = _cursor.getString(_cursorIndexOfAutor);
            final String _tmpNota;
            _tmpNota = _cursor.getString(_cursorIndexOfNota);
            _item = new Medicion(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpFecha,_tmpEstado,_tmpOrigen,_tmpSincronizada,_tmpLat,_tmpLon,_tmpAutor,_tmpNota);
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
  public Flow<List<Medicion>> observarDesde(final String codigo, final long desde) {
    final String _sql = "SELECT * FROM mediciones WHERE codigoPunto = ? AND fecha >= ? ORDER BY fecha ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, codigo);
    _argIndex = 2;
    _statement.bindLong(_argIndex, desde);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"mediciones"}, new Callable<List<Medicion>>() {
      @Override
      @NonNull
      public List<Medicion> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfOrigen = CursorUtil.getColumnIndexOrThrow(_cursor, "origen");
          final int _cursorIndexOfSincronizada = CursorUtil.getColumnIndexOrThrow(_cursor, "sincronizada");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLon = CursorUtil.getColumnIndexOrThrow(_cursor, "lon");
          final int _cursorIndexOfAutor = CursorUtil.getColumnIndexOrThrow(_cursor, "autor");
          final int _cursorIndexOfNota = CursorUtil.getColumnIndexOrThrow(_cursor, "nota");
          final List<Medicion> _result = new ArrayList<Medicion>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medicion _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final String _tmpOrigen;
            _tmpOrigen = _cursor.getString(_cursorIndexOfOrigen);
            final boolean _tmpSincronizada;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSincronizada);
            _tmpSincronizada = _tmp != 0;
            final Double _tmpLat;
            if (_cursor.isNull(_cursorIndexOfLat)) {
              _tmpLat = null;
            } else {
              _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            }
            final Double _tmpLon;
            if (_cursor.isNull(_cursorIndexOfLon)) {
              _tmpLon = null;
            } else {
              _tmpLon = _cursor.getDouble(_cursorIndexOfLon);
            }
            final String _tmpAutor;
            _tmpAutor = _cursor.getString(_cursorIndexOfAutor);
            final String _tmpNota;
            _tmpNota = _cursor.getString(_cursorIndexOfNota);
            _item = new Medicion(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpFecha,_tmpEstado,_tmpOrigen,_tmpSincronizada,_tmpLat,_tmpLon,_tmpAutor,_tmpNota);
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
  public Object pendientes(final Continuation<? super List<Medicion>> $completion) {
    final String _sql = "SELECT * FROM mediciones WHERE sincronizada = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Medicion>>() {
      @Override
      @NonNull
      public List<Medicion> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfOrigen = CursorUtil.getColumnIndexOrThrow(_cursor, "origen");
          final int _cursorIndexOfSincronizada = CursorUtil.getColumnIndexOrThrow(_cursor, "sincronizada");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLon = CursorUtil.getColumnIndexOrThrow(_cursor, "lon");
          final int _cursorIndexOfAutor = CursorUtil.getColumnIndexOrThrow(_cursor, "autor");
          final int _cursorIndexOfNota = CursorUtil.getColumnIndexOrThrow(_cursor, "nota");
          final List<Medicion> _result = new ArrayList<Medicion>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medicion _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final String _tmpOrigen;
            _tmpOrigen = _cursor.getString(_cursorIndexOfOrigen);
            final boolean _tmpSincronizada;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSincronizada);
            _tmpSincronizada = _tmp != 0;
            final Double _tmpLat;
            if (_cursor.isNull(_cursorIndexOfLat)) {
              _tmpLat = null;
            } else {
              _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            }
            final Double _tmpLon;
            if (_cursor.isNull(_cursorIndexOfLon)) {
              _tmpLon = null;
            } else {
              _tmpLon = _cursor.getDouble(_cursorIndexOfLon);
            }
            final String _tmpAutor;
            _tmpAutor = _cursor.getString(_cursorIndexOfAutor);
            final String _tmpNota;
            _tmpNota = _cursor.getString(_cursorIndexOfNota);
            _item = new Medicion(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpFecha,_tmpEstado,_tmpOrigen,_tmpSincronizada,_tmpLat,_tmpLon,_tmpAutor,_tmpNota);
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

  @Override
  public Flow<Integer> observarCantidadPendientes() {
    final String _sql = "SELECT COUNT(*) FROM mediciones WHERE sincronizada = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"mediciones"}, new Callable<Integer>() {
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
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object ultimaDe(final String codigo, final Continuation<? super Medicion> $completion) {
    final String _sql = "SELECT * FROM mediciones WHERE codigoPunto = ? ORDER BY id DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, codigo);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Medicion>() {
      @Override
      @Nullable
      public Medicion call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCodigoPunto = CursorUtil.getColumnIndexOrThrow(_cursor, "codigoPunto");
          final int _cursorIndexOfPpm = CursorUtil.getColumnIndexOrThrow(_cursor, "ppm");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final int _cursorIndexOfOrigen = CursorUtil.getColumnIndexOrThrow(_cursor, "origen");
          final int _cursorIndexOfSincronizada = CursorUtil.getColumnIndexOrThrow(_cursor, "sincronizada");
          final int _cursorIndexOfLat = CursorUtil.getColumnIndexOrThrow(_cursor, "lat");
          final int _cursorIndexOfLon = CursorUtil.getColumnIndexOrThrow(_cursor, "lon");
          final int _cursorIndexOfAutor = CursorUtil.getColumnIndexOrThrow(_cursor, "autor");
          final int _cursorIndexOfNota = CursorUtil.getColumnIndexOrThrow(_cursor, "nota");
          final Medicion _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPpm;
            _tmpPpm = _cursor.getDouble(_cursorIndexOfPpm);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpEstado;
            _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
            final String _tmpOrigen;
            _tmpOrigen = _cursor.getString(_cursorIndexOfOrigen);
            final boolean _tmpSincronizada;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSincronizada);
            _tmpSincronizada = _tmp != 0;
            final Double _tmpLat;
            if (_cursor.isNull(_cursorIndexOfLat)) {
              _tmpLat = null;
            } else {
              _tmpLat = _cursor.getDouble(_cursorIndexOfLat);
            }
            final Double _tmpLon;
            if (_cursor.isNull(_cursorIndexOfLon)) {
              _tmpLon = null;
            } else {
              _tmpLon = _cursor.getDouble(_cursorIndexOfLon);
            }
            final String _tmpAutor;
            _tmpAutor = _cursor.getString(_cursorIndexOfAutor);
            final String _tmpNota;
            _tmpNota = _cursor.getString(_cursorIndexOfNota);
            _result = new Medicion(_tmpId,_tmpCodigoPunto,_tmpPpm,_tmpFecha,_tmpEstado,_tmpOrigen,_tmpSincronizada,_tmpLat,_tmpLon,_tmpAutor,_tmpNota);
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
  public Flow<List<Estadistica>> observarEstadisticas(final long desde) {
    final String _sql = "SELECT codigoPunto, AVG(ppm) AS promedio, MAX(ppm) AS maximo, MIN(ppm) AS minimo, COUNT(*) AS total FROM mediciones WHERE fecha >= ? GROUP BY codigoPunto";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, desde);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"mediciones"}, new Callable<List<Estadistica>>() {
      @Override
      @NonNull
      public List<Estadistica> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCodigoPunto = 0;
          final int _cursorIndexOfPromedio = 1;
          final int _cursorIndexOfMaximo = 2;
          final int _cursorIndexOfMinimo = 3;
          final int _cursorIndexOfTotal = 4;
          final List<Estadistica> _result = new ArrayList<Estadistica>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Estadistica _item;
            final String _tmpCodigoPunto;
            _tmpCodigoPunto = _cursor.getString(_cursorIndexOfCodigoPunto);
            final double _tmpPromedio;
            _tmpPromedio = _cursor.getDouble(_cursorIndexOfPromedio);
            final double _tmpMaximo;
            _tmpMaximo = _cursor.getDouble(_cursorIndexOfMaximo);
            final double _tmpMinimo;
            _tmpMinimo = _cursor.getDouble(_cursorIndexOfMinimo);
            final int _tmpTotal;
            _tmpTotal = _cursor.getInt(_cursorIndexOfTotal);
            _item = new Estadistica(_tmpCodigoPunto,_tmpPromedio,_tmpMaximo,_tmpMinimo,_tmpTotal);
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
