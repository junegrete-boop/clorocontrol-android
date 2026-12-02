@file:OptIn(ExperimentalMaterial3Api::class)

package cl.duoc.cloro.ui

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Promedio de los promedios de una lista de puntos (0 si no hay datos). */
private fun promedioDe(lista: List<Estadistica>): Double =
    if (lista.isEmpty()) 0.0 else lista.map { it.promedio }.average()

/** Una fila con nombre, valor y una barra de progreso del color del estado. */
@Composable
private fun Barra(titulo: String, valor: Double) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(titulo)
            Text(fmtPpm(valor), fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (valor / 8.0).coerceIn(0.0, 1.0).toFloat() },
            color = colorEstado(Reglas.clasificar(valor)),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Pestaña "Análisis": promedio, máximo, mínimo y comparaciones (para la jefatura). */
@Composable
fun AnalisisTab(vm: AppViewModel) {
    val puntos by vm.puntos.collectAsState()
    val alertas by vm.alertas.collectAsState()
    var periodo by remember { mutableStateOf(Periodo.H24) }
    val estadisticas by remember(periodo) { vm.estadisticas(periodo) }.collectAsState(initial = emptyList())

    // Solo los puntos que el usuario puede ver
    val granjaDe = puntos.associate { it.punto.codigo to it.punto.granja }
    val mias = estadisticas.filter { it.codigoPunto in granjaDe }.sortedBy { it.codigoPunto }

    val desde = System.currentTimeMillis() - periodo.millis
    val alertasPeriodo = alertas.filter { it.fecha >= desde }
    val abiertas = alertasPeriodo.count { it.estado != "CERRADA" }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Análisis de calidad del agua", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Periodo.entries.forEach {
                FilterChip(selected = periodo == it, onClick = { periodo = it }, label = { Text(it.texto) })
            }
        }

        // Promedio, máximo y mínimo
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "Promedio" to (if (mias.isEmpty()) "—" else Reglas.formato(promedioDe(mias))),
                "Máximo" to (mias.maxOfOrNull { it.maximo }?.let { Reglas.formato(it) } ?: "—"),
                "Mínimo" to (mias.minOfOrNull { it.minimo }?.let { Reglas.formato(it) } ?: "—")
            ).forEach { (titulo, valor) ->
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(titulo, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Comparación entre granjas
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Promedio por granja", fontWeight = FontWeight.Bold)
                puntos.map { it.punto.granja }.distinct().forEach { granja ->
                    Barra(granja, promedioDe(mias.filter { granjaDe[it.codigoPunto] == granja }))
                }
            }
        }

        // Comparación entre puntos
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Comparación entre puntos", fontWeight = FontWeight.Bold)
                mias.forEach { Barra("${it.codigoPunto} (máx ${Reglas.formato(it.maximo)} · mín ${Reglas.formato(it.minimo)})", it.promedio) }
            }
        }

        // Desviaciones del período
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("Desviaciones del período", fontWeight = FontWeight.Bold)
                Text("Total: ${alertasPeriodo.size} · Abiertas: $abiertas · Cerradas: ${alertasPeriodo.size - abiertas}")
                Text(
                    "Insuficiente: ${alertasPeriodo.count { it.desviacion == "INSUFICIENTE" }} · " +
                        "Excesivo: ${alertasPeriodo.count { it.desviacion == "EXCESIVO" }}"
                )
            }
        }
    }
}
