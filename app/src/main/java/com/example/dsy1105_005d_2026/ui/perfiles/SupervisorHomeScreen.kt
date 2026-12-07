package com.example.dsy1105_005d_2026.ui.perfiles

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel

/** Página del perfil SUPERVISOR: indicadores y consulta de todas las solicitudes, sin modificar. */
@Composable
fun SupervisorHomeScreen(
    onVerSolicitudes: (FiltroInicio) -> Unit,
    onPerfil: () -> Unit,
    onGaleria: () -> Unit,
    onCerrarSesion: () -> Unit,
    vm: SolicitudViewModel = viewModel()
) {
    val solicitudes by vm.visibles.collectAsState()
    val tecnicos by vm.tecnicos.collectAsState()
    val atrasadas = solicitudes.count { SolicitudFlujo.estaAtrasada(it) }

    PerfilHome(
        titulo = "Inicio · Supervisor",
        rol = Rol.SUPERVISOR,
        opciones = listOf(
            OpcionHome("Atrasadas ($atrasadas)", "Solicitudes fuera de plazo según su prioridad", Icons.Default.Warning) {
                onVerSolicitudes(FiltroInicio(atrasadas = true))
            },
            OpcionHome("Todas las solicitudes", "Consulta y filtros (solo lectura)", Icons.Default.Description) {
                onVerSolicitudes(FiltroInicio())
            },
            OpcionHome("Galería de evidencias", "Fotos guardadas en las solicitudes", Icons.Default.PhotoLibrary, onGaleria),
            OpcionHome("Mi perfil", "Ver y editar mis datos", Icons.Default.Person, onPerfil)
        ),
        onCerrarSesion = onCerrarSesion,
        contenidoExtra = {
            ResumenSolicitudes(
                titulo = "Indicadores generales",
                solicitudes = solicitudes,
                onAbrir = onVerSolicitudes,
                porPrioridad = true,
                tecnicos = tecnicos
            )
        }
    )
}
