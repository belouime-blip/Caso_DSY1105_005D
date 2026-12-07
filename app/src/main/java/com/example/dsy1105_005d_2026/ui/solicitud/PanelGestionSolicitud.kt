package com.example.dsy1105_005d_2026.ui.solicitud

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dsy1105_005d_2026.data.local.HistorialEntity
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.data.session.SesionManager
import com.example.dsy1105_005d_2026.ui.components.Etiqueta
import com.example.dsy1105_005d_2026.ui.components.SelectorOpciones
import com.example.dsy1105_005d_2026.ui.components.colorEstado
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.util.WhatsAppSimulado
import com.example.dsy1105_005d_2026.viewmodel.AvanceTecnico
import com.example.dsy1105_005d_2026.viewmodel.CambiosAdmin
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel

/**
 * Panel de gestión dentro del detalle. Cada perfil ve solo lo suyo:
 * - Administrador y técnico PREPARAN los cambios y los aplican con "Guardar" (con confirmación).
 *   Nada cambia al tocar una opción.
 * - Cliente: enviar borrador, responder información, confirmar, pedir reapertura y WhatsApp.
 */
@Composable
fun PanelGestionSolicitud(s: SolicitudEntity, vm: SolicitudViewModel) {
    when (SesionManager.rol) {
        Rol.ADMINISTRADOR -> PanelAdministrador(s, vm)
        Rol.TECNICO -> PanelTecnico(s, vm)
        Rol.CLIENTE -> PanelCliente(s, vm)
        Rol.SUPERVISOR -> PanelSupervisor()
        null -> Unit
    }
}

@Composable
private fun TarjetaSeccion(titulo: String, ayuda: String? = null, contenido: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold)
            if (ayuda != null) Text(ayuda, style = MaterialTheme.typography.bodySmall)
            contenido()
        }
    }
}

/** Lista de cambios pendientes + botones Descartar / Guardar y el diálogo de confirmación. */
@Composable
private fun BarraGuardar(
    cambios: List<String>,
    puedeGuardar: Boolean,
    textoGuardar: String,
    onDescartar: () -> Unit,
    onConfirmar: () -> Unit
) {
    var confirmar by remember { mutableStateOf(false) }

    // El resumen de cambios aparece/desaparece animado: retroalimentación de que hay algo por guardar
    AnimatedVisibility(visible = cambios.isNotEmpty(), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("Cambios sin guardar:", fontWeight = FontWeight.Bold)
            cambios.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onDescartar,
            enabled = cambios.isNotEmpty(),
            modifier = Modifier.weight(1f).height(48.dp)
        ) { Text("Descartar") }
        Button(
            onClick = { confirmar = true },
            enabled = cambios.isNotEmpty() && puedeGuardar,
            modifier = Modifier.weight(1f).height(48.dp)
        ) { Text(textoGuardar) }
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Confirmar cambios") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Se aplicarán estos cambios y quedarán en el historial:")
                    cambios.forEach { Text("• $it") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmar = false
                    onConfirmar()
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Volver") } }
        )
    }
}

