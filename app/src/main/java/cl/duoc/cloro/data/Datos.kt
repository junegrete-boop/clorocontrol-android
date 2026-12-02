package cl.duoc.cloro.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// =====================================================================
//  TABLAS DE LA BASE DE DATOS (Room). Cada "data class" = una tabla.
// =====================================================================

@Entity(tableName = "puntos")
data class Punto(
    @PrimaryKey val codigo: String,
    val granja: String,
    val galpon: String,
    val tipo: String,
    val ubicacion: String
)

@Entity(tableName = "mediciones", indices = [Index("codigoPunto")])
data class Medicion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigoPunto: String,
    val ppm: Double,
    val fecha: Long,
    val estado: String,                // NORMAL | ADVERTENCIA | CRITICO
    val origen: String,                // API | MANUAL
    val sincronizada: Boolean = true,  // false = guardada sin conexión
    val lat: Double? = null,
    val lon: Double? = null,
    val autor: String = "API",
    val nota: String = ""
)

@Entity(tableName = "alertas")
data class Alerta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigoPunto: String,
    val ppm: Double,
    val desviacion: String,            // INSUFICIENTE | EXCESIVO
    val gravedad: String,              // ADVERTENCIA | CRITICO
    val fecha: Long,
    val estado: String = "ABIERTA",    // ABIERTA | EN_GESTION | CERRADA
    val fechaCierre: Long? = null,
    val cerradaPor: String? = null
)

@Entity(tableName = "acciones")
data class Accion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alertaId: Long,
    val codigoPunto: String,
    val descripcion: String,
    val responsable: String,
    val fecha: Long
)

/** No es tabla: es el resultado de la consulta de estadísticas. */
data class Estadistica(
    val codigoPunto: String,
    val promedio: Double,
    val maximo: Double,
    val minimo: Double,
    val total: Int
)

// =====================================================================
//  CONSULTAS (DAO). Cada función = una consulta SQL.
//  "Flow" = la pantalla se actualiza sola cuando cambian los datos.
// =====================================================================

@Dao
interface PuntoDao {
    @Query("SELECT * FROM puntos ORDER BY granja, codigo")
    fun observarTodos(): Flow<List<Punto>>

    @Insert
    suspend fun insertarTodos(lista: List<Punto>)

    @Query("SELECT COUNT(*) FROM puntos")
    suspend fun contar(): Int
}

@Dao
interface MedicionDao {
    @Insert
    suspend fun insertar(m: Medicion): Long

    @Insert
    suspend fun insertarTodas(lista: List<Medicion>): List<Long>

    @Update
    suspend fun actualizar(m: Medicion)

    // La última medición de cada punto
    @Query("SELECT * FROM mediciones WHERE id IN (SELECT MAX(id) FROM mediciones GROUP BY codigoPunto)")
    fun observarUltimas(): Flow<List<Medicion>>

    // Historial de un punto desde cierta fecha
    @Query("SELECT * FROM mediciones WHERE codigoPunto = :codigo AND fecha >= :desde ORDER BY fecha ASC")
    fun observarDesde(codigo: String, desde: Long): Flow<List<Medicion>>

    @Query("SELECT * FROM mediciones WHERE sincronizada = 0")
    suspend fun pendientes(): List<Medicion>

    @Query("SELECT COUNT(*) FROM mediciones WHERE sincronizada = 0")
    fun observarCantidadPendientes(): Flow<Int>

    @Query("SELECT * FROM mediciones WHERE codigoPunto = :codigo ORDER BY id DESC LIMIT 1")
    suspend fun ultimaDe(codigo: String): Medicion?

    // Promedio, máximo y mínimo por punto
    @Query(
        "SELECT codigoPunto, AVG(ppm) AS promedio, MAX(ppm) AS maximo, MIN(ppm) AS minimo, COUNT(*) AS total " +
            "FROM mediciones WHERE fecha >= :desde GROUP BY codigoPunto"
    )
    fun observarEstadisticas(desde: Long): Flow<List<Estadistica>>
}

