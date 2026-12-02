package cl.duoc.cloro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.cloro.data.remote.CurrentWeather
import cl.duoc.cloro.viewmodel.CloroRemotoViewModel
import java.time.LocalDateTime

@Composable
fun PanelRemotoSection(
    remotoVm: CloroRemotoViewModel = viewModel()
) {
    val state by remotoVm.uiState.collectAsState()
    var puntoIdTexto by remember { mutableStateOf("1") }
    var ppmTexto by remember { mutableStateOf("") }
    var accionTexto by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        remotoVm.sincronizarTodo()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 1. API Externa (Open-Meteo)
        ClimaCard(
            clima = state.clima,
            onRefrescar = { remotoVm.cargarClima() }
        )

        // 2. Microservicios Spring Boot + MySQL (CRUD completo)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sincronización MySQL (4 Microservicios)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    TextButton(onClick = { remotoVm.sincronizarTodo() }) {
                        Text("Refrescar")
                    }
                }

                Text(
                    text = "Puntos activos en BD: ${state.puntos.size} | Mediciones: ${state.mediciones.size} | Alertas: ${state.alertas.size}",
                    style = MaterialTheme.typography.bodySmall
                )

                state.error?.let { msgError ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = msgError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // CREATE (POST a ms-mediciones:8083 y alerta automática a ms-alertas:8084)
                Text(text = "Registrar medición en MySQL:", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = puntoIdTexto,
                        onValueChange = { puntoIdTexto = it },
                        label = { Text("ID Punto (1-3)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = ppmTexto,
                        onValueChange = { ppmTexto = it },
                        label = { Text("Cloro (ppm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val idPunto = puntoIdTexto.toLongOrNull() ?: 1L
                        val valorPpm = ppmTexto.replace(",", ".").toDoubleOrNull()
                        if (valorPpm != null) {
                            remotoVm.registrarMedicion(
                                puntoId = idPunto,
                                ppm = valorPpm,
                                lat = -33.6891,
                                lon = -71.2153,
                                fechaHora = LocalDateTime.now().toString()
                            )
                            ppmTexto = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar en Microservicio (POST)")
                }

                // READ & DELETE (GET y DELETE en ms-mediciones:8083)
                if (state.mediciones.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Últimas mediciones en MySQL:", style = MaterialTheme.typography.labelLarge)
                    state.mediciones.take(5).forEach { med ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Punto #${med.puntoId}: ${med.ppm} ppm (${med.estado})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            if (med.id != null) {
                                TextButton(onClick = { remotoVm.eliminarMedicion(med.id) }) {
                                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                // UPDATE (PUT en ms-alertas:8084)
                val alertasAbiertas = state.alertas.filter { it.estado == "ABIERTA" }
                if (alertasAbiertas.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Alertas abiertas en MySQL:", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(
                        value = accionTexto,
                        onValueChange = { accionTexto = it },
                        label = { Text("Acción correctiva") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    alertasAbiertas.take(3).forEach { alerta ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Alerta #${alerta.id} (${alerta.tipo})",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            if (alerta.id != null) {
                                TextButton(onClick = {
                                    if (accionTexto.isNotBlank()) {
                                        remotoVm.registrarAccionCorrectiva(alerta.id, accionTexto)
                                        accionTexto = ""
                                    }
                                }) {
                                    Text("Guardar Acción")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClimaCard(
    clima: CurrentWeather?,
    onRefrescar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Clima en Planta (Open-Meteo)",
                    style = MaterialTheme.typography.titleSmall
                )
                TextButton(onClick = onRefrescar) {
                    Text("Actualizar")
                }
            }
            if (clima != null) {
                Text(
                    text = "Temperatura: ${clima.temperature} °C  |  Viento: ${clima.windspeed} km/h",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                val recomendacion = if (clima.temperature >= 25.0) {
                    "Temperatura alta: vigilar evaporación de cloro libre."
                } else {
                    "Condición ambiental estable para dosificación."
                }
                Text(text = recomendacion, style = MaterialTheme.typography.bodySmall)
            } else {
                Text(
                    text = "Consultando API externa...",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}