@Composable
private fun CampoComentario(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    interno: Boolean? = null,
    onInterno: (Boolean) -> Unit = {}
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        minLines = 2,
        modifier = Modifier.fillMaxWidth()
    )
    if (interno != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = interno, onCheckedChange = onInterno)
            Text("Comentario interno (el cliente no lo ve)", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ============================================================ ADMINISTRADOR

@Composable
private fun PanelAdministrador(s: SolicitudEntity, vm: SolicitudViewModel) {
    val context = LocalContext.current
    val tecnicos by vm.tecnicos.collectAsState()
    val siguientes = SolicitudFlujo.siguientes(s.estado, Rol.ADMINISTRADOR).toList()
    val clasificable = SolicitudFlujo.puedeClasificar(s.estado)
    val asignable = SolicitudFlujo.puedeAsignar(s.estado)

    // Borrador de cambios: se reinicia cuando la solicitud se actualiza en Room
    val clave = s.fechaActualizacion
    var categoria by remember(clave) { mutableStateOf(s.categoria) }
    var prioridad by remember(clave) { mutableStateOf(s.prioridad) }
    var tecnico by remember(clave) { mutableStateOf(s.tecnicoCorreo) }
    var estado by remember(clave) { mutableStateOf(s.estado) }
    var motivo by remember(clave) { mutableStateOf("") }
    var comentario by remember(clave) { mutableStateOf("") }
    var interno by remember(clave) { mutableStateOf(true) }

    val asignaTecnico = !tecnico.isNullOrBlank() && tecnico != s.tecnicoCorreo
    fun nombreTecnico(correo: String?) =
        tecnicos.firstOrNull { it.correo == correo }?.let { "${it.nombre} ${it.apellido}" } ?: (correo ?: "Sin asignar")

    val cambios = buildList {
        if (categoria != s.categoria) add("Categoría: ${s.categoria} → $categoria")
        if (prioridad != s.prioridad) add("Prioridad: ${s.prioridad} → $prioridad")
        if (asignaTecnico) {
            add("Responsable: ${nombreTecnico(s.tecnicoCorreo)} → ${nombreTecnico(tecnico)}")
            if (s.estado != SolicitudFlujo.ASIGNADA) add("Estado: ${s.estado} → ${SolicitudFlujo.ASIGNADA}")
        } else if (estado != s.estado) add("Estado: ${s.estado} → $estado")
        if (comentario.isNotBlank()) add(if (interno) "Comentario interno" else "Comentario visible para el cliente")
    }
    val faltaMotivo = !asignaTecnico && SolicitudFlujo.requiereMotivo(estado) && motivo.isBlank()

    TarjetaSeccion(
        titulo = "Gestión del administrador",
        ayuda = "Prepara los cambios y presiona \"Guardar cambios\". Nada se aplica antes de confirmar."
    ) {
        if (!clasificable && siguientes.isEmpty()) {
            Text("La solicitud está ${s.estado.lowercase()}: ya no admite cambios. Puedes dejar un comentario.")
        }

        if (clasificable) {
            Text("1. Clasificar", fontWeight = FontWeight.Bold)
            SelectorOpciones("Categoría", categoria, SolicitudFlujo.categorias.map { it to it }, { categoria = it })
            SelectorOpciones("Prioridad", prioridad, SolicitudFlujo.prioridades.map { it to it }, { prioridad = it })
        }

        if (asignable) {
            HorizontalDivider()
            Text("2. Responsable", fontWeight = FontWeight.Bold)
            SelectorOpciones(
                etiqueta = if (s.tecnicoCorreo == null) "Asignar técnico" else "Reasignar técnico",
                valorMostrado = nombreTecnico(tecnico),
                opciones = tecnicos.map { it.correo to "${it.nombre} ${it.apellido} (${it.correo})" },
                onElegir = { tecnico = it; estado = s.estado }
            )
            if (asignaTecnico) {
                Text("Al guardar, el estado pasará a \"Asignada\".", style = MaterialTheme.typography.bodySmall)
            }
        }

        if (siguientes.isNotEmpty()) {
            HorizontalDivider()
            Text("3. Estado", fontWeight = FontWeight.Bold)
            SelectorOpciones(
                etiqueta = "Cambiar estado",
                valorMostrado = if (estado == s.estado) "${s.estado} (actual)" else estado,
                opciones = listOf(s.estado to "${s.estado} (sin cambio)") + siguientes.map { it to it },
                onElegir = { estado = it },
                habilitado = !asignaTecnico
            )
            AnimatedVisibility(visible = !asignaTecnico && SolicitudFlujo.requiereMotivo(estado)) {
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo de cancelación (obligatorio)") },
                    isError = faltaMotivo,
                    supportingText = { if (faltaMotivo) Text("Escribe el motivo para poder cancelar") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        HorizontalDivider()
        Text("Comentario de seguimiento", fontWeight = FontWeight.Bold)
        CampoComentario(comentario, { comentario = it }, "Comentario (opcional)", interno, { interno = it })

        BarraGuardar(
            cambios = cambios,
            puedeGuardar = !faltaMotivo,
            textoGuardar = "Guardar cambios",
            onDescartar = {
                categoria = s.categoria; prioridad = s.prioridad; tecnico = s.tecnicoCorreo
                estado = s.estado; motivo = ""; comentario = ""
            },
            onConfirmar = {
                vm.guardarGestionAdmin(
                    s.id,
                    CambiosAdmin(categoria, prioridad, tecnico, estado, motivo, comentario, interno)
                ) { Toast.makeText(context, "Cambios guardados", Toast.LENGTH_SHORT).show() }
            }
        )
    }
}

// ============================================================ TÉCNICO

@Composable
private fun PanelTecnico(s: SolicitudEntity, vm: SolicitudViewModel) {
    val context = LocalContext.current
    val siguientes = SolicitudFlujo.siguientes(s.estado, Rol.TECNICO).toList()

    val clave = s.fechaActualizacion
    var estado by remember(clave) { mutableStateOf(s.estado) }
    var comentario by remember(clave) { mutableStateOf("") }
    var resolucion by remember(clave) { mutableStateOf("") }
    var foto by remember(clave) { mutableStateOf<String?>(null) }
    var interno by remember(clave) { mutableStateOf(false) }
    val tomarFoto = rememberTomarFoto { foto = it }

    val faltaResolucion = SolicitudFlujo.requiereResolucion(estado) && resolucion.isBlank()
    val cambios = buildList {
        if (estado != s.estado) add("Estado: ${s.estado} → $estado")
        if (SolicitudFlujo.requiereResolucion(estado) && resolucion.isNotBlank()) add("Solución registrada")
        if (comentario.isNotBlank()) add(if (interno) "Avance interno" else "Avance visible para el cliente")
        if (foto != null) add("Foto de avance")
    }

    TarjetaSeccion(
        titulo = "Registro de avance",
        ayuda = "Completa lo que hiciste y presiona \"Guardar avance\"."
    ) {
        if (siguientes.isNotEmpty()) {
            SelectorOpciones(
                etiqueta = "Estado",
                valorMostrado = if (estado == s.estado) "${s.estado} (actual)" else estado,
                opciones = listOf(s.estado to "${s.estado} (sin cambio)") + siguientes.map { it to it },
                onElegir = { estado = it }
            )
        } else {
            Text(
                when (s.estado) {
                    SolicitudFlujo.RESUELTA -> "Resuelta: esperando la confirmación del cliente."
                    SolicitudFlujo.PENDIENTE_INFO -> "Esperando la información del cliente."
                    else -> "Estado actual: ${s.estado}. No tienes cambios de estado disponibles."
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        AnimatedVisibility(visible = SolicitudFlujo.requiereResolucion(estado)) {
            OutlinedTextField(
                value = resolucion,
                onValueChange = { resolucion = it },
                label = { Text("Solución aplicada (obligatoria)") },
                isError = faltaResolucion,
                supportingText = { if (faltaResolucion) Text("Describe la solución para marcarla como resuelta") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (!SolicitudFlujo.estaTerminada(s.estado)) {
            CampoComentario(comentario, { comentario = it }, "Avance o comentario", interno, { interno = it })
            OutlinedButton(onClick = tomarFoto, modifier = Modifier.fillMaxWidth()) {
                Text(if (foto == null) "Adjuntar foto de avance" else "Cambiar foto de avance")
            }
            foto?.let {
                AsyncImage(
                    model = it, contentDescription = "Foto de avance", contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp))
                )
                TextButton(onClick = { foto = null }) { Text("Quitar foto") }
            }

            BarraGuardar(
                cambios = cambios,
                puedeGuardar = !faltaResolucion,
                textoGuardar = "Guardar avance",
                onDescartar = { estado = s.estado; comentario = ""; resolucion = ""; foto = null },
                onConfirmar = {
                    vm.guardarAvanceTecnico(s.id, AvanceTecnico(estado, comentario, resolucion, foto, interno)) {
                        Toast.makeText(context, "Avance guardado", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

// ============================================================ CLIENTE

@Composable
private fun PanelCliente(s: SolicitudEntity, vm: SolicitudViewModel) {
    val context = LocalContext.current
    var verWhatsApp by remember { mutableStateOf(false) }
    var texto by remember(s.fechaActualizacion) { mutableStateOf("") }
    var accionPendiente by remember { mutableStateOf<Pair<String, String>?>(null) } // (estado nuevo, título)

    TarjetaSeccion(titulo = "Acciones") {
        when (s.estado) {
            SolicitudFlujo.BORRADOR -> {
                Text("Esta solicitud está guardada como borrador. Todavía no la recibe la empresa.")
                Button(
                    onClick = { accionPendiente = SolicitudFlujo.RECIBIDA to "Enviar solicitud" },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Enviar solicitud") }
            }

            SolicitudFlujo.PENDIENTE_INFO -> {
                Text("La empresa necesita más información para continuar.", fontWeight = FontWeight.Bold,
                    color = colorEstado(SolicitudFlujo.PENDIENTE_INFO))
                CampoComentario(texto, { texto = it }, "Escribe la información solicitada")
                Button(
                    onClick = { accionPendiente = SolicitudFlujo.EN_REVISION to "Enviar información" },
                    enabled = texto.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Enviar información") }
            }

            SolicitudFlujo.RESUELTA -> {
                Text("La empresa registró una solución. ¿Quedó resuelto?", fontWeight = FontWeight.Bold)
                s.resolucion?.let { Text("Solución: $it") }
                Button(
                    onClick = { accionPendiente = SolicitudFlujo.CERRADA to "Confirmar resolución" },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Sí, confirmar resolución") }
                CampoComentario(texto, { texto = it }, "Si no quedó resuelto, cuéntanos por qué")
                OutlinedButton(
                    onClick = { accionPendiente = SolicitudFlujo.EN_REVISION to "Solicitar reapertura" },
                    enabled = texto.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("No, solicitar reapertura") }
            }

            SolicitudFlujo.CERRADA -> {
                Text("La solicitud está cerrada. Si el problema volvió, puedes pedir la reapertura.")
                CampoComentario(texto, { texto = it }, "Motivo de la reapertura")
                OutlinedButton(
                    onClick = { accionPendiente = SolicitudFlujo.EN_REVISION to "Solicitar reapertura" },
                    enabled = texto.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Solicitar reapertura") }
            }

            SolicitudFlujo.CANCELADA -> {
                Text("La solicitud fue cancelada.")
                s.motivoCancelacion?.let { Text("Motivo: $it") }
            }

            else -> {
                Text("Puedes aportar antecedentes adicionales mientras se atiende tu solicitud.")
                CampoComentario(texto, { texto = it }, "Información adicional")
                Button(
                    onClick = {
                        vm.comentar(s.id, texto)
                        texto = ""
                        Toast.makeText(context, "Información enviada", Toast.LENGTH_SHORT).show()
                    },
                    enabled = texto.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Enviar información") }
            }
        }

        if (s.estado != SolicitudFlujo.BORRADOR) {
            HorizontalDivider()
            OutlinedButton(onClick = { verWhatsApp = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Compartir referencia por WhatsApp")
            }
        }
    }

    accionPendiente?.let { (nuevoEstado, titulo) ->
        AlertDialog(
            onDismissRequest = { accionPendiente = null },
            title = { Text(titulo) },
            text = { Text("La solicitud pasará a \"$nuevoEstado\" y quedará registrado en el historial.") },
            confirmButton = {
                TextButton(onClick = {
                    accionPendiente = null
                    vm.accionCliente(s.id, nuevoEstado, texto) {
                        Toast.makeText(context, "Listo: $titulo", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { accionPendiente = null }) { Text("Volver") } }
        )
    }

    if (verWhatsApp) {
        val mensaje = WhatsAppSimulado.mensaje(s)
        DialogoWhatsApp(
            mensaje = mensaje,
            onAbrirWhatsApp = {
                verWhatsApp = false
                WhatsAppSimulado.abrir(context, mensaje)
                vm.registrarWhatsApp(s.id, s.codigo, simulado = false)
            },
            onSimularEnvio = {
                verWhatsApp = false
                vm.registrarWhatsApp(s.id, s.codigo, simulado = true)
            },
            onCerrar = { verWhatsApp = false }
        )
    }
}

// ============================================================ SUPERVISOR

/** El supervisor audita: ve todo (incluidos los comentarios internos) pero no modifica nada. */
@Composable
private fun PanelSupervisor() {
    TarjetaSeccion(
        titulo = "Modo supervisión",
        ayuda = "Perfil de solo lectura: puedes revisar datos, responsables e historial completo, pero no modificar la solicitud."
    ) {}
}

// ============================================================ HISTORIAL

/** Historial cronológico: fecha, perfil, usuario, acción, estado anterior → nuevo y evidencia. */
@Composable
fun HistorialSolicitud(historial: List<HistorialEntity>) {
    TarjetaSeccion(titulo = "Historial (${historial.size})", ayuda = "Del más reciente al más antiguo.") {
        if (historial.isEmpty()) Text("Sin movimientos todavía", style = MaterialTheme.typography.bodySmall)
        historial.forEachIndexed { i, h ->
            if (i > 0) HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(h.accion, fontWeight = FontWeight.Bold)
                    if (h.interno) Etiqueta("Interno", Color(0xFF616161))
                }
                Text(
                    "${formatoFecha(h.fecha)} · ${h.perfil.ifEmpty { "-" }} · ${h.autor}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (h.estadoNuevo != null && h.estadoAnterior != h.estadoNuevo) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        h.estadoAnterior?.let { Etiqueta(it, colorEstado(it)); Text("→") }
                        Etiqueta(h.estadoNuevo, colorEstado(h.estadoNuevo))
                    }
                }
                if (h.texto.isNotBlank()) Text(h.texto)
                h.fotoUri?.let { foto ->
                    AsyncImage(
                        model = foto, contentDescription = "Evidencia", contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }
    }
}
