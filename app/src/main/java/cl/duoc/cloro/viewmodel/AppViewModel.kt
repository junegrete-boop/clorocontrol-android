package cl.duoc.cloro.viewmodel

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.random.Random

enum class Periodo(val texto: String, val millis: Long) {
    H24("24 horas", 24 * 3_600_000L),
    D7("7 días", 7 * 86_400_000L),
    D30("30 días", 30 * 86_400_000L)
}

/** Un punto junto con su última medición (lo que muestra cada tarjeta del panel). */
data class PuntoConMedicion(val punto: Punto, val ultima: Medicion?)

/**
 * El ViewModel guarda el ESTADO de la app: usuario, puntos, alertas, conexión...
 * Las pantallas solo lo miran y se redibujan solas cuando algo cambia.
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.obtener(app)
    private val prefs = app.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    // ---------- Variables de estado (MutableStateFlow = variable que avisa cuando cambia) ----------
    private val _internet = MutableStateFlow(true)        // botón de la nube: internet simulado
    val internet = _internet.asStateFlow()

    private val _listo = MutableStateFlow(false)          // true cuando ya están los datos iniciales
    val listo = _listo.asStateFlow()

    private val _actualizando = MutableStateFlow(false)
    val actualizando = _actualizando.asStateFlow()

    // Al abrir la app, recupera el correo guardado (si ya había iniciado sesión)
    private val _usuario = MutableStateFlow(prefs.getString("correo", null)?.let { DatosDemo.buscarUsuario(it) })
    val usuario = _usuario.asStateFlow()

    // Mensaje que se muestra abajo en la pantalla (Snackbar)
    var mensaje by mutableStateOf<String?>(null)
        private set
    private fun avisar(texto: String) { mensaje = texto }
    fun mensajeMostrado() { mensaje = null }

    private val api = ApiSimulada { _internet.value }

    // ---------- Datos que vienen de la base de datos ----------
    // combine = junta 3 fuentes: puntos + últimas mediciones + usuario.
    // Cada usuario solo ve los puntos de SUS granjas.
    val puntos: StateFlow<List<PuntoConMedicion>> = combine(
        db.puntos().observarTodos(), db.mediciones().observarUltimas(), _usuario
    ) { puntos, ultimas, usuario ->
        val ultimaDe = ultimas.associateBy { it.codigoPunto }
        puntos
            .filter { usuario != null && it.granja in usuario.granjas }
            .map { PuntoConMedicion(it, ultimaDe[it.codigo]) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Alertas: solo las de los puntos que el usuario puede ver
    val alertas: StateFlow<List<Alerta>> = combine(db.alertas().observarTodas(), puntos) { alertas, puntos ->
        val codigos = puntos.map { it.punto.codigo }
        alertas.filter { it.codigoPunto in codigos }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val pendientes: StateFlow<Int> =
        db.mediciones().observarCantidadPendientes().stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    init {
        viewModelScope.launch {
            cargarDatosIniciales()
            _listo.value = true
            while (true) {                                // cada 20 segundos pide datos nuevos
                if (_usuario.value != null) actualizar(false)
                delay(20_000L)
            }
        }
    }

    // ---------- Sesión ----------
    /** Devuelve un mensaje de error, o null si el login fue correcto. */
    fun iniciarSesion(correo: String, clave: String): String? {
        val u = DatosDemo.buscarUsuario(correo)
        if (u == null || u.clave != clave) return "Correo o contraseña incorrectos"
        prefs.edit().putString("correo", u.correo).apply()   // recordar la sesión
        _usuario.value = u
        return null
    }

    fun cerrarSesion() {
        prefs.edit().remove("correo").apply()
        _usuario.value = null
    }

    // ---------- Datos iniciales (solo la primera vez que se abre la app) ----------
    private suspend fun cargarDatosIniciales() {
        if (db.puntos().contar() > 0) return
        db.puntos().insertarTodos(DatosDemo.puntos)

        val ahora = System.currentTimeMillis()
        val unaHora = 3_600_000L
        for (punto in DatosDemo.puntos) {
            // 30 días de historial inventado: 1 medición por hora
            val lista = ArrayList<Medicion>()
            for (h in 30 * 24 downTo 1) {
                var ppm = 4.0 + (Random.nextDouble() - 0.5) * 1.6
                if (Random.nextDouble() < 0.01) ppm = if (Random.nextBoolean()) 1.5 else 6.5
                ppm = Reglas.redondear(ppm)
                lista.add(Medicion(
                    codigoPunto = punto.codigo, ppm = ppm, fecha = ahora - h * unaHora,
                    estado = Reglas.clasificar(ppm).name, origen = "API"
                ))
            }
            db.mediciones().insertarTodas(lista)

            // Por cada medición crítica del pasado dejamos una alerta ya cerrada (para el historial)
            for (m in lista.filter { it.estado == Reglas.Estado.CRITICO.name }) {
                val alertaId = db.alertas().insertar(Alerta(
                    codigoPunto = m.codigoPunto, ppm = m.ppm, desviacion = Reglas.tipoDesviacion(m.ppm),
                    gravedad = m.estado, fecha = m.fecha, estado = "CERRADA",
                    fechaCierre = m.fecha + 2 * unaHora, cerradaPor = "Carla Rojas"
                ))
                db.acciones().insertar(Accion(
                    alertaId = alertaId, codigoPunto = m.codigoPunto,
                    descripcion = "Ajuste de dosificación y verificación en terreno",
                    responsable = "Pedro Soto", fecha = m.fecha + unaHora
                ))
            }
        }
    }

    // ---------- Guardar una medición y crear alerta si está fuera de rango ----------
    private suspend fun guardarMedicion(m: Medicion): Alerta? {
        db.mediciones().insertar(m)
        if (m.estado == Reglas.Estado.NORMAL.name) return null       // normal: nada más que hacer

        val tipo = Reglas.tipoDesviacion(m.ppm)
        if (db.alertas().abiertaDe(m.codigoPunto, tipo) != null) return null   // ya hay una alerta abierta

        val alerta = Alerta(codigoPunto = m.codigoPunto, ppm = m.ppm, desviacion = tipo, gravedad = m.estado, fecha = m.fecha)
        return alerta.copy(id = db.alertas().insertar(alerta))
    }

    // ---------- Pedir datos a la API ----------
    private suspend fun actualizar(manual: Boolean) {
        if (!_listo.value || _actualizando.value) return
        _actualizando.value = true
        try {
            val nuevas = ArrayList<Alerta>()
            for (l in api.obtenerLecturas()) {            // si no hay internet, salta al catch
                val medicion = Medicion(
                    codigoPunto = l.codigoPunto, ppm = l.ppm, fecha = l.fecha,
                    estado = Reglas.clasificar(l.ppm).name, origen = "API"
                )
                guardarMedicion(medicion)?.let { nuevas.add(it) }
            }
            notificar(nuevas)

            // Si había mediciones guardadas sin conexión, ahora se "sincronizan"
            val pend = db.mediciones().pendientes()
            pend.forEach { db.mediciones().actualizar(it.copy(sincronizada = true)) }
            if (pend.isNotEmpty()) avisar("Se sincronizaron ${pend.size} mediciones pendientes")
            else if (manual) avisar("Datos actualizados")
        } catch (e: IOException) {
            if (manual) avisar("Sin conexión: se muestran los últimos datos guardados")
        } finally {
            _actualizando.value = false
        }
    }

    fun actualizarAhora() { viewModelScope.launch { actualizar(true) } }

    fun alternarInternet() {
        _internet.value = !_internet.value
        if (_internet.value) actualizarAhora() else avisar("Modo sin conexión activado (simulado)")
    }

    // Notificación del teléfono por cada alerta nueva
    private fun notificar(lista: List<Alerta>) {
        val visibles = puntos.value.map { it.punto.codigo }
        for (a in lista.filter { it.codigoPunto in visibles }) {
            val critica = a.gravedad == Reglas.Estado.CRITICO.name
            NotificationHelper.notifyAlert(
                getApplication(), a.id.toInt(),
                (if (critica) "Alerta crítica: " else "Advertencia: ") + a.codigoPunto,
                "${nombreDesviacion(a.desviacion)} (${fmtPpm(a.ppm)})"
            )
        }
    }

    // ---------- Consultas para las pantallas ----------
    fun mediciones(codigo: String, periodo: Periodo) =
        db.mediciones().observarDesde(codigo, System.currentTimeMillis() - periodo.millis)

    fun estadisticas(periodo: Periodo) =
        db.mediciones().observarEstadisticas(System.currentTimeMillis() - periodo.millis)

    fun alerta(id: Long) = db.alertas().observar(id)
    fun acciones(alertaId: Long) = db.acciones().observarDe(alertaId)

    // ---------- Acciones del usuario ----------
    fun registrarMedicion(codigo: String, ppm: Double, nota: String, lat: Double?, lon: Double?, alTerminar: () -> Unit) {
        val u = _usuario.value ?: return
        viewModelScope.launch {
            val conInternet = _internet.value
            val valor = Reglas.redondear(ppm)
            val alerta = guardarMedicion(Medicion(
                codigoPunto = codigo, ppm = valor, fecha = System.currentTimeMillis(),
                estado = Reglas.clasificar(valor).name, origen = "MANUAL",
                sincronizada = conInternet, lat = lat, lon = lon, autor = u.nombre, nota = nota
            ))
            notificar(listOfNotNull(alerta))
            avisar(if (conInternet) "Medición registrada" else "Medición guardada en el teléfono · pendiente de sincronizar")
            alTerminar()
        }
    }

    fun registrarAccion(alertaId: Long, codigo: String, descripcion: String, responsable: String, alTerminar: () -> Unit) {
        viewModelScope.launch {
            db.acciones().insertar(Accion(
                alertaId = alertaId, codigoPunto = codigo, descripcion = descripcion,
                responsable = responsable, fecha = System.currentTimeMillis()
            ))
            // Con la primera acción, la alerta pasa de ABIERTA a EN_GESTION
            db.alertas().obtener(alertaId)?.let {
                if (it.estado == "ABIERTA") db.alertas().actualizar(it.copy(estado = "EN_GESTION"))
            }
            avisar("Acción correctiva registrada")
            alTerminar()
        }
    }

    fun cerrarAlerta(alertaId: Long) {
        val u = _usuario.value ?: return
        if (u.rol != Rol.SUPERVISOR) { avisar("Solo un supervisor puede cerrar alertas"); return }
        viewModelScope.launch {
            val alerta = db.alertas().obtener(alertaId) ?: return@launch
            if (db.acciones().contar(alertaId) == 0) {
                avisar("Registra al menos una acción correctiva antes de cerrar.")
                return@launch
            }
            val ultima = db.mediciones().ultimaDe(alerta.codigoPunto)
            if (ultima == null || ultima.estado != Reglas.Estado.NORMAL.name) {
                avisar("Se requiere una medición normal (3,00–5,00 ppm) para cerrar.")
                return@launch
            }
            db.alertas().actualizar(alerta.copy(estado = "CERRADA", fechaCierre = System.currentTimeMillis(), cerradaPor = u.nombre))
            avisar("Alerta cerrada correctamente")
        }
    }
}
