package com.example.dsy1105_005d_2026.ui.perfiles

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel

/** Página del perfil TÉCNICO: sus solicitudes asignadas, separadas por lo que hay que hacer. */
@Composable
fun TecnicoHomeScreen(
    onVerSolicitudes: (FiltroInicio) -> Unit,
    onLectorQr: () -> Unit,
    onPerfil: () -> Unit,
    onGaleria: () -> Unit,
    onCerrarSesion: () -> Unit,
    vm: SolicitudViewModel = viewModel()
) {
    val solicitudes by vm.visibles.collectAsState()
    val porIniciar = solicitudes.count { it.estado == SolicitudFlujo.ASIGNADA }
    val enProceso = solicitudes.count { it.estado == SolicitudFlujo.EN_PROCESO }

    PerfilHome(
        titulo = "Inicio · Técnico",
        rol = Rol.TECNICO,
        opciones = listOf(
            OpcionHome("Por iniciar ($porIniciar)", "Asignadas que todavía no comienzas", Icons.Default.PlayArrow) {
                onVerSolicitudes(FiltroInicio(estado = SolicitudFlujo.ASIGNADA))
            },
            OpcionHome("En proceso ($enProceso)", "Registrar avances, evidencias y la solución", Icons.Default.Build) {
                onVerSolicitudes(FiltroInicio(estado = SolicitudFlujo.EN_PROCESO))
            },
            OpcionHome("Todas mis asignadas", "Historial completo de tus solicitudes", Icons.Default.Build) {
                onVerSolicitudes(FiltroInicio())
            },
            OpcionHome("Lector QR", "Escanear el código de una solicitud", Icons.Default.QrCodeScanner, onLectorQr),
            OpcionHome("Galería de evidencias", "Fotos guardadas en las solicitudes", Icons.Default.PhotoLibrary, onGaleria),
            OpcionHome("Mi perfil", "Ver y editar mis datos", Icons.Default.Person, onPerfil)
        ),
        onCerrarSesion = onCerrarSesion,
        contenidoExtra = {
            ResumenSolicitudes(
                titulo = "Mis asignadas",
                solicitudes = solicitudes,
                onAbrir = onVerSolicitudes,
                porPrioridad = true
            )
        }
    )
}
