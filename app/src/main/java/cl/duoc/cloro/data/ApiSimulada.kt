package cl.duoc.cloro.data

import cl.duoc.cloro.util.Reglas

import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.random.Random

/** Una lectura que "envía" la API: de qué punto, cuántos ppm y cuándo. */
data class Lectura(val codigoPunto: String, val ppm: Double, val fecha: Long)

/**
 * API simulada: inventa una lectura por cada punto.
 * En la vida real aquí iría Retrofit llamando a un servidor.
 * Si el "internet" está apagado, falla con IOException.
 */
class ApiSimulada(private val hayInternet: () -> Boolean) {

    suspend fun obtenerLecturas(): List<Lectura> {
        delay(700)                                              // simula que internet demora
        if (!hayInternet()) throw IOException("Sin conexión a internet")

        val ahora = System.currentTimeMillis()
        return DatosDemo.puntos.map { punto ->
            var ppm = 4.0 + (Random.nextDouble() - 0.5) * 1.6   // normal: entre 3,2 y 4,8
            if (Random.nextDouble() < 0.07) {                   // 7% de las veces sale fuera de rango
                ppm = if (Random.nextBoolean()) Random.nextDouble(1.0, 2.5) else Random.nextDouble(5.5, 7.0)
            }
            Lectura(punto.codigo, Reglas.redondear(ppm), ahora)
        }
    }
}
