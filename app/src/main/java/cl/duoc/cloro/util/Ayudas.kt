package cl.duoc.cloro.util

import androidx.compose.ui.graphics.Color
import cl.duoc.cloro.data.Medicion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Textos con formato
fun fmtPpm(v: Double) = "${Reglas.formato(v)} ppm"

fun fmtFecha(ms: Long): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("es", "CL")).format(Date(ms))

fun hace(ms: Long): String {
    val min = (System.currentTimeMillis() - ms) / 60_000
    return when {
        min < 1 -> "ahora"
        min < 60 -> "hace $min min"
        min < 1440 -> "hace ${min / 60} h"
        else -> "hace ${min / 1440} d"
    }
}

fun nombreDesviacion(d: String) = if (d == "INSUFICIENTE") "Cloro insuficiente" else "Cloro excesivo"

// Verde / amarillo / rojo según el estado
fun colorEstado(e: Reglas.Estado): Color = when (e) {
    Reglas.Estado.NORMAL -> Color(0xFF2E7D32)
    Reglas.Estado.ADVERTENCIA -> Color(0xFFEF9A00)
    Reglas.Estado.CRITICO -> Color(0xFFC62828)
}

fun estadoDe(m: Medicion?): Reglas.Estado? = m?.let { Reglas.Estado.valueOf(it.estado) }
