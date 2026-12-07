package com.example.dsy1105_005d_2026.ui.solicitud

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.clip
import com.example.dsy1105_005d_2026.ui.components.BarraSuperior
import com.example.dsy1105_005d_2026.ui.components.CampoTexto
import com.example.dsy1105_005d_2026.ui.components.MensajeError
import com.example.dsy1105_005d_2026.ui.components.SelectorOpciones
import com.example.dsy1105_005d_2026.ui.theme.ColoresApp
import com.example.dsy1105_005d_2026.util.SolicitudFlujo
import com.example.dsy1105_005d_2026.util.Validaciones
import com.example.dsy1105_005d_2026.viewmodel.SolicitudViewModel
import java.io.File
import java.io.FileOutputStream

/** Tamaño en bytes del archivo elegido (null si el proveedor no lo informa). */
private fun tamanoArchivo(context: Context, uri: Uri): Long? =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
        if (c.moveToFirst() && !c.isNull(0)) c.getLong(0) else null
    }

@Composable
fun SolicitudFormScreen(
    id: Int,
    onGuardado: () -> Unit,
    onVolver: () -> Unit,
    vm: SolicitudViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current

    val tomarFoto = rememberTomarFoto { vm.onEvidenciaChange(it) }

    // Adjuntar una imagen existente: solo JPG/PNG/WEBP de hasta 5 MB. Se copia al almacenamiento privado.
    val selectorImagen = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val error = Validaciones.errorEvidencia(context.contentResolver.getType(uri), tamanoArchivo(context, uri))
            if (error != null) {
                vm.onEvidenciaError(error)
                return@rememberLauncherForActivityResult
            }
            runCatching {
                val carpeta = File(context.filesDir, "evidencias").apply { mkdirs() }
                val destino = File(carpeta, "adjunto_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { entrada ->
                    FileOutputStream(destino).use { salida -> entrada.copyTo(salida) }
                } ?: error("No se pudo leer el archivo seleccionado")
                vm.onEvidenciaChange(Uri.fromFile(destino).toString())
            }.onFailure {
                vm.onEvidenciaError("No se pudo adjuntar la imagen")
            }
        }
    }

    LaunchedEffect(id) { vm.cargar(id) }
    LaunchedEffect(state.guardadoExitosamente) {
        if (state.guardadoExitosamente) onGuardado()
    }

    val esBorrador = state.id == 0 || state.estado == SolicitudFlujo.BORRADOR

    MaterialTheme(colorScheme = ColoresApp) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                BarraSuperior(
                    titulo = if (id == 0) "Nueva solicitud" else "Editar solicitud",
                    onVolver = onVolver
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (state.codigo.isNotEmpty()) {
                    Text("Código: ${state.codigo}")
                    Text("Estado: ${state.estado}")
                    Text("Fecha: ${formatoFecha(state.fecha)}")
                }

                CampoTexto(state.titulo, vm::onTituloChange, "Título", state.tituloError)
                CampoTexto(state.descripcion, vm::onDescripcionChange, "Descripción (mínimo 10 caracteres)",
                    state.descripcionError, lineasMin = 3)

                SelectorOpciones(
                    etiqueta = "Categoría",
                    valorMostrado = state.categoria,
                    opciones = SolicitudFlujo.categorias.map { it to it },
                    onElegir = vm::onCategoriaChange,
                    error = state.categoriaError
                )
                SelectorOpciones(
                    etiqueta = "Servicio o activo relacionado",
                    valorMostrado = state.servicio,
                    opciones = SolicitudFlujo.servicios.map { it to it },
                    onElegir = vm::onServicioChange,
                    error = state.servicioError
                )

                OutlinedButton(onClick = tomarFoto, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.evidenciaUri == null) "Tomar foto de evidencia" else "Cambiar foto")
                }
                OutlinedButton(onClick = { selectorImagen.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Adjuntar imagen (JPG, PNG o WEBP, máx. 5 MB)")
                }
                AnimatedVisibility(visible = state.evidenciaError != null) {
                    MensajeError(state.evidenciaError.orEmpty())
                }

                // La vista previa de la foto aparece con una animación de entrada
                AnimatedVisibility(
                    visible = state.evidenciaUri != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    AsyncImage(
                        model = state.evidenciaUri,
                        contentDescription = "Evidencia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp).padding(top = 8.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    )
                }

                Button(
                    onClick = { vm.guardar(enviar = true) },
                    enabled = !state.guardando,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(50.dp)
                ) {
                    Text(
                        when {
                            state.guardando -> "Guardando..."
                            esBorrador -> "Enviar solicitud"
                            else -> "Guardar cambios"
                        }
                    )
                }
                if (esBorrador) {
                    OutlinedButton(
                        onClick = { vm.guardar(enviar = false) },
                        enabled = !state.guardando,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Guardar borrador")
                    }
                    Text(
                        "El borrador queda guardado solo para ti; la empresa lo recibe cuando lo envías.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
