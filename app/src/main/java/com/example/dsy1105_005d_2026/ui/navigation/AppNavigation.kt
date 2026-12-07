package com.example.dsy1105_005d_2026.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import com.example.dsy1105_005d_2026.ui.login.RecuperarClaveScreen
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dsy1105_005d_2026.data.session.SesionManager
import com.example.dsy1105_005d_2026.ui.catalogo.CatalogoScreen
import com.example.dsy1105_005d_2026.ui.perfiles.AdminHomeScreen
import com.example.dsy1105_005d_2026.ui.perfiles.FiltroInicio
import com.example.dsy1105_005d_2026.ui.perfiles.ClienteHomeScreen
import com.example.dsy1105_005d_2026.ui.perfiles.SupervisorHomeScreen
import com.example.dsy1105_005d_2026.ui.perfiles.TecnicoHomeScreen
import com.example.dsy1105_005d_2026.ui.perfil.PerfilScreen
import com.example.dsy1105_005d_2026.ui.qr.LectorQrScreen
import com.example.dsy1105_005d_2026.ui.registro.RegistroScreen
import com.example.dsy1105_005d_2026.ui.solicitud.DetalleSolicitudScreen
import com.example.dsy1105_005d_2026.ui.solicitud.ListaSolicitudesScreen
import com.example.dsy1105_005d_2026.ui.solicitud.GaleriaEvidenciasScreen
import com.example.dsy1105_005d_2026.ui.solicitud.QrScannerScreen
import com.example.dsy1105_005d_2026.ui.solicitud.SolicitudFormScreen
import com.example.dsy1105_005d_2026.ui.theme.HomeScreen

// Cierra la sesión y vuelve al login limpiando toda la pila de navegación
private fun cerrarSesion(navController: NavController) {
    SesionManager.cerrar()
    navController.navigate("login") {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val volver: () -> Unit = { navController.navigateUp() }

    // Abre la lista con filtros (por ejemplo desde el resumen del inicio: "Atrasadas", "Recibida", etc.)
    fun abrirLista(f: FiltroInicio) {
        navController.navigate(
            "lista?estado=${Uri.encode(f.estado)}&prioridad=${Uri.encode(f.prioridad)}" +
                "&responsable=${Uri.encode(f.responsable)}&atrasadas=${f.atrasadas}"
        )
    }

    // Transiciones suaves al navegar: la pantalla nueva entra desde la derecha y al volver sale hacia la derecha
    NavHost(
        navController = navController,
        startDestination = "login",
        enterTransition = { slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(300)) }
    ) {

        // ---------- Login y registro ----------
        composable("login") {
            HomeScreen(navController = navController)
        }

        composable("registro") {
            RegistroScreen(onRegistrado = volver, onVolver = volver)
        }

        composable("recuperar") {
            RecuperarClaveScreen(onVolver = volver)
        }

        // ---------- Una página por perfil (el login navega aquí según el rol) ----------
        composable("cliente_home") {
            ClienteHomeScreen(
                onNuevaSolicitud = { navController.navigate("form/0") },
                onVerSolicitudes = ::abrirLista,
                onCatalogo = { navController.navigate("catalogo") },
                onLectorQr = { navController.navigate("lector_qr") },
                onPerfil = { navController.navigate("perfil") },
                onGaleria = { navController.navigate("galeria") },
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        composable("admin_home") {
            AdminHomeScreen(
                onVerSolicitudes = ::abrirLista,
                onLectorQr = { navController.navigate("lector_qr") },
                onPerfil = { navController.navigate("perfil") },
                onGaleria = { navController.navigate("galeria") },
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        composable("tecnico_home") {
            TecnicoHomeScreen(
                onVerSolicitudes = ::abrirLista,
                onLectorQr = { navController.navigate("lector_qr") },
                onPerfil = { navController.navigate("perfil") },
                onGaleria = { navController.navigate("galeria") },
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        composable("supervisor_home") {
            SupervisorHomeScreen(
                onVerSolicitudes = ::abrirLista,
                onPerfil = { navController.navigate("perfil") },
                onGaleria = { navController.navigate("galeria") },
                onCerrarSesion = { cerrarSesion(navController) }
            )
        }

        composable("perfil") { PerfilScreen(onVolver = volver) }

        composable("galeria") { GaleriaEvidenciasScreen(onVolver = volver) }

        composable("catalogo") { CatalogoScreen(onVolver = volver) }

        // ---------- Solicitudes (la lista se filtra sola según el perfil) ----------
        composable(
            route = "lista?estado={estado}&prioridad={prioridad}&responsable={responsable}&atrasadas={atrasadas}",
            arguments = listOf(
                navArgument("estado") { type = NavType.StringType; defaultValue = "" },
                navArgument("prioridad") { type = NavType.StringType; defaultValue = "" },
                navArgument("responsable") { type = NavType.StringType; defaultValue = "" },
                navArgument("atrasadas") { type = NavType.BoolType; defaultValue = false }
            )
        ) { entry ->
            val args = entry.arguments
            ListaSolicitudesScreen(
                onAgregar = { navController.navigate("form/0") },
                onSeleccionar = { navController.navigate("detalle/$it") },
                onEscanear = { navController.navigate("qr") },
                onVolver = volver,
                estadoInicial = args?.getString("estado").orEmpty(),
                prioridadInicial = args?.getString("prioridad").orEmpty(),
                responsableInicial = args?.getString("responsable").orEmpty(),
                atrasadasInicial = args?.getBoolean("atrasadas") ?: false
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            DetalleSolicitudScreen(
                id = entry.arguments?.getInt("id") ?: 0,
                onEditar = { navController.navigate("form/$it") },
                onVolver = volver
            )
        }

        composable("qr") {
            QrScannerScreen(
                onEncontrado = { id ->
                    navController.navigate("detalle/$id") {
                        popUpTo("qr") { inclusive = true }
                    }
                },
                onVolver = volver
            )
        }

        composable("lector_qr") {
            LectorQrScreen(onVolver = volver)
        }

        composable(
            route = "form/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            SolicitudFormScreen(
                id = entry.arguments?.getInt("id") ?: 0,
                onGuardado = volver,
                onVolver = volver
            )
        }
    }
}
