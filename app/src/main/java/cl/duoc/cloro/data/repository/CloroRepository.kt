package cl.duoc.cloro.data.repository

import cl.duoc.cloro.data.remote.*

class CloroRepository(
    private val usuariosApi: UsuariosApi = RetrofitClient.usuariosApi,
    private val puntosApi: PuntosApi = RetrofitClient.puntosApi,
    private val medicionesApi: MedicionesApi = RetrofitClient.medicionesApi,
    private val alertasApi: AlertasApi = RetrofitClient.alertasApi,
    private val climaApi: ClimaExternalApi = RetrofitClient.climaApi
) {
    suspend fun login(correo: String, password: String): UsuarioDto? {
        val res = usuariosApi.login(LoginRequest(correo, password))
        return if (res.isSuccessful) res.body() else null
    }
    suspend fun listarUsuarios(): List<UsuarioDto> = usuariosApi.listar()
    suspend fun registrarUsuario(usuario: UsuarioDto): UsuarioDto? {
        val res = usuariosApi.crear(usuario)
        return if (res.isSuccessful) res.body() else null
    }
    suspend fun recuperarPassword(correo: String, nuevaPassword: String): Boolean =
        usuariosApi.recuperarPassword(RecuperarPasswordRequest(correo, nuevaPassword)).isSuccessful
    suspend fun actualizarUsuario(id: Long, usuario: UsuarioDto): UsuarioDto = usuariosApi.actualizar(id, usuario)
    suspend fun eliminarUsuario(id: Long): Boolean = usuariosApi.eliminar(id).isSuccessful

    suspend fun listarPuntos(): List<PuntoDto> = puntosApi.listar()
    suspend fun crearPunto(punto: PuntoDto): PuntoDto = puntosApi.crear(punto)
    suspend fun actualizarPunto(id: Long, punto: PuntoDto): PuntoDto = puntosApi.actualizar(id, punto)
    suspend fun eliminarPunto(id: Long): Boolean = puntosApi.eliminar(id).isSuccessful

    suspend fun listarMediciones(): List<MedicionDto> = medicionesApi.listar()
    suspend fun listarMedicionesPorPunto(puntoId: Long): List<MedicionDto> = medicionesApi.listarPorPunto(puntoId)
    suspend fun crearMedicion(medicion: MedicionDto): MedicionDto = medicionesApi.crear(medicion)
    suspend fun actualizarMedicion(id: Long, medicion: MedicionDto): MedicionDto = medicionesApi.actualizar(id, medicion)
    suspend fun eliminarMedicion(id: Long): Boolean = medicionesApi.eliminar(id).isSuccessful

    suspend fun listarAlertas(): List<AlertaDto> = alertasApi.listar()
    suspend fun crearAlerta(alerta: AlertaDto): AlertaDto = alertasApi.crear(alerta)
    suspend fun registrarAccionAlerta(id: Long, accion: String, responsable: String): AlertaDto =
        alertasApi.registrarAccion(id, AccionRequest(accion, responsable))
    suspend fun cerrarAlerta(id: Long): AlertaDto = alertasApi.cerrar(id)
    suspend fun eliminarAlerta(id: Long): Boolean = alertasApi.eliminar(id).isSuccessful

    suspend fun obtenerClimaActual(): CurrentWeather = climaApi.obtenerClimaActual().currentWeather
}