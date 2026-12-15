package cl.duoc.cloro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.cloro.data.remote.PuntoDto
import cl.duoc.cloro.util.Reglas
import cl.duoc.cloro.viewmodel.CloroRemotoViewModel

@Composable
fun PuntosCrudTab(remotoVm: CloroRemotoViewModel = viewModel()) {
    val state by remotoVm.uiState.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var granja by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var editandoId by remember { mutableStateOf<Long?>(null) }
    var intento by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { remotoVm.sincronizarTodo() }

    val errorNombre = if (intento) Reglas.validarTexto(nombre, 3, "El nombre") else null
    val errorGranja = if (intento) Reglas.validarTexto(granja, 3, "La granja") else null

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = if (editandoId == null) "Gestión de Puntos de Control (MySQL)" else "Editando Punto #$editandoId",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Card {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nombre, onValueChange = { nombre = it },
                        label = { Text("Nombre del punto") }, singleLine = true,
                        isError = errorNombre != null,
                        trailingIcon = { if (errorNombre != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                        supportingText = { errorNombre?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = granja, onValueChange = { granja = it },
                        label = { Text("Granja") }, singleLine = true,
                        isError = errorGranja != null,
                        trailingIcon = { if (errorGranja != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                        supportingText = { errorGranja?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ubicacion, onValueChange = { ubicacion = it },
                        label = { Text("Ubicación / Sector") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                intento = true
                                if (Reglas.validarTexto(nombre, 3, "El nombre") == null &&
                                    Reglas.validarTexto(granja, 3, "La granja") == null
                                ) {
                                    val id = editandoId
                                    if (id == null) {
                                        remotoVm.crearPunto(nombre, granja, ubicacion)
                                    } else {
                                        remotoVm.actualizarPunto(id, nombre, granja, ubicacion)
                                        editandoId = null
                                    }
                                    nombre = ""; granja = ""; ubicacion = ""; intento = false
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (editandoId == null) "Crear Punto (POST)" else "Actualizar (PUT)")
                        }
                        if (editandoId != null) {
                            OutlinedButton(onClick = {
                                editandoId = null; nombre = ""; granja = ""; ubicacion = ""; intento = false
                            }) { Text("Cancelar") }
                        }
                    }
                }
            }
        }
        state.error?.let { err ->
            item { Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
        items(state.puntos, key = { it.id ?: it.hashCode() }) { p: PuntoDto ->
            Card {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("#${p.id ?: "-"} · ${p.nombre}", fontWeight = FontWeight.Bold)
                        Text("${p.granja} · ${p.ubicacion}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = {
                        editandoId = p.id
                        nombre = p.nombre
                        granja = p.granja
                        ubicacion = p.ubicacion
                    }) { Icon(Icons.Default.Edit, "Editar") }
                    if (p.id != null) {
                        IconButton(onClick = { remotoVm.eliminarPunto(p.id) }) {
                            Icon(Icons.Default.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}