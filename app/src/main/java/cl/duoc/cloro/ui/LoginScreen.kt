package cl.duoc.cloro.ui

import cl.duoc.cloro.data.*
import cl.duoc.cloro.util.*
import cl.duoc.cloro.viewmodel.*
import cl.duoc.cloro.R

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(vm: AppViewModel, onLoginOk: () -> Unit) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }       // true después de apretar "Ingresar"
    var errorLogin by remember { mutableStateOf<String?>(null) }

    // Validaciones (están en Reglas.java). Solo se muestran después de apretar el botón.
    val errorCorreo: String? = if (intento) Reglas.validarCorreo(correo) else null
    val errorClave: String? = if (intento) Reglas.validarClave(clave) else null

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painterResource(R.drawable.logo_ariztia), "Logo", Modifier.height(100.dp))
        Spacer(Modifier.height(12.dp))
        Text("CloroControl", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Control de cloro libre en granjas")
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = correo, onValueChange = { correo = it; errorLogin = null },
            label = { Text("Correo") }, singleLine = true,
            isError = errorCorreo != null, supportingText = { errorCorreo?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = clave, onValueChange = { clave = it; errorLogin = null },
            label = { Text("Contraseña") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = errorClave != null, supportingText = { errorClave?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        errorLogin?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                intento = true
                if (Reglas.validarCorreo(correo) == null && Reglas.validarClave(clave) == null) {
                    val error = vm.iniciarSesion(correo, clave)
                    if (error == null) onLoginOk() else errorLogin = error
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Ingresar") }

        Spacer(Modifier.height(24.dp))
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("Usuarios de prueba", fontWeight = FontWeight.Bold)
                Text("Operario: operario@demo.cl / operario123")
                Text("Supervisor: supervisor@demo.cl / super123")
                Text("Jefatura: jefatura@demo.cl / jefe123")
            }
        }
    }
}
