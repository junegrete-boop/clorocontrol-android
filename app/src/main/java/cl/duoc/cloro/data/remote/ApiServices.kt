package cl.duoc.cloro.data.remote

import retrofit2.Response
import retrofit2.http.*

interface UsuariosApi {
    @GET("api/usuarios")
    suspend fun listar(): List<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun login(@Body body: LoginRequest): Response<UsuarioDto>

    @POST("api/usuarios")
    suspend fun crear(@Body usuario: UsuarioDto): Response<UsuarioDto>

    @PUT("api/usuarios/recuperar-password")
    suspend fun recuperarPassword(@Body body: RecuperarPasswordRequest): Response<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body usuario: UsuarioDto): UsuarioDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

interface PuntosApi {
    @GET("api/puntos")
    suspend fun listar(): List<PuntoDto>

    @POST("api/puntos")
    suspend fun crear(@Body punto: PuntoDto): PuntoDto

    @PUT("api/puntos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body punto: PuntoDto): PuntoDto

    @DELETE("api/puntos/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

interface MedicionesApi {
    @GET("api/mediciones")
    suspend fun listar(): List<MedicionDto>

    @GET("api/mediciones/punto/{puntoId}")
    suspend fun listarPorPunto(@Path("puntoId") puntoId: Long): List<MedicionDto>

    @POST("api/mediciones")
    suspend fun crear(@Body medicion: MedicionDto): MedicionDto

    @PUT("api/mediciones/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body medicion: MedicionDto): MedicionDto

    @DELETE("api/mediciones/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

interface AlertasApi {
    @GET("api/alertas")
    suspend fun listar(): List<AlertaDto>

    @POST("api/alertas")
    suspend fun crear(@Body alerta: AlertaDto): AlertaDto

    @PUT("api/alertas/{id}/accion")
    suspend fun registrarAccion(@Path("id") id: Long, @Body accion: AccionRequest): AlertaDto

    @PUT("api/alertas/{id}/cerrar")
    suspend fun cerrar(@Path("id") id: Long): AlertaDto

    @DELETE("api/alertas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

interface ClimaExternalApi {
    @GET("v1/forecast")
    suspend fun obtenerClimaActual(
        @Query("latitude") lat: Double = -33.6891,
        @Query("longitude") lon: Double = -71.2153,
        @Query("current_weather") current: Boolean = true
    ): ClimaResponse
}