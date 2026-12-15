package cl.duoc.cloro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.cloro.data.remote.*
import cl.duoc.cloro.data.repository.CloroRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CloroRemotoUiState(
    val usuarioActual: UsuarioDto? = null,
    val puntos: List<PuntoDto> = emptyList(),
    val mediciones: List<MedicionDto> = emptyList(),
    val alertas: List<AlertaDto> = emptyList(),
    val clima: CurrentWeather? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

class CloroRemotoViewModel(
    private val repository: CloroRepository = CloroRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CloroRemotoUiState())
    val uiState: StateFlow<CloroRemotoUiState> = _uiState.asStateFlow()

    fun clasificarPpm(ppm: Double): String = when {
        ppm < 0.0 -> "INVALIDO"
        ppm < 2.0 || ppm > 6.0 -> "CRITICO"
        ppm < 2.5 || ppm > 5.0 -> "ADVERTENCIA"
        else -> "NORMAL"
    }

    fun iniciarSesion(correo: String, password: String) {
        if (correo.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Ingresa correo y contraseña")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                val usuario = repository.login(correo, password)
                if (usuario != null) {
                    _uiState.value = _uiState.value.copy(usuarioActual = usuario, cargando = false)
                } else {
                    _uiState.value = _uiState.value.copy(cargando = false, error = "Credenciales incorrectas")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error de conexión: ${e.message}")
            }
        }
    }

    fun sincronizarTodo() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                val puntos = repository.listarPuntos()
                val mediciones = repository.listarMediciones()
                val alertas = repository.listarAlertas()
                _uiState.value = _uiState.value.copy(
                    puntos = puntos,
                    mediciones = mediciones,
                    alertas = alertas,
                    cargando = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error sincronizando: ${e.message}")
            }
        }
        cargarClima()
    }

    fun crearPunto(nombre: String, granja: String, ubicacion: String) {
        if (nombre.isBlank() || granja.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Nombre y granja son obligatorios")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                repository.crearPunto(PuntoDto(nombre = nombre.trim(), granja = granja.trim(), ubicacion = ubicacion.trim()))
                _uiState.value = _uiState.value.copy(puntos = repository.listarPuntos(), cargando = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error al crear punto: ${e.message}")
            }
        }
    }

    fun actualizarPunto(id: Long, nombre: String, granja: String, ubicacion: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                repository.actualizarPunto(id, PuntoDto(id = id, nombre = nombre.trim(), granja = granja.trim(), ubicacion = ubicacion.trim()))
                _uiState.value = _uiState.value.copy(puntos = repository.listarPuntos(), cargando = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error al actualizar punto: ${e.message}")
            }
        }
    }

    fun eliminarPunto(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                if (repository.eliminarPunto(id)) {
                    _uiState.value = _uiState.value.copy(puntos = repository.listarPuntos(), cargando = false)
                } else {
                    _uiState.value = _uiState.value.copy(cargando = false, error = "No se pudo eliminar el punto")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error al eliminar punto: ${e.message}")
            }
        }
    }

    fun registrarMedicion(puntoId: Long, ppm: Double, lat: Double?, lon: Double?, fechaHora: String) {
        val estado = clasificarPpm(ppm)
        if (estado == "INVALIDO") {
            _uiState.value = _uiState.value.copy(error = "El valor de ppm no puede ser negativo")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                val correo = _uiState.value.usuarioActual?.correo ?: "operario@demo.cl"
                val creada = repository.crearMedicion(
                    MedicionDto(
                        puntoId = puntoId,
                        ppm = ppm,
                        estado = estado,
                        latitud = lat,
                        longitud = lon,
                        fechaHora = fechaHora,
                        usuarioCorreo = correo
                    )
                )
                if (estado == "CRITICO" || estado == "ADVERTENCIA") {
                    repository.crearAlerta(
                        AlertaDto(
                            puntoId = puntoId,
                            medicionId = creada.id,
                            tipo = estado,
                            estado = "ABIERTA",
                            fechaCreacion = fechaHora
                        )
                    )
                }
                _uiState.value = _uiState.value.copy(
                    mediciones = repository.listarMediciones(),
                    alertas = repository.listarAlertas(),
                    cargando = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "No se pudo guardar medición: ${e.message}")
            }
        }
    }

    fun actualizarMedicion(medicion: MedicionDto, nuevoPpm: Double) {
        val id = medicion.id ?: return
        val estado = clasificarPpm(nuevoPpm)
        if (estado == "INVALIDO") {
            _uiState.value = _uiState.value.copy(error = "El valor de ppm no puede ser negativo")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                repository.actualizarMedicion(id, medicion.copy(ppm = nuevoPpm, estado = estado))
                _uiState.value = _uiState.value.copy(mediciones = repository.listarMediciones(), cargando = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error al actualizar medición: ${e.message}")
            }
        }
    }

    fun eliminarMedicion(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                if (repository.eliminarMedicion(id)) {
                    _uiState.value = _uiState.value.copy(
                        mediciones = repository.listarMediciones(),
                        cargando = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(cargando = false, error = "No se pudo eliminar")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error al eliminar: ${e.message}")
            }
        }
    }

    fun registrarAccionCorrectiva(alertaId: Long, accion: String) {
        if (accion.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Describe la acción correctiva")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                val responsable = _uiState.value.usuarioActual?.correo ?: "operario@demo.cl"
                repository.registrarAccionAlerta(alertaId, accion, responsable)
                _uiState.value = _uiState.value.copy(
                    alertas = repository.listarAlertas(),
                    cargando = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error guardando acción: ${e.message}")
            }
        }
    }

    fun cerrarAlerta(alerta: AlertaDto) {
        val rol = _uiState.value.usuarioActual?.rol
        if (rol != "SUPERVISOR" && rol != "JEFATURA" && rol != "ADMINISTRADOR") {
            _uiState.value = _uiState.value.copy(error = "Solo Supervisor, Jefatura o Administrador puede cerrar alertas")
            return
        }
        if (alerta.accionCorrectiva.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(error = "Requiere una acción correctiva antes de cerrar")
            return
        }
        val id = alerta.id ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                repository.cerrarAlerta(id)
                _uiState.value = _uiState.value.copy(
                    alertas = repository.listarAlertas(),
                    cargando = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(cargando = false, error = "Error al cerrar alerta: ${e.message}")
            }
        }
    }

    fun cargarClima() {
        viewModelScope.launch {
            try {
                val clima = repository.obtenerClimaActual()
                _uiState.value = _uiState.value.copy(clima = clima)
            } catch (_: Exception) { }
        }
    }
}