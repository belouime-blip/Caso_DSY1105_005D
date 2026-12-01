package com.example.dsy1105_005d_2026.ui.solicitud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Vista previa del mensaje estructurado que se compartiría por WhatsApp.
 * "Abrir WhatsApp" abre la app con el texto; "Simular envío" lo registra sin salir de la app.
 */
@Composable
fun DialogoWhatsApp(
    mensaje: String,
    onAbrirWhatsApp: () -> Unit,
    onSimularEnvio: () -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Compartir por WhatsApp") },
        text = {
            Column {
                Text(
                    "Vista previa del mensaje (simulado):",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .background(Color(0xFFDCF8C6), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onAbrirWhatsApp) { Text("Abrir WhatsApp") }
        },
        dismissButton = {
            Column {
                TextButton(onClick = onSimularEnvio) { Text("Simular envío") }
                TextButton(onClick = onCerrar) { Text("Cerrar") }
            }
        }
    )
}
