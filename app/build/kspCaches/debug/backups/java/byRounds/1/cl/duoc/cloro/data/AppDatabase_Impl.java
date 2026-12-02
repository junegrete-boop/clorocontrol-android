package cl.duoc.cloro.data;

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
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile PuntoDao _puntoDao;

  private volatile MedicionDao _medicionDao;

  private volatile AlertaDao _alertaDao;

  private volatile AccionDao _accionDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `puntos` (`codigo` TEXT NOT NULL, `granja` TEXT NOT NULL, `galpon` TEXT NOT NULL, `tipo` TEXT NOT NULL, `ubicacion` TEXT NOT NULL, PRIMARY KEY(`codigo`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `mediciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `codigoPunto` TEXT NOT NULL, `ppm` REAL NOT NULL, `fecha` INTEGER NOT NULL, `estado` TEXT NOT NULL, `origen` TEXT NOT NULL, `sincronizada` INTEGER NOT NULL, `lat` REAL, `lon` REAL, `autor` TEXT NOT NULL, `nota` TEXT NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_mediciones_codigoPunto` ON `mediciones` (`codigoPunto`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `alertas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `codigoPunto` TEXT NOT NULL, `ppm` REAL NOT NULL, `desviacion` TEXT NOT NULL, `gravedad` TEXT NOT NULL, `fecha` INTEGER NOT NULL, `estado` TEXT NOT NULL, `fechaCierre` INTEGER, `cerradaPor` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `acciones` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `alertaId` INTEGER NOT NULL, `codigoPunto` TEXT NOT NULL, `descripcion` TEXT NOT NULL, `responsable` TEXT NOT NULL, `fecha` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '468a0fb64ce90b8eeaf1c67c188b0a99')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `puntos`");
        db.execSQL("DROP TABLE IF EXISTS `mediciones`");
        db.execSQL("DROP TABLE IF EXISTS `alertas`");
        db.execSQL("DROP TABLE IF EXISTS `acciones`");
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
        final HashMap<String, TableInfo.Column> _columnsPuntos = new HashMap<String, TableInfo.Column>(5);
        _columnsPuntos.put("codigo", new TableInfo.Column("codigo", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPuntos.put("granja", new TableInfo.Column("granja", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPuntos.put("galpon", new TableInfo.Column("galpon", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPuntos.put("tipo", new TableInfo.Column("tipo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPuntos.put("ubicacion", new TableInfo.Column("ubicacion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPuntos = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPuntos = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPuntos = new TableInfo("puntos", _columnsPuntos, _foreignKeysPuntos, _indicesPuntos);
        final TableInfo _existingPuntos = TableInfo.read(db, "puntos");
        if (!_infoPuntos.equals(_existingPuntos)) {
          return new RoomOpenHelper.ValidationResult(false, "puntos(cl.duoc.cloro.data.Punto).\n"
                  + " Expected:\n" + _infoPuntos + "\n"
                  + " Found:\n" + _existingPuntos);
        }
        final HashMap<String, TableInfo.Column> _columnsMediciones = new HashMap<String, TableInfo.Column>(11);
        _columnsMediciones.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("codigoPunto", new TableInfo.Column("codigoPunto", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("ppm", new TableInfo.Column("ppm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("fecha", new TableInfo.Column("fecha", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("estado", new TableInfo.Column("estado", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("origen", new TableInfo.Column("origen", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("sincronizada", new TableInfo.Column("sincronizada", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("lat", new TableInfo.Column("lat", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("lon", new TableInfo.Column("lon", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("autor", new TableInfo.Column("autor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMediciones.put("nota", new TableInfo.Column("nota", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMediciones = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMediciones = new HashSet<TableInfo.Index>(1);
        _indicesMediciones.add(new TableInfo.Index("index_mediciones_codigoPunto", false, Arrays.asList("codigoPunto"), Arrays.asList("ASC")));
        final TableInfo _infoMediciones = new TableInfo("mediciones", _columnsMediciones, _foreignKeysMediciones, _indicesMediciones);
        final TableInfo _existingMediciones = TableInfo.read(db, "mediciones");
        if (!_infoMediciones.equals(_existingMediciones)) {
          return new RoomOpenHelper.ValidationResult(false, "mediciones(cl.duoc.cloro.data.Medicion).\n"
                  + " Expected:\n" + _infoMediciones + "\n"
                  + " Found:\n" + _existingMediciones);
        }
        final HashMap<String, TableInfo.Column> _columnsAlertas = new HashMap<String, TableInfo.Column>(9);
        _columnsAlertas.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("codigoPunto", new TableInfo.Column("codigoPunto", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("ppm", new TableInfo.Column("ppm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("desviacion", new TableInfo.Column("desviacion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("gravedad", new TableInfo.Column("gravedad", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("fecha", new TableInfo.Column("fecha", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("estado", new TableInfo.Column("estado", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("fechaCierre", new TableInfo.Column("fechaCierre", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAlertas.put("cerradaPor", new TableInfo.Column("cerradaPor", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAlertas = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAlertas = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAlertas = new TableInfo("alertas", _columnsAlertas, _foreignKeysAlertas, _indicesAlertas);
        final TableInfo _existingAlertas = TableInfo.read(db, "alertas");
        if (!_infoAlertas.equals(_existingAlertas)) {
          return new RoomOpenHelper.ValidationResult(false, "alertas(cl.duoc.cloro.data.Alerta).\n"
                  + " Expected:\n" + _infoAlertas + "\n"
                  + " Found:\n" + _existingAlertas);
        }
        final HashMap<String, TableInfo.Column> _columnsAcciones = new HashMap<String, TableInfo.Column>(6);
        _columnsAcciones.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcciones.put("alertaId", new TableInfo.Column("alertaId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcciones.put("codigoPunto", new TableInfo.Column("codigoPunto", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcciones.put("descripcion", new TableInfo.Column("descripcion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcciones.put("responsable", new TableInfo.Column("responsable", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAcciones.put("fecha", new TableInfo.Column("fecha", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAcciones = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAcciones = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAcciones = new TableInfo("acciones", _columnsAcciones, _foreignKeysAcciones, _indicesAcciones);
        final TableInfo _existingAcciones = TableInfo.read(db, "acciones");
        if (!_infoAcciones.equals(_existingAcciones)) {
          return new RoomOpenHelper.ValidationResult(false, "acciones(cl.duoc.cloro.data.Accion).\n"
                  + " Expected:\n" + _infoAcciones + "\n"
                  + " Found:\n" + _existingAcciones);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "468a0fb64ce90b8eeaf1c67c188b0a99", "f5e3a790c84681c9d37241bd864103d3");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "puntos","mediciones","alertas","acciones");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `puntos`");
      _db.execSQL("DELETE FROM `mediciones`");
      _db.execSQL("DELETE FROM `alertas`");
      _db.execSQL("DELETE FROM `acciones`");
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
    _typeConvertersMap.put(PuntoDao.class, PuntoDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicionDao.class, MedicionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AlertaDao.class, AlertaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AccionDao.class, AccionDao_Impl.getRequiredConverters());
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
  public PuntoDao puntos() {
    if (_puntoDao != null) {
      return _puntoDao;
    } else {
      synchronized(this) {
        if(_puntoDao == null) {
          _puntoDao = new PuntoDao_Impl(this);
        }
        return _puntoDao;
      }
    }
  }

  @Override
  public MedicionDao mediciones() {
    if (_medicionDao != null) {
      return _medicionDao;
    } else {
      synchronized(this) {
        if(_medicionDao == null) {
          _medicionDao = new MedicionDao_Impl(this);
        }
        return _medicionDao;
      }
    }
  }

  @Override
  public AlertaDao alertas() {
    if (_alertaDao != null) {
      return _alertaDao;
    } else {
      synchronized(this) {
        if(_alertaDao == null) {
          _alertaDao = new AlertaDao_Impl(this);
        }
        return _alertaDao;
      }
    }
  }

  @Override
  public AccionDao acciones() {
    if (_accionDao != null) {
      return _accionDao;
    } else {
      synchronized(this) {
        if(_accionDao == null) {
          _accionDao = new AccionDao_Impl(this);
        }
        return _accionDao;
      }
    }
  }
}
