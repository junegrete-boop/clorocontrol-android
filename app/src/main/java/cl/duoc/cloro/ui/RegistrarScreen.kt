package cl.duoc.cloro.ui

import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@SuppressLint("MissingPermission")
private fun obtenerUbicacionActual(ctx: Context, onResultado: (Location?) -> Unit) {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val conocida = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    if (conocida != null) {
        onResultado(conocida)
        return
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val provider = if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
        lm.getCurrentLocation(provider, CancellationSignal(), ctx.mainExecutor) { loc ->
            onResultado(loc)
        }
    } else {
        onResultado(null)
    }
}

@Composable
fun RegistrarTab(vm: AppViewModel) {
    val puntos by vm.puntos.collectAsState()
    val ctx = LocalContext.current

    var codigo by remember { mutableStateOf<String?>(null) }
    var valor by remember { mutableStateOf("") }
    var nota by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf<Double?>(null) }
    var lon by remember { mutableStateOf<Double?>(null) }
    var intento by remember { mutableStateOf(false) }
    var menuAbierto by remember { mutableStateOf(false) }
    var errorGps by remember { mutableStateOf<String?>(null) }

    val pedirUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permisos ->
        if (permisos.values.any { it }) {
            obtenerUbicacionActual(ctx) { ubicacion ->
                if (ubicacion != null) {
                    lat = ubicacion.latitude
                    lon = ubicacion.longitude
                    errorGps = null
                } else {
                    errorGps = "No se pudo obtener la ubicación (activa el GPS en el emulador)"
                }
            }
        } else {
            errorGps = "Permiso de ubicación denegado"
        }
    }

    val seleccionado = puntos.firstOrNull { it.punto.codigo == codigo }
    val errorPunto = if (intento && codigo == null) "Selecciona un punto" else null
    val errorPpm: String? = if (intento || valor.isNotEmpty()) Reglas.validarPpm(valor) else null
    val ppm: Double? = if (errorPpm == null && valor.isNotEmpty()) Reglas.leerPpm(valor) else null

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Registrar medición manual", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Sin conexión se guarda en Room y con conexión se sincroniza con MySQL.", style = MaterialTheme.typography.bodySmall)

        Box {
            OutlinedButton(onClick = { menuAbierto = true }, Modifier.fillMaxWidth()) {
                Text(seleccionado?.let { "${it.punto.codigo} · ${it.punto.granja}" } ?: "Elegir punto de medición")
            }
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                puntos.forEach {
                    DropdownMenuItem(
                        text = { Text("${it.punto.codigo} · ${it.punto.granja} · ${it.punto.galpon}") },
                        onClick = { codigo = it.punto.codigo; menuAbierto = false }
                    )
                }
            }
        }
        errorPunto?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

        OutlinedTextField(
            value = valor, onValueChange = { valor = it.take(5) },
            label = { Text("Cloro libre (ppm)") }, singleLine = true,
            isError = errorPpm != null,
            trailingIcon = { if (errorPpm != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
            supportingText = { Text(errorPpm ?: "Ej: 3,50 · entre 0 y 10 ppm") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        ppm?.let { Row { Text("Clasificación: "); EstadoTexto(Reglas.clasificar(it)) } }

        OutlinedTextField(
            value = nota, onValueChange = { nota = it.take(120) },
            label = { Text("Observación (opcional)") },
            supportingText = { Text("${nota.length}/120") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedButton(onClick = {
            pedirUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }) {
            Text(if (lat != null) "Ubicación: %.5f, %.5f".format(lat, lon) else "Agregar ubicación GPS")
        }
        errorGps?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

        Button(
            onClick = {
                intento = true
                val c = codigo
                if (c != null && ppm != null) {
                    vm.registrarMedicion(c, ppm, nota.trim(), lat, lon) {
                        valor = ""; nota = ""; lat = null; lon = null; intento = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Guardar medición") }
    }
}