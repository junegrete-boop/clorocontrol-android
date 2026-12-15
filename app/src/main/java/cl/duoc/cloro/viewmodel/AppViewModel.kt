package cl.duoc.cloro.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.cloro.data.*
import cl.duoc.cloro.data.remote.AlertaDto
import cl.duoc.cloro.data.remote.MedicionDto
import cl.duoc.cloro.data.remote.UsuarioDto
import cl.duoc.cloro.data.repository.CloroRepository
import cl.duoc.cloro.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDateTime
import kotlin.random.Random

enum class Periodo(val texto: String, val millis: Long) {
    H24("24 horas", 24 * 3_600_000L),
    D7("7 días", 7 * 86_400_000L),
    D30("30 días", 30 * 86_400_000L)
}

data class PuntoConMedicion(val punto: Punto, val ultima: Medicion?)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.obtener(app)
    private val prefs = app.getSharedPreferences("sesion", Context.MODE_PRIVATE)
    private val repoRemoto = CloroRepository()

    private val _internet = MutableStateFlow(true)
    val internet = _internet.asStateFlow()

    private val _listo = MutableStateFlow(false)
    val listo = _listo.asStateFlow()

    private val _actualizando = MutableStateFlow(false)
    val actualizando = _actualizando.asStateFlow()

    private val _usuario = MutableStateFlow(cargarSesionGuardada())
    val usuario = _usuario.asStateFlow()

    var mensaje by mutableStateOf<String?>(null)
        private set
    private fun avisar(texto: String) { mensaje = texto }
    fun mensajeMostrado() { mensaje = null }

    private val api = ApiSimulada { _internet.value }

    val puntos: StateFlow<List<PuntoConMedicion>> = combine(
        db.puntos().observarTodos(), db.mediciones().observarUltimas(), _usuario
    ) { puntos, ultimas, usuario ->
        val ultimaDe = ultimas.associateBy { it.codigoPunto }
        puntos
            .filter { usuario != null && it.granja in usuario.granjas }
            .map { PuntoConMedicion(it, ultimaDe[it.codigo]) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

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
            while (true) {
                if (_usuario.value != null) actualizar(false)
                delay(20_000L)
            }
        }
    }

    private fun cargarSesionGuardada(): Usuario? {
        val correo = prefs.getString("correo", null) ?: return null
        val nombre = prefs.getString("nombre", null)
        val rolStr = prefs.getString("rol", null)
        val id = prefs.getLong("remotoId", -1L).takeIf { it > 0 }
        if (nombre != null && rolStr != null) {
            val rol = rolDesdeTexto(rolStr)
            val granjas = DatosDemo.buscarUsuario(correo)?.granjas ?: DatosDemo.todasLasGranjas
            return Usuario(correo, "", nombre, rol, granjas, id)
        }
        return DatosDemo.buscarUsuario(correo)
    }

    private fun guardarSesionLocal(u: Usuario) {
        prefs.edit()
            .putString("correo", u.correo)
            .putString("nombre", u.nombre)
            .putString("rol", u.rol.name)
            .putLong("remotoId", u.remotoId ?: -1L)
            .apply()
        _usuario.value = u
    }

    fun iniciarSesion(correo: String, clave: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val remoto = repoRemoto.login(correo.trim(), clave)
                if (remoto != null) {
                    val rol = rolDesdeTexto(remoto.rol)
                    val granjas = DatosDemo.buscarUsuario(remoto.correo)?.granjas ?: DatosDemo.todasLasGranjas
                    guardarSesionLocal(Usuario(remoto.correo, clave, remoto.nombre, rol, granjas, remoto.id))
                    onResultado(null)
                    return@launch
                }
            } catch (_: Exception) { }

            val u = DatosDemo.buscarUsuario(correo)
            if (u == null || u.clave != clave) {
                onResultado("Correo o contraseña incorrectos")
            } else {
                guardarSesionLocal(u)
                onResultado(null)
            }
        }
    }

    fun registrarNuevoUsuario(
        nombre: String,
        correo: String,
        clave: String,
        rol: Rol,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val creado = repoRemoto.registrarUsuario(
                    UsuarioDto(nombre = nombre.trim(), correo = correo.trim(), password = clave, rol = rol.name)
                )
                if (creado != null) {
                    val nuevo = Usuario(creado.correo, clave, creado.nombre, rol, DatosDemo.todasLasGranjas, creado.id)
                    DatosDemo.usuarios.removeAll { it.correo.equals(nuevo.correo, ignoreCase = true) }
                    DatosDemo.usuarios.add(nuevo)
                    avisar("Usuario registrado en MySQL correctamente")
                    onResultado(null)
                } else {
                    onResultado("El correo ya se encuentra registrado")
                }
            } catch (_: Exception) {
                if (DatosDemo.buscarUsuario(correo) != null) {
                    onResultado("El correo ya se encuentra registrado")
                } else {
                    DatosDemo.usuarios.add(Usuario(correo.trim(), clave, nombre.trim(), rol, DatosDemo.todasLasGranjas))
                    avisar("Usuario registrado localmente")
                    onResultado(null)
                }
            }
        }
    }

    fun recuperarClave(correo: String, nuevaClave: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val ok = repoRemoto.recuperarPassword(correo.trim(), nuevaClave)
                if (ok) {
                    val idx = DatosDemo.usuarios.indexOfFirst { it.correo.equals(correo.trim(), ignoreCase = true) }
                    if (idx >= 0) DatosDemo.usuarios[idx] = DatosDemo.usuarios[idx].copy(clave = nuevaClave)
                    avisar("Contraseña actualizada en el servidor")
                    onResultado(null)
                } else {
                    onResultado("No existe una cuenta con ese correo")
                }
            } catch (_: Exception) {
                val idx = DatosDemo.usuarios.indexOfFirst { it.correo.equals(correo.trim(), ignoreCase = true) }
                if (idx >= 0) {
                    DatosDemo.usuarios[idx] = DatosDemo.usuarios[idx].copy(clave = nuevaClave)
                    avisar("Contraseña actualizada localmente")
                    onResultado(null)
                } else {
                    onResultado("No existe una cuenta con ese correo")
                }
            }
        }
    }

    fun actualizarPerfil(nombre: String, correo: String, nuevaClave: String, onResultado: (String?) -> Unit) {
        val actual = _usuario.value ?: return
        viewModelScope.launch {
            val actualizado = actual.copy(
                nombre = nombre.trim(),
                correo = correo.trim(),
                clave = if (nuevaClave.isNotBlank()) nuevaClave else actual.clave
            )
            try {
                val idRemoto = actual.remotoId
                if (idRemoto != null) {
                    repoRemoto.actualizarUsuario(
                        idRemoto,
                        UsuarioDto(idRemoto, actualizado.nombre, actualizado.correo, nuevaClave, actualizado.rol.name)
                    )
                }
            } catch (_: Exception) { }

            val idx = DatosDemo.usuarios.indexOfFirst { it.correo.equals(actual.correo, ignoreCase = true) }
            if (idx >= 0) DatosDemo.usuarios[idx] = actualizado
            guardarSesionLocal(actualizado)
            avisar("Perfil actualizado correctamente")
            onResultado(null)
        }
    }

    fun cerrarSesion() {
        prefs.edit().clear().apply()
        _usuario.value = null
    }

    private suspend fun cargarDatosIniciales() {
        if (db.puntos().contar() > 0) return
        db.puntos().insertarTodos(DatosDemo.puntos)

        val ahora = System.currentTimeMillis()
        val unaHora = 3_600_000L
        for (punto in DatosDemo.puntos) {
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

    private suspend fun guardarMedicion(m: Medicion): Alerta? {
        db.mediciones().insertar(m)
        if (m.estado == Reglas.Estado.NORMAL.name) return null

        val tipo = Reglas.tipoDesviacion(m.ppm)
        if (db.alertas().abiertaDe(m.codigoPunto, tipo) != null) return null

        val alerta = Alerta(codigoPunto = m.codigoPunto, ppm = m.ppm, desviacion = tipo, gravedad = m.estado, fecha = m.fecha)
        return alerta.copy(id = db.alertas().insertar(alerta))
    }

    private suspend fun actualizar(manual: Boolean) {
        if (!_listo.value || _actualizando.value) return
        _actualizando.value = true
        try {
            val nuevas = ArrayList<Alerta>()
            for (l in api.obtenerLecturas()) {
                val medicion = Medicion(
                    codigoPunto = l.codigoPunto, ppm = l.ppm, fecha = l.fecha,
                    estado = Reglas.clasificar(l.ppm).name, origen = "API"
                )
                guardarMedicion(medicion)?.let { nuevas.add(it) }
            }
            notificar(nuevas)

            val pend = db.mediciones().pendientes()
            pend.forEach { db.mediciones().actualizar(it.copy(sincronizada = true)) }
            if (pend.isNotEmpty()) avisar("Se sincronizaron ${pend.size} mediciones pendientes")
            else if (manual) avisar("Datos actualizados")
        } catch (_: IOException) {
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

    fun mediciones(codigo: String, periodo: Periodo) =
        db.mediciones().observarDesde(codigo, System.currentTimeMillis() - periodo.millis)

    fun estadisticas(periodo: Periodo) =
        db.mediciones().observarEstadisticas(System.currentTimeMillis() - periodo.millis)

    fun alerta(id: Long) = db.alertas().observar(id)
    fun acciones(alertaId: Long) = db.acciones().observarDe(alertaId)

    fun registrarMedicion(codigo: String, ppm: Double, nota: String, lat: Double?, lon: Double?, alTerminar: () -> Unit) {
        val u = _usuario.value ?: return
        viewModelScope.launch {
            val conInternet = _internet.value
            val valor = Reglas.redondear(ppm)
            val estado = Reglas.clasificar(valor).name
            val alerta = guardarMedicion(Medicion(
                codigoPunto = codigo, ppm = valor, fecha = System.currentTimeMillis(),
                estado = estado, origen = "MANUAL",
                sincronizada = conInternet, lat = lat, lon = lon, autor = u.nombre, nota = nota
            ))
            if (conInternet) {
                try {
                    val fechaIso = LocalDateTime.now().toString()
                    val creada = repoRemoto.crearMedicion(
                        MedicionDto(
                            puntoId = 1L,
                            ppm = valor,
                            estado = estado,
                            latitud = lat,
                            longitud = lon,
                            fechaHora = fechaIso,
                            usuarioCorreo = u.correo
                        )
                    )
                    if (estado != "NORMAL") {
                        repoRemoto.crearAlerta(
                            AlertaDto(puntoId = 1L, medicionId = creada.id, tipo = estado, estado = "ABIERTA", fechaCreacion = fechaIso)
                        )
                    }
                } catch (_: Exception) { }
            }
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
            db.alertas().obtener(alertaId)?.let {
                if (it.estado == "ABIERTA") db.alertas().actualizar(it.copy(estado = "EN_GESTION"))
            }
            avisar("Acción correctiva registrada")
            alTerminar()
        }
    }

    fun cerrarAlerta(alertaId: Long) {
        val u = _usuario.value ?: return
        if (u.rol != Rol.SUPERVISOR && u.rol != Rol.ADMINISTRADOR) {
            avisar("Solo Supervisor o Administrador puede cerrar alertas")
            return
        }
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