package com.example.dsy1105_005d_2026.ui.solicitud

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.data.session.SesionManager
import com.example.dsy1105_005d_2026.ui.components.BarraSuperior
import com.example.dsy1105_005d_2026.ui.components.Etiqueta
import com.example.dsy1105_005d_2026.ui.components.colorEstado
import com.example.dsy1105_005d_2026.ui.components.colorPrioridad
import com.example.dsy1105_005d_2026.ui.theme.ColoresApp
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel

/**
 * Lista de solicitudes (cada perfil ve solo las suyas). Tiene búsqueda y filtros por
 * categoría, estado, prioridad, cliente, responsable y atrasadas.
 * Los filtros iniciales llegan desde el panel de inicio (por ejemplo, al tocar "Atrasadas").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSolicitudesScreen(
    onAgregar: () -> Unit,
    onSeleccionar: (Int) -> Unit,
    onEscanear: () -> Unit,
    onVolver: () -> Unit,
    estadoInicial: String = "",
    prioridadInicial: String = "",
    responsableInicial: String = "",
    atrasadasInicial: Boolean = false,
    vm: SolicitudViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        vm.aplicarFiltrosIniciales(estadoInicial, prioridadInicial, responsableInicial, atrasadasInicial)
    }

    val rol = SesionManager.rol
    val solicitudes by vm.solicitudes.collectAsState()
    val visibles by vm.visibles.collectAsState()
    val filtros by vm.filtros.collectAsState()
    val tecnicos by vm.tecnicos.collectAsState()

    val titulo = when (rol) {
        Rol.ADMINISTRADOR -> "Gestión de solicitudes"
        Rol.TECNICO -> "Mis asignadas"
        Rol.SUPERVISOR -> "Supervisión de solicitudes"
        else -> "Mis solicitudes"
    }
    val estadosFiltro = if (rol == Rol.CLIENTE) listOf(SolicitudFlujo.BORRADOR) + SolicitudFlujo.todosLosEstados
    else SolicitudFlujo.todosLosEstados

    MaterialTheme(colorScheme = ColoresApp) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                BarraSuperior(titulo = titulo, onVolver = onVolver) {
                    IconButton(onClick = onEscanear) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Buscar por QR")
                    }
                }
            },
            floatingActionButton = {
                if (rol == Rol.CLIENTE) FloatingActionButton(
                    onClick = onAgregar,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva solicitud")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = filtros.texto,
                    onValueChange = { t -> vm.actualizarFiltros { it.copy(texto = t) } },
                    label = { Text("Buscar por título o código") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                // ---------- Filtros ----------
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = filtros.soloAtrasadas,
                        onClick = { vm.actualizarFiltros { it.copy(soloAtrasadas = !it.soloAtrasadas) } },
                        label = { Text("Atrasadas") }
                    )
                    ChipFiltro("Estado", filtros.estado, estadosFiltro.map { it to it }) { v ->
                        vm.actualizarFiltros { it.copy(estado = v) }
                    }
                    ChipFiltro("Prioridad", filtros.prioridad, SolicitudFlujo.prioridades.map { it to it }) { v ->
                        vm.actualizarFiltros { it.copy(prioridad = v) }
                    }
                    ChipFiltro("Categoría", filtros.categoria, SolicitudFlujo.categorias.map { it to it }) { v ->
                        vm.actualizarFiltros { it.copy(categoria = v) }
                    }
                    if (rol == Rol.ADMINISTRADOR || rol == Rol.SUPERVISOR) {
                        val clientes = visibles.map { it.clienteCorreo }.filter { it.isNotBlank() }.distinct().sorted()
                        ChipFiltro("Cliente", filtros.cliente, clientes.map { it to it }) { v ->
                            vm.actualizarFiltros { it.copy(cliente = v) }
                        }
                        ChipFiltro(
                            "Responsable", filtros.responsable,
                            tecnicos.map { it.correo to "${it.nombre} ${it.apellido}" }
                        ) { v -> vm.actualizarFiltros { it.copy(responsable = v) } }
                    }
                    if (filtros.hayFiltrosActivos) {
                        AssistChip(onClick = vm::limpiarFiltros, label = { Text("Limpiar") })
                    }
                }

                Text(
                    "${solicitudes.size} de ${visibles.size} solicitudes",
                    style = MaterialTheme.typography.labelMedium
                )

                if (solicitudes.isEmpty()) {
                    Text(
                        if (visibles.isEmpty()) "No hay solicitudes" else "Ninguna solicitud coincide con los filtros",
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(solicitudes, key = { it.id }) { s ->
                            val atrasada = SolicitudFlujo.estaAtrasada(s)
                            Card(
                                onClick = { onSeleccionar(s.id) },
                                // animateItem: las tarjetas se reacomodan con animación al filtrar
                                modifier = Modifier
                                    .animateItem()
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Row(modifier = Modifier.padding(14.dp)) {
                                    s.evidenciaUri?.let {
                                        AsyncImage(
                                            model = it,
                                            contentDescription = "Evidencia",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(Modifier.width(12.dp))
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            s.codigo,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(s.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Etiqueta(s.estado, colorEstado(s.estado))
                                            Etiqueta(s.prioridad, colorPrioridad(s.prioridad))
                                            if (atrasada) Etiqueta("Atrasada", Color(0xFFB71C1C))
                                        }
                                        Text(s.categoria, style = MaterialTheme.typography.bodyMedium)
                                        if (rol == Rol.ADMINISTRADOR || rol == Rol.SUPERVISOR) {
                                            Text(
                                                "Cliente: ${s.clienteCorreo} · Responsable: ${s.tecnicoCorreo ?: "sin asignar"}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Text(formatoFecha(s.fecha), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Chip con menú desplegable: muestra "Etiqueta: valor" y permite volver a "Todos". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChipFiltro(
    etiqueta: String,
    valor: String,
    opciones: List<Pair<String, String>>,
    onElegir: (String) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    val texto = opciones.firstOrNull { it.first == valor }?.second ?: valor
    Box {
        FilterChip(
            selected = valor.isNotEmpty(),
            onClick = { abierto = true },
            label = { Text(if (valor.isEmpty()) etiqueta else "$etiqueta: $texto") },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
        )
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            DropdownMenuItem(text = { Text("Todos") }, onClick = { onElegir(""); abierto = false })
            opciones.forEach { (v, t) ->
                DropdownMenuItem(text = { Text(t) }, onClick = { onElegir(v); abierto = false })
            }
        }
    }
}
