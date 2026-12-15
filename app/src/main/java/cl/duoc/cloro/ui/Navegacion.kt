package cl.duoc.cloro.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.cloro.viewmodel.AppViewModel

@Composable
fun Navegacion(vm: AppViewModel) {
    val nav = rememberNavController()
    val inicio = if (vm.usuario.value != null) "main" else "login"

    NavHost(navController = nav, startDestination = inicio) {

        composable("login") {
            LoginScreen(
                vm = vm,
                onLoginOk = { nav.navigate("main") { popUpTo("login") { inclusive = true } } },
                onIrRegistro = { nav.navigate("registro") },
                onIrRecuperar = { nav.navigate("recuperar") }
            )
        }

        composable("registro") {
            RegistroUsuarioScreen(vm = vm, onVolver = { nav.popBackStack() })
        }

        composable("recuperar") {
            RecuperarClaveScreen(vm = vm, onVolver = { nav.popBackStack() })
        }

        composable("perfil") {
            PerfilScreen(vm = vm, onVolver = { nav.popBackStack() })
        }

        composable("main") {
            MainScreen(
                vm = vm,
                onPunto = { codigo -> nav.navigate("punto/$codigo") },
                onAlerta = { id -> nav.navigate("alerta/$id") },
                onPerfil = { nav.navigate("perfil") },
                onSalir = {
                    vm.cerrarSesion()
                    nav.navigate("login") { popUpTo(nav.graph.id) { inclusive = true } }
                }
            )
        }

        composable("punto/{codigo}", arguments = listOf(navArgument("codigo") { type = NavType.StringType })) {
            PuntoScreen(
                vm, it.arguments!!.getString("codigo")!!,
                onVolver = { nav.popBackStack() },
                onAlerta = { id -> nav.navigate("alerta/$id") }
            )
        }

        composable("alerta/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
            AlertaDetalleScreen(
                vm, it.arguments!!.getLong("id"),
                onVolver = { nav.popBackStack() },
                onAccion = { id -> nav.navigate("accion/$id") }
            )
        }

        composable("accion/{alertaId}", arguments = listOf(navArgument("alertaId") { type = NavType.LongType })) {
            AccionScreen(vm, it.arguments!!.getLong("alertaId"), onVolver = { nav.popBackStack() })
        }
    }
}