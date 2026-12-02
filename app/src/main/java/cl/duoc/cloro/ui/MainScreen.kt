@file:OptIn(ExperimentalMaterial3Api::class)

package cl.duoc.cloro.ui

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun iconoDe(pestana: String): ImageVector = when (pestana) {
    "Panel" -> Icons.Default.Home
    "Alertas" -> Icons.Default.Notifications
    "Registrar" -> Icons.Default.Add
    else -> Icons.Default.Info
}

/** Pantalla principal: barra de arriba, pestañas de abajo y el contenido de cada pestaña. */
@Composable
fun MainScreen(vm: AppViewModel, onPunto: (String) -> Unit, onAlerta: (Long) -> Unit, onSalir: () -> Unit) {
    val usuario by vm.usuario.collectAsState()
    val u = usuario ?: return
    val internet by vm.internet.collectAsState()
    val alertas by vm.alertas.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    MostrarMensajes(vm, snackbar)

    // La jefatura solo consulta: no tiene la pestaña "Registrar"
    val pestanas = if (u.rol == Rol.JEFATURA) listOf("Panel", "Alertas", "Análisis")
    else listOf("Panel", "Alertas", "Registrar", "Análisis")
    var seleccionada by remember { mutableIntStateOf(0) }
    val abiertas = alertas.count { it.estado != "CERRADA" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CloroControl", fontWeight = FontWeight.Bold)
                        Text("${u.nombre} · ${u.rol.nombre}", style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    IconButton(onClick = { vm.alternarInternet() }) {
                        Icon(if (internet) Icons.Default.Cloud else Icons.Default.CloudOff, "Internet simulado")
                    }
                    IconButton(onClick = { vm.actualizarAhora() }) { Icon(Icons.Default.Refresh, "Actualizar") }
                    IconButton(onClick = onSalir) { Icon(Icons.AutoMirrored.Filled.Logout, "Salir") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                pestanas.forEachIndexed { i, nombre ->
                    NavigationBarItem(
                        selected = seleccionada == i,
                        onClick = { seleccionada = i },
                        icon = {
                            if (nombre == "Alertas" && abiertas > 0) {
                                BadgedBox(badge = { Badge { Text("$abiertas") } }) { Icon(iconoDe(nombre), null) }
                            } else Icon(iconoDe(nombre), null)
                        },
                        label = { Text(nombre) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            // Crossfade = al cambiar de pestaña, la anterior se desvanece y aparece la nueva
            Crossfade(targetState = pestanas[seleccionada.coerceAtMost(pestanas.lastIndex)], label = "pestanas") { pestana ->
                when (pestana) {
                    "Panel" -> PanelTab(vm, onPunto)
                    "Alertas" -> AlertasTab(vm, onAlerta)
                    "Registrar" -> RegistrarTab(vm)
                    else -> AnalisisTab(vm)
                }
            }
        }
    }
}

/** Pestaña "Panel": resumen de estados, API externa, microservicios y puntos por granja. */
@Composable
fun PanelTab(vm: AppViewModel, onPunto: (String) -> Unit) {
    val puntos by vm.puntos.collectAsState()
    val pendientes by vm.pendientes.collectAsState()
    val internet by vm.internet.collectAsState()

    if (puntos.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    fun contar(e: Reglas.Estado) = puntos.count { it.ultima?.estado == e.name }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Tres tarjetas con la cantidad de puntos normales, en advertencia y críticos
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Resumen("Normales", contar(Reglas.Estado.NORMAL), colorEstado(Reglas.Estado.NORMAL), Modifier.weight(1f))
                Resumen("Advertencia", contar(Reglas.Estado.ADVERTENCIA), colorEstado(Reglas.Estado.ADVERTENCIA), Modifier.weight(1f))
                Resumen("Críticos", contar(Reglas.Estado.CRITICO), colorEstado(Reglas.Estado.CRITICO), Modifier.weight(1f))
            }
        }
        // Aviso de "sin conexión" (aparece y desaparece solo)
        item {
            AnimatedVisibility(!internet || pendientes > 0) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Text(
                        (if (!internet) "Sin conexión: mostrando datos guardados. " else "") +
                                (if (pendientes > 0) "$pendientes medición(es) pendiente(s) de sincronizar." else ""),
                        Modifier.padding(12.dp)
                    )
                }
            }
        }
        // API Externa (Open-Meteo) + CRUD real con los 4 microservicios en MySQL
        item {
            PanelRemotoSection()
        }
        // Puntos agrupados por granja
        puntos.groupBy { it.punto.granja }.forEach { (granja, lista) ->
            item { Text(granja, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(lista, key = { it.punto.codigo }) { TarjetaPunto(it) { onPunto(it.punto.codigo) } }
        }
    }
}

@Composable
private fun Resumen(titulo: String, cantidad: Int, color: Color, modifier: Modifier) {
    // animateIntAsState = el número sube o baja contando hasta el nuevo valor
    val numero by animateIntAsState(cantidad, label = "numero")
    Card(modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f))) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$numero", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color)
            Text(titulo, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun TarjetaPunto(p: PuntoConMedicion, alTocar: () -> Unit) {
    val estado = estadoDe(p.ultima)
    val colorFinal = estado?.let { colorEstado(it) } ?: MaterialTheme.colorScheme.outline
    // animateColorAsState = el color cambia suave (ej: de verde a rojo) en vez de saltar
    val color by animateColorAsState(colorFinal, label = "color")
    Card(onClick = alTocar) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(p.punto.codigo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("${p.punto.galpon} · ${p.punto.tipo}", style = MaterialTheme.typography.bodySmall)
                Text(p.ultima?.let { hace(it.fecha) } ?: "Sin datos", style = MaterialTheme.typography.labelSmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    p.ultima?.let { fmtPpm(it.ppm) } ?: "—",
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color
                )
                estado?.let { EstadoTexto(it) }
            }
        }
    }
}