package com.example.dsy1105_005d_2026.ui.solicitud

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.data.session.SesionManager
import com.example.dsy1105_005d_2026.ui.components.BarraSuperior
import com.example.dsy1105_005d_2026.ui.components.Dato
import com.example.dsy1105_005d_2026.ui.components.Etiqueta
import com.example.dsy1105_005d_2026.ui.components.colorEstado
import com.example.dsy1105_005d_2026.ui.components.colorPrioridad
import com.example.dsy1105_005d_2026.ui.theme.ColoresApp
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel
import kotlinx.coroutines.flow.map

/** Envuelve el resultado de Room para distinguir "cargando" (null) de "no existe" (solicitud = null). */
private class Resultado(val solicitud: SolicitudEntity?)

@Composable
fun DetalleSolicitudScreen(
    id: Int,
    onEditar: (Int) -> Unit,
    onVolver: () -> Unit,
    vm: SolicitudViewModel = viewModel()
) {
    val resultado by remember(id) { vm.observar(id).map { Resultado(it) } }
        .collectAsState(initial = null)
    val historial by remember(id) { vm.historial(id) }.collectAsState(initial = emptyList())
    val usuario by SesionManager.usuario.collectAsState()

    val actual = resultado
    val s = actual?.solicitud
    // Control de acceso: el cliente solo ve las suyas y el técnico solo las asignadas
    val visible = s != null && SolicitudFlujo.visiblesPara(listOf(s), usuario).isNotEmpty()
    val editable = visible && SolicitudFlujo.puedeEditar(s!!.estado, SesionManager.rol)

    MaterialTheme(colorScheme = ColoresApp) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                BarraSuperior(titulo = s?.codigo ?: "Detalle de solicitud", onVolver = onVolver) {
                    if (editable) IconButton(onClick = { onEditar(s!!.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                }
            }
        ) { padding ->
            when {
                actual == null -> Mensaje(padding) { CircularProgressIndicator() }
                s == null -> Mensaje(padding) { Text("La solicitud no existe.") }
                !visible -> Mensaje(padding) { Text("No tienes acceso a esta solicitud.") }
                else -> Contenido(s, historial, vm, padding)
            }
        }
    }
}

@Composable
private fun Contenido(
    s: SolicitudEntity,
    historial: List<com.example.dsy1105_005d_2026.data.local.HistorialEntity>,
    vm: SolicitudViewModel,
    padding: PaddingValues
) {
    val qr = remember(s.codigo) { generarQr(s.codigo).asImageBitmap() }
    val ultimaActualizacion = maxOf(s.fechaActualizacion, historial.firstOrNull()?.fecha ?: 0L, s.fecha)
    val atrasada = SolicitudFlujo.estaAtrasada(s)

    Column(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------- Resumen de la solicitud ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    s.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Etiqueta(s.estado, colorEstado(s.estado))
                    Etiqueta("Prioridad ${s.prioridad}", colorPrioridad(s.prioridad))
                    if (atrasada) Etiqueta("Atrasada", Color(0xFFB71C1C))
                }
                Dato("Responsable", s.tecnicoCorreo ?: "Sin asignar")
                Dato("Cliente", s.clienteCorreo.ifEmpty { "-" })
                Dato("Categoría · Servicio", "${s.categoria} · ${s.servicio}")
                Dato("Creada", formatoFecha(s.fecha))
                Dato("Última actualización", formatoFecha(ultimaActualizacion))
                if (atrasada) {
                    Dato("Plazo", "Superó ${SolicitudFlujo.diasLimite(s.prioridad)} día(s) para prioridad ${s.prioridad}")
                }
                Dato("Descripción", s.descripcion)
                s.resolucion?.let { Dato("Solución", it) }
                s.fechaResolucion?.let { Dato("Fecha de resolución", formatoFecha(it)) }
                s.motivoCancelacion?.let { Dato("Motivo de cancelación", it) }
            }
        }

        // ---------- Gestión según el perfil ----------
        PanelGestionSolicitud(s = s, vm = vm)

        // ---------- Evidencia inicial ----------
        s.evidenciaUri?.let {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Evidencia", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    AsyncImage(
                        model = it,
                        contentDescription = "Evidencia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        // ---------- Historial ----------
        HistorialSolicitud(historial)

        // ---------- QR ----------
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Código QR de seguimiento", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Image(bitmap = qr, contentDescription = "QR de ${s.codigo}", modifier = Modifier.size(200.dp))
            }
        }
    }
}

@Composable
private fun Mensaje(padding: PaddingValues, contenido: @Composable () -> Unit) {
    Box(
        modifier = Modifier.padding(padding).fillMaxSize(),
        contentAlignment = Alignment.Center
    ) { contenido() }
}
