package cl.duoc.cloro.ui

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.font.FontWeight

/** Muestra el estado con su color: Normal / Advertencia / Crítico. */
@Composable
fun EstadoTexto(e: Reglas.Estado) {
    Text(e.nombre, color = colorEstado(e), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
}

/** Muestra abajo (Snackbar) el mensaje que dejó el ViewModel y después lo borra. */
@Composable
fun MostrarMensajes(vm: AppViewModel, snackbar: SnackbarHostState) {
    val msg = vm.mensaje
    LaunchedEffect(msg) {
        if (msg != null) {
            snackbar.showSnackbar(msg)
            vm.mensajeMostrado()
        }
    }
}