@Dao
interface AlertaDao {
    @Insert
    suspend fun insertar(a: Alerta): Long

    @Update
    suspend fun actualizar(a: Alerta)

    @Query("SELECT * FROM alertas ORDER BY fecha DESC")
    fun observarTodas(): Flow<List<Alerta>>

    @Query("SELECT * FROM alertas WHERE id = :id")
    fun observar(id: Long): Flow<Alerta?>

    @Query("SELECT * FROM alertas WHERE id = :id")
    suspend fun obtener(id: Long): Alerta?

    // ¿Ya hay una alerta abierta de este tipo en este punto?
    @Query("SELECT * FROM alertas WHERE codigoPunto = :codigo AND desviacion = :desviacion AND estado != 'CERRADA' LIMIT 1")
    suspend fun abiertaDe(codigo: String, desviacion: String): Alerta?
}

@Dao
interface AccionDao {
    @Insert
    suspend fun insertar(a: Accion): Long

    @Query("SELECT * FROM acciones WHERE alertaId = :alertaId ORDER BY fecha DESC")
    fun observarDe(alertaId: Long): Flow<List<Accion>>

    @Query("SELECT COUNT(*) FROM acciones WHERE alertaId = :alertaId")
    suspend fun contar(alertaId: Long): Int
}

// =====================================================================
//  LA BASE DE DATOS (junta tablas y consultas)
// =====================================================================

@Database(
    entities = [Punto::class, Medicion::class, Alerta::class, Accion::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun puntos(): PuntoDao
    abstract fun mediciones(): MedicionDao
    abstract fun alertas(): AlertaDao
    abstract fun acciones(): AccionDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null

        // Siempre devuelve la misma base de datos (solo se crea una vez)
        fun obtener(ctx: Context): AppDatabase = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(ctx.applicationContext, AppDatabase::class.java, "aquacloro.db")
                .build().also { instancia = it }
        }
    }
}

// =====================================================================
//  USUARIOS Y PUNTOS FICTICIOS
// =====================================================================

enum class Rol(val nombre: String) {
    OPERARIO("Operario"), SUPERVISOR("Supervisor"), JEFATURA("Jefatura")
}

data class Usuario(
    val correo: String,
    val clave: String,
    val nombre: String,
    val rol: Rol,
    val granjas: Set<String>   // granjas que puede ver
)

object DatosDemo {
    const val G1 = "Granja Tancor"
    const val G2 = "Granja Huechún"
    const val G3 = "Granja Los Lilenes"

    val usuarios = listOf(
        Usuario("operario@demo.cl", "operario123", "Pedro Soto", Rol.OPERARIO, setOf(G1)),
        Usuario("operario2@demo.cl", "operario123", "María Pérez", Rol.OPERARIO, setOf(G2, G3)),
        Usuario("supervisor@demo.cl", "super123", "Carla Rojas", Rol.SUPERVISOR, setOf(G1, G2)),
        Usuario("supervisor2@demo.cl", "super123", "Luis Díaz", Rol.SUPERVISOR, setOf(G3)),
        Usuario("jefatura@demo.cl", "jefe123", "Andrea Vidal", Rol.JEFATURA, setOf(G1, G2, G3))
    )

    fun buscarUsuario(correo: String): Usuario? =
        usuarios.firstOrNull { it.correo.equals(correo.trim(), ignoreCase = true) }

    // 3 granjas x 4 puntos = 12 puntos
    private val tipos = listOf("Tanque", "Línea de distribución", "Bebedero", "Bebedero")
    private val sectores = listOf("Norte", "Centro", "Sur", "Oriente")

    val puntos: List<Punto> = listOf(G1 to "TA", G2 to "HU", G3 to "LL").flatMap { (granja, prefijo) ->
        (1..4).map { i -> Punto("$prefijo-0$i", granja, "Galpón $i", tipos[i - 1], "Sector ${sectores[i - 1]}") }
    }
}
