package com.example.dsy1105_005d_2026.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_005d_2026.util.SolicitudFlujo

/**
 * Barra superior común de la app (color institucional).
 * Si se entrega [onVolver] muestra la flecha para regresar a la pantalla anterior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/** Lista desplegable. [opciones] son pares (valor, texto a mostrar). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorOpciones(
    etiqueta: String,
    valorMostrado: String,
    opciones: List<Pair<String, String>>,
    onElegir: (String) -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    error: String? = null
) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = abierto && habilitado,
        onExpandedChange = { if (habilitado) abierto = !abierto },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = valorMostrado,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(etiqueta) },
            isError = error != null,
            supportingText = if (error != null) ({ Text(error) }) else null,
            trailingIcon = {
                if (error != null) IconoError(error) else ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = abierto && habilitado, onDismissRequest = { abierto = false }) {
            opciones.forEach { (valor, texto) ->
                DropdownMenuItem(
                    text = { Text(texto) },
                    onClick = {
                        onElegir(valor)
                        abierto = false
                    }
                )
            }
        }
    }
}

/**
 * Campo de texto estándar del formulario: si [error] no es null el borde queda rojo,
 * aparece el ícono de error al final y el mensaje debajo del campo.
 * La validación NO se hace aquí: el ViewModel calcula [error] y la pantalla solo lo muestra.
 */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String? = null,
    modifier: Modifier = Modifier,
    esClave: Boolean = false,
    soloLectura: Boolean = false,
    lineasMin: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        trailingIcon = if (error != null) ({ IconoError(error) }) else null,
        visualTransformation = if (esClave) androidx.compose.ui.text.input.PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None,
        readOnly = soloLectura,
        singleLine = lineasMin == 1,
        minLines = lineasMin,
        modifier = modifier.fillMaxWidth()
    )
}

/** Ícono rojo de error para el final de un campo; no dibuja nada si no hay error. */
@Composable
fun IconoError(error: String?) {
    if (error != null) {
        Icon(Icons.Default.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
    }
}

/** Mensaje de error con ícono (retroalimentación visual del formulario). */
@Composable
fun MensajeError(texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp))
        Text(texto, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold)
    }
}

/** Mensaje de éxito con ícono verde. */
@Composable
fun MensajeExito(texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32),
            modifier = Modifier.size(18.dp))
        Text(texto, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

/** Color de fondo de cada estado: diferenciación visual pedida en el caso. */
fun colorEstado(estado: String): Color = when (estado) {
    SolicitudFlujo.BORRADOR -> Color(0xFF9E9E9E)
    SolicitudFlujo.RECIBIDA -> Color(0xFF1565C0)
    SolicitudFlujo.EN_REVISION -> Color(0xFF6A1B9A)
    SolicitudFlujo.PENDIENTE_INFO -> Color(0xFFEF6C00)
    SolicitudFlujo.ASIGNADA -> Color(0xFF00838F)
    SolicitudFlujo.EN_PROCESO -> Color(0xFF2E7D32)
    SolicitudFlujo.RESUELTA -> Color(0xFF558B2F)
    SolicitudFlujo.CERRADA -> Color(0xFF424242)
    SolicitudFlujo.CANCELADA -> Color(0xFFB71C1C)
    else -> Color(0xFF616161)
}

fun colorPrioridad(prioridad: String): Color = when (prioridad) {
    "Urgente" -> Color(0xFFB71C1C)
    "Alta" -> Color(0xFFE65100)
    "Media" -> Color(0xFF1565C0)
    else -> Color(0xFF616161)
}

/** Etiqueta pequeña con color (estado, prioridad, "Atrasada", "Interno"...). */
@Composable
fun Etiqueta(texto: String, color: Color, modifier: Modifier = Modifier) {
    // Si cambia el estado, el color pasa suavemente al nuevo en vez de saltar
    val colorAnimado by androidx.compose.animation.animateColorAsState(color, label = "colorEtiqueta")
    Text(
        text = texto,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(colorAnimado, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

/** Etiqueta + valor, usado en los detalles. */
@Composable
fun Dato(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
