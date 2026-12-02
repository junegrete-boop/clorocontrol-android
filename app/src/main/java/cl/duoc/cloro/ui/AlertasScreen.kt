@file:OptIn(ExperimentalMaterial3Api::class)

package cl.duoc.cloro.ui

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun textoEstado(e: String) = when (e) {
    "ABIERTA" -> "Abierta"
    "EN_GESTION" -> "En gestión"
    else -> "Cerrada"
}

// ---------------------------------------------------------------- Lista de alertas
@Composable
fun AlertasTab(vm: AppViewModel, onAlerta: (Long) -> Unit) {
    val alertas by vm.alertas.collectAsState()
    var filtro by remember { mutableIntStateOf(0) }       // 0 = abiertas, 1 = cerradas, 2 = todas

    val mostradas = when (filtro) {
        0 -> alertas.filter { it.estado != "CERRADA" }
        1 -> alertas.filter { it.estado == "CERRADA" }
        else -> alertas
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Abiertas", "Cerradas", "Todas").forEachIndexed { i, texto ->
                FilterChip(selected = filtro == i, onClick = { filtro = i }, label = { Text(texto) })
            }
        }
        if (mostradas.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Sin alertas en esta vista") }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(mostradas, key = { it.id }) { a ->
                    val gravedad = Reglas.Estado.valueOf(a.gravedad)
                    Card(onClick = { onAlerta(a.id) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${a.codigoPunto} · ${nombreDesviacion(a.desviacion)}", fontWeight = FontWeight.Bold)
                                Text("${fmtPpm(a.ppm)} · ${fmtFecha(a.fecha)}", style = MaterialTheme.typography.bodySmall)
                                if (a.estado != "CERRADA") Text("Pendiente desde ${hace(a.fecha)}", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                EstadoTexto(gravedad)
                                Text(textoEstado(a.estado), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Detalle de una alerta
@Composable
fun AlertaDetalleScreen(vm: AppViewModel, id: Long, onVolver: () -> Unit, onAccion: (Long) -> Unit) {
    val alerta by remember(id) { vm.alerta(id) }.collectAsState(initial = null)
    val acciones by remember(id) { vm.acciones(id) }.collectAsState(initial = emptyList())
    val usuario by vm.usuario.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var confirmarCierre by remember { mutableStateOf(false) }
    MostrarMensajes(vm, snackbar)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerta #$id") },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val a = alerta
        if (a == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        val rol = usuario?.rol

        // Qué hacer según el tipo de desviación (cada una tiene su procedimiento)
        val pasos = if (a.desviacion == "INSUFICIENTE") listOf(
            "Informar al supervisor responsable",
            "Verificar con una segunda lectura",
            "Revisar el dosificador y el nivel de cloro",
            "Corregir la dosificación y registrar la acción",
            "Hacer una nueva medición y confirmar el rango normal"
        ) else listOf(
            "Informar al supervisor responsable",
            "Verificar con una segunda lectura",
            "Reducir o suspender la dosificación de cloro",
            "Purgar o diluir la línea de agua",
            "Registrar la acción y hacer una nueva medición"
        )

        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${a.codigoPunto} · ${nombreDesviacion(a.desviacion)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Valor detectado: ${fmtPpm(a.ppm)}")
                        Text("Generada: ${fmtFecha(a.fecha)} (${hace(a.fecha)})")
                        Text("Estado: ${textoEstado(a.estado)}")
                        a.fechaCierre?.let { Text("Cerrada: ${fmtFecha(it)} por ${a.cerradaPor}") }
                        EstadoTexto(Reglas.Estado.valueOf(a.gravedad))
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("Procedimiento sugerido", fontWeight = FontWeight.Bold)
                        pasos.forEachIndexed { i, paso -> Text("${i + 1}. $paso") }
                    }
                }
            }
            // Botones: solo si la alerta está abierta y el usuario no es jefatura
            if (a.estado != "CERRADA" && rol != null && rol != Rol.JEFATURA) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onAccion(id) }, Modifier.weight(1f)) { Text("Registrar acción") }
                        if (rol == Rol.SUPERVISOR) {
                            FilledTonalButton(onClick = { confirmarCierre = true }, Modifier.weight(1f)) { Text("Cerrar alerta") }
                        }
                    }
                }
            }
            item { Text("Acciones correctivas (${acciones.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            if (acciones.isEmpty()) item { Text("Aún no hay acciones registradas.") }
            items(acciones, key = { it.id }) { accion ->
                Card {
                    Column(Modifier.padding(14.dp)) {
                        Text(accion.descripcion)
                        Text("${accion.responsable} · ${fmtFecha(accion.fecha)}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    // Ventanita de confirmación para cerrar
    if (confirmarCierre) {
        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            title = { Text("Cerrar alerta") },
            text = { Text("Debe existir una acción correctiva y la última medición debe estar en rango normal.") },
            confirmButton = { TextButton(onClick = { confirmarCierre = false; vm.cerrarAlerta(id) }) { Text("Cerrar") } },
            dismissButton = { TextButton(onClick = { confirmarCierre = false }) { Text("Cancelar") } }
        )
    }
}

// ---------------------------------------------------------------- Formulario de acción correctiva
@Composable
fun AccionScreen(vm: AppViewModel, alertaId: Long, onVolver: () -> Unit) {
    val alerta by remember(alertaId) { vm.alerta(alertaId) }.collectAsState(initial = null)
    val usuario by vm.usuario.collectAsState()

    var descripcion by remember { mutableStateOf("") }
    var responsable by remember { mutableStateOf(usuario?.nombre ?: "") }
    var intento by remember { mutableStateOf(false) }

    val errorDescripcion: String? = if (intento) Reglas.validarTexto(descripcion, 10, "La descripción") else null
    val errorResponsable: String? = if (intento) Reglas.validarTexto(responsable, 3, "El responsable") else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Acción correctiva") },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            alerta?.let { Text("${it.codigoPunto} · ${nombreDesviacion(it.desviacion)} (${fmtPpm(it.ppm)})", fontWeight = FontWeight.Bold) }

            OutlinedTextField(
                value = descripcion, onValueChange = { descripcion = it.take(300) },
                label = { Text("Descripción de la acción") }, minLines = 3,
                isError = errorDescripcion != null,
                supportingText = { Text(errorDescripcion ?: "${descripcion.length}/300") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = responsable, onValueChange = { responsable = it },
                label = { Text("Responsable") }, singleLine = true,
                isError = errorResponsable != null, supportingText = { errorResponsable?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    intento = true
                    val a = alerta
                    if (a != null && Reglas.validarTexto(descripcion, 10, "") == null && Reglas.validarTexto(responsable, 3, "") == null) {
                        vm.registrarAccion(alertaId, a.codigoPunto, descripcion.trim(), responsable.trim(), onVolver)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Guardar acción") }
        }
    }
}
