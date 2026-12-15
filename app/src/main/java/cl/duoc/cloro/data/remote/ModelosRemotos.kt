package cl.duoc.cloro.data.remote

import com.google.gson.annotations.SerializedName

data class UsuarioDto(
    val id: Long? = null,
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String
)

data class LoginRequest(
    val correo: String,
    val password: String
)

data class RecuperarPasswordRequest(
    val correo: String,
    val nuevaPassword: String
)

data class PuntoDto(
    val id: Long? = null,
    val nombre: String,
    val granja: String,
    val ubicacion: String = "",
    val activo: Boolean = true
)

data class MedicionDto(
    val id: Long? = null,
    val puntoId: Long,
    val ppm: Double,
    val estado: String = "NORMAL",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val fechaHora: String = "",
    val usuarioCorreo: String = ""
)

data class AlertaDto(
    val id: Long? = null,
    val puntoId: Long,
    val medicionId: Long? = null,
    val tipo: String,
    val estado: String = "ABIERTA",
    val accionCorrectiva: String? = null,
    val responsableAccion: String? = null,
    val fechaCreacion: String? = null,
    val fechaCierre: String? = null
)

data class AccionRequest(
    val accionCorrectiva: String,
    val responsableAccion: String
)

data class ClimaResponse(
    @SerializedName("current_weather")
    val currentWeather: CurrentWeather
)

data class CurrentWeather(
    val temperature: Double,
    val windspeed: Double,
    val time: String
)