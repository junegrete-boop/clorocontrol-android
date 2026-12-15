@file:OptIn(ExperimentalMaterial3Api::class)

package cl.duoc.cloro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.cloro.data.Rol
import cl.duoc.cloro.util.Reglas
import cl.duoc.cloro.viewmodel.AppViewModel

@Composable
fun RegistroUsuarioScreen(vm: AppViewModel, onVolver: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf(Rol.OPERARIO) }
    var menuRolAbierto by remember { mutableStateOf(false) }
    var intento by remember { mutableStateOf(false) }
    var errorServidor by remember { mutableStateOf<String?>(null) }

    val errorNombre = if (intento) Reglas.validarTexto(nombre, 3, "El nombre") else null
    val errorCorreo = if (intento) Reglas.validarCorreo(correo) else null
    val errorClave = if (intento) Reglas.validarClave(clave) else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de Usuario") },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it; errorServidor = null },
                label = { Text("Nombre completo") }, singleLine = true,
                isError = errorNombre != null,
                trailingIcon = { if (errorNombre != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorNombre?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = correo, onValueChange = { correo = it; errorServidor = null },
                label = { Text("Correo electrónico") }, singleLine = true,
                isError = errorCorreo != null,
                trailingIcon = { if (errorCorreo != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorCorreo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = clave, onValueChange = { clave = it; errorServidor = null },
                label = { Text("Contraseña (mín. 6 caracteres)") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = errorClave != null,
                trailingIcon = { if (errorClave != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorClave?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Box {
                OutlinedButton(onClick = { menuRolAbierto = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Rol: ${rolSeleccionado.nombre}")
                }
                DropdownMenu(expanded = menuRolAbierto, onDismissRequest = { menuRolAbierto = false }) {
                    Rol.entries.forEach { rol ->
                        DropdownMenuItem(
                            text = { Text(rol.nombre) },
                            onClick = { rolSeleccionado = rol; menuRolAbierto = false }
                        )
                    }
                }
            }

            errorServidor?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    intento = true
                    if (Reglas.validarTexto(nombre, 3, "El nombre") == null &&
                        Reglas.validarCorreo(correo) == null &&
                        Reglas.validarClave(clave) == null
                    ) {
                        vm.registrarNuevoUsuario(nombre, correo, clave, rolSeleccionado) { err ->
                            if (err == null) onVolver() else errorServidor = err
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Registrar cuenta") }
        }
    }
}

@Composable
fun RecuperarClaveScreen(vm: AppViewModel, onVolver: () -> Unit) {
    var correo by remember { mutableStateOf("") }
    var nuevaClave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }
    var errorServidor by remember { mutableStateOf<String?>(null) }

    val errorCorreo = if (intento) Reglas.validarCorreo(correo) else null
    val errorNueva = if (intento) Reglas.validarClave(nuevaClave) else null
    val errorConfirmar = if (intento && nuevaClave != confirmarClave) "Las contraseñas no coinciden" else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar Contraseña") },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Ingresa tu correo registrado y define una nueva contraseña.")
            OutlinedTextField(
                value = correo, onValueChange = { correo = it; errorServidor = null },
                label = { Text("Correo electrónico") }, singleLine = true,
                isError = errorCorreo != null,
                trailingIcon = { if (errorCorreo != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorCorreo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nuevaClave, onValueChange = { nuevaClave = it; errorServidor = null },
                label = { Text("Nueva contraseña") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = errorNueva != null,
                trailingIcon = { if (errorNueva != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorNueva?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = confirmarClave, onValueChange = { confirmarClave = it; errorServidor = null },
                label = { Text("Confirmar nueva contraseña") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = errorConfirmar != null,
                trailingIcon = { if (errorConfirmar != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorConfirmar?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            errorServidor?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    intento = true
                    if (Reglas.validarCorreo(correo) == null &&
                        Reglas.validarClave(nuevaClave) == null &&
                        nuevaClave == confirmarClave
                    ) {
                        vm.recuperarClave(correo, nuevaClave) { err ->
                            if (err == null) onVolver() else errorServidor = err
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Restablecer contraseña") }
        }
    }
}

@Composable
fun PerfilScreen(vm: AppViewModel, onVolver: () -> Unit) {
    val usuario by vm.usuario.collectAsState()
    val u = usuario ?: return

    var nombre by remember { mutableStateOf(u.nombre) }
    var correo by remember { mutableStateOf(u.correo) }
    var nuevaClave by remember { mutableStateOf("") }
    var intento by remember { mutableStateOf(false) }

    val errorNombre = if (intento) Reglas.validarTexto(nombre, 3, "El nombre") else null
    val errorCorreo = if (intento) Reglas.validarCorreo(correo) else null
    val errorClave = if (intento && nuevaClave.isNotEmpty()) Reglas.validarClave(nuevaClave) else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = { IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Rol asignado: ${u.rol.nombre}", fontWeight = FontWeight.Bold)
                    Text("Granjas habilitadas: ${u.granjas.joinToString()}", style = MaterialTheme.typography.bodySmall)
                }
            }

            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre completo") }, singleLine = true,
                isError = errorNombre != null,
                trailingIcon = { if (errorNombre != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorNombre?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = correo, onValueChange = { correo = it },
                label = { Text("Correo electrónico") }, singleLine = true,
                isError = errorCorreo != null,
                trailingIcon = { if (errorCorreo != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { errorCorreo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nuevaClave, onValueChange = { nuevaClave = it },
                label = { Text("Nueva contraseña (opcional)") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = errorClave != null,
                trailingIcon = { if (errorClave != null) Icon(Icons.Default.Error, "Error", tint = MaterialTheme.colorScheme.error) },
                supportingText = { Text(errorClave ?: "Déjalo vacío para mantener tu clave actual") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    intento = true
                    val claveOk = nuevaClave.isEmpty() || Reglas.validarClave(nuevaClave) == null
                    if (Reglas.validarTexto(nombre, 3, "El nombre") == null &&
                        Reglas.validarCorreo(correo) == null && claveOk
                    ) {
                        vm.actualizarPerfil(nombre, correo, nuevaClave) { onVolver() }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Guardar cambios") }
        }
    }
}