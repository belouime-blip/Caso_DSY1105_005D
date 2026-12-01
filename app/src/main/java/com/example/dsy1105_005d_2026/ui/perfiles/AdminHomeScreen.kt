package com.example.dsy1105_005d_2026.ui.perfiles

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel

/** Página del perfil ADMINISTRADOR: resumen general y acceso directo a cada grupo de solicitudes. */
@Composable
fun AdminHomeScreen(
    onVerSolicitudes: (FiltroInicio) -> Unit,
    onLectorQr: () -> Unit,
    onPerfil: () -> Unit,
    onGaleria: () -> Unit,
    onCerrarSesion: () -> Unit,
    vm: SolicitudViewModel = viewModel()
) {
    val solicitudes by vm.visibles.collectAsState()
    val tecnicos by vm.tecnicos.collectAsState()
    val nuevas = solicitudes.count { it.estado == SolicitudFlujo.RECIBIDA }

    PerfilHome(
        titulo = "Inicio · Administrador",
        rol = Rol.ADMINISTRADOR,
        opciones = listOf(
            OpcionHome("Nuevas por revisar ($nuevas)", "Solicitudes recibidas: clasificar, priorizar y asignar", Icons.Default.Inbox) {
                onVerSolicitudes(FiltroInicio(estado = SolicitudFlujo.RECIBIDA))
            },
            OpcionHome("Todas las solicitudes", "Buscar y filtrar por estado, prioridad, cliente o responsable", Icons.Default.Description) {
                onVerSolicitudes(FiltroInicio())
            },
            OpcionHome("Lector QR", "Escanear el código de una solicitud", Icons.Default.QrCodeScanner, onLectorQr),
            OpcionHome("Galería de evidencias", "Fotos guardadas en las solicitudes", Icons.Default.PhotoLibrary, onGaleria),
            OpcionHome("Mi perfil", "Ver y editar mis datos", Icons.Default.Person, onPerfil)
        ),
        onCerrarSesion = onCerrarSesion,
        contenidoExtra = {
            ResumenSolicitudes(
                titulo = "Resumen general",
                solicitudes = solicitudes,
                onAbrir = onVerSolicitudes,
                porPrioridad = true,
                tecnicos = tecnicos
            )
        }
    )
}
