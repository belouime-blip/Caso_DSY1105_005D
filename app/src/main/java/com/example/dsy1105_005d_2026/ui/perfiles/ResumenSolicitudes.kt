package com.example.dsy1105_005d_2026.ui.perfiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.data.local.UsuarioEntity
import com.example.dsy1105_005d_2026.ui.components.Etiqueta
import com.example.dsy1105_005d_2026.ui.components.colorEstado
import com.example.dsy1105_005d_2026.ui.components.colorPrioridad
import com.example.dsy1105_005d_2026.util.SolicitudFlujo

/** Filtro con el que se abre la lista al tocar un número del resumen. */
data class FiltroInicio(
    val estado: String = "",
    val prioridad: String = "",
    val responsable: String = "",
    val atrasadas: Boolean = false
)

/**
 * Resumen del trabajo con cantidades que coinciden con lo guardado en Room.
 * Cada fila se puede tocar para abrir la lista ya filtrada.
 */
@Composable
fun ResumenSolicitudes(
    titulo: String,
    solicitudes: List<SolicitudEntity>,
    onAbrir: (FiltroInicio) -> Unit,
    porPrioridad: Boolean = false,
    tecnicos: List<UsuarioEntity>? = null
) {
    val atrasadas = solicitudes.count { SolicitudFlujo.estaAtrasada(it) }
    val pendientesInfo = solicitudes.count { it.estado == SolicitudFlujo.PENDIENTE_INFO }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "$titulo (${solicitudes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Toca una fila para ver esas solicitudes.", style = MaterialTheme.typography.bodySmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Indicador("Atrasadas", atrasadas, Color(0xFFB71C1C), Modifier.weight(1f)) {
                    onAbrir(FiltroInicio(atrasadas = true))
                }
                Indicador("Esperan info.", pendientesInfo, colorEstado(SolicitudFlujo.PENDIENTE_INFO), Modifier.weight(1f)) {
                    onAbrir(FiltroInicio(estado = SolicitudFlujo.PENDIENTE_INFO))
                }
            }

            Seccion("Por estado")
            SolicitudFlujo.todosLosEstados.forEach { estado ->
                FilaResumen(estado, solicitudes.count { it.estado == estado }, colorEstado(estado)) {
                    onAbrir(FiltroInicio(estado = estado))
                }
            }

            if (porPrioridad) {
                Seccion("Por prioridad")
                SolicitudFlujo.prioridades.reversed().forEach { p ->
                    FilaResumen(p, solicitudes.count { it.prioridad == p }, colorPrioridad(p)) {
                        onAbrir(FiltroInicio(prioridad = p))
                    }
                }
            }

            if (tecnicos != null) {
                Seccion("Por responsable")
                tecnicos.forEach { t ->
                    FilaResumen(
                        "${t.nombre} ${t.apellido}",
                        solicitudes.count { it.tecnicoCorreo.equals(t.correo, ignoreCase = true) },
                        MaterialTheme.colorScheme.primary
                    ) { onAbrir(FiltroInicio(responsable = t.correo)) }
                }
                Text(
                    "Sin asignar: ${solicitudes.count { it.tecnicoCorreo == null }}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun Seccion(texto: String) {
    HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
    Text(texto, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun Indicador(texto: String, cantidad: Int, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("$cantidad", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
            Text(texto, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FilaResumen(texto: String, cantidad: Int, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Etiqueta(texto, color)
        Text("$cantidad", fontWeight = FontWeight.Bold)
    }
}
