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
public final class PuntoDao_Impl implements PuntoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Punto> __insertionAdapterOfPunto;

  public PuntoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPunto = new EntityInsertionAdapter<Punto>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `puntos` (`codigo`,`granja`,`galpon`,`tipo`,`ubicacion`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Punto entity) {
        statement.bindString(1, entity.getCodigo());
        statement.bindString(2, entity.getGranja());
        statement.bindString(3, entity.getGalpon());
        statement.bindString(4, entity.getTipo());
        statement.bindString(5, entity.getUbicacion());
      }
    };
  }

  @Override
  public Object insertarTodos(final List<Punto> lista,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPunto.insert(lista);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Punto>> observarTodos() {
    final String _sql = "SELECT * FROM puntos ORDER BY granja, codigo";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"puntos"}, new Callable<List<Punto>>() {
      @Override
      @NonNull
      public List<Punto> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCodigo = CursorUtil.getColumnIndexOrThrow(_cursor, "codigo");
          final int _cursorIndexOfGranja = CursorUtil.getColumnIndexOrThrow(_cursor, "granja");
          final int _cursorIndexOfGalpon = CursorUtil.getColumnIndexOrThrow(_cursor, "galpon");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfUbicacion = CursorUtil.getColumnIndexOrThrow(_cursor, "ubicacion");
          final List<Punto> _result = new ArrayList<Punto>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Punto _item;
            final String _tmpCodigo;
            _tmpCodigo = _cursor.getString(_cursorIndexOfCodigo);
            final String _tmpGranja;
            _tmpGranja = _cursor.getString(_cursorIndexOfGranja);
            final String _tmpGalpon;
            _tmpGalpon = _cursor.getString(_cursorIndexOfGalpon);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpUbicacion;
            _tmpUbicacion = _cursor.getString(_cursorIndexOfUbicacion);
            _item = new Punto(_tmpCodigo,_tmpGranja,_tmpGalpon,_tmpTipo,_tmpUbicacion);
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
  public Object contar(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM puntos";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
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
