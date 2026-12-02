@file:OptIn(ExperimentalMaterial3Api::class)

package cl.duoc.cloro.ui

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PuntoScreen(vm: AppViewModel, codigo: String, onVolver: () -> Unit, onAlerta: (Long) -> Unit) {
    val puntos by vm.puntos.collectAsState()
    val alertas by vm.alertas.collectAsState()
    var periodo by remember { mutableStateOf(Periodo.H24) }
    val historial by remember(codigo, periodo) { vm.mediciones(codigo, periodo) }.collectAsState(initial = emptyList())

    val p = puntos.firstOrNull { it.punto.codigo == codigo }
    val estado = estadoDe(p?.ultima)
    val alertaAbierta = alertas.firstOrNull { it.codigoPunto == codigo && it.estado != "CERRADA" }
    val valores = historial.map { it.ppm }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(codigo) },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        if (p == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

            // Valor actual
            item {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (p.ultima != null && estado != null) {
                        Text(Reglas.formato(p.ultima.ppm), fontSize = 56.sp, fontWeight = FontWeight.Bold, color = colorEstado(estado))
                        Text("ppm")
                        EstadoTexto(estado)
                        Text("Actualizado ${fmtFecha(p.ultima.fecha)}", style = MaterialTheme.typography.labelMedium)
                    } else Text("Sin mediciones")
                    Text("${p.punto.granja} · ${p.punto.galpon} · ${p.punto.tipo} · ${p.punto.ubicacion}", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Alerta activa (si hay)
            if (alertaAbierta != null) {
                item {
                    Card(onClick = { onAlerta(alertaAbierta.id) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Alerta activa: ${nombreDesviacion(alertaAbierta.desviacion)}", fontWeight = FontWeight.Bold)
                            Text("Toca para ver el seguimiento y las acciones correctivas")
                        }
                    }
                }
            }

            // Selector de período
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Periodo.entries.forEach {
                        FilterChip(selected = periodo == it, onClick = { periodo = it }, label = { Text(it.texto) })
                    }
                }
            }

            // Gráfico
            item {
                Card {
                    Column(Modifier.padding(12.dp)) {
                        Grafico(historial, Modifier.fillMaxWidth().height(180.dp))
                        Text("Banda verde = rango normal (3–5 ppm). Escala de 0 a 8 ppm.", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Promedio, máximo y mínimo
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Promedio" to (if (valores.isEmpty()) null else valores.average()),
                        "Máximo" to valores.maxOrNull(),
                        "Mínimo" to valores.minOrNull()
                    ).forEach { (titulo, valor) ->
                        Card(Modifier.weight(1f)) {
                            Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(valor?.let { Reglas.formato(it) } ?: "—", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(titulo, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Últimas mediciones
            item { Text("Últimas mediciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(historial.takeLast(10).reversed(), key = { it.id }) { m ->
                val e = Reglas.Estado.valueOf(m.estado)
                ListItem(
                    headlineContent = { Text(fmtPpm(m.ppm), fontWeight = FontWeight.Bold, color = colorEstado(e)) },
                    supportingContent = {
                        Text(fmtFecha(m.fecha) + " · " + if (m.origen == "MANUAL") "Manual (${m.autor})" + (if (!m.sincronizada) " · pendiente" else "") else "API")
                    },
                    trailingContent = { EstadoTexto(e) }
                )
            }
        }
    }
}

/** Gráfico de línea hecho con Canvas: una línea que une todas las mediciones. */
@Composable
fun Grafico(datos: List<Medicion>, modifier: Modifier = Modifier) {
    val colorLinea = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        // y(v) convierte un valor en ppm a una posición vertical (escala 0 a 8)
        fun y(v: Double) = size.height - (v.toFloat() / 8f) * size.height

        // Banda verde del rango normal (3 a 5 ppm)
        drawRect(Color(0x262E7D32), Offset(0f, y(5.0)), Size(size.width, y(3.0) - y(5.0)))

        if (datos.size < 2) return@Canvas
        val inicio = datos.first().fecha
        val duracion = maxOf(1L, datos.last().fecha - inicio)
        val camino = Path()
        datos.forEachIndexed { i, m ->
            val x = (m.fecha - inicio).toFloat() / duracion * size.width
            if (i == 0) camino.moveTo(x, y(m.ppm)) else camino.lineTo(x, y(m.ppm))
        }
        drawPath(camino, colorLinea, style = Stroke(width = 4f))
    }
}
