package com.example.dsy1105_005d_2026.ui.login

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dsy1105_005d_2026.ui.components.BarraSuperior
import com.example.dsy1105_005d_2026.ui.components.CampoTexto
import com.example.dsy1105_005d_2026.ui.theme.ColoresApp
import com.example.dsy1105_005d_2026.viewmodel.AppViewModelFactory
import com.example.dsy1105_005d_2026.viewmodel.RecuperarClaveViewModel

/** Recuperar contraseña en 2 pasos (correo → código + nueva clave). El cambio de paso es animado. */
@Composable
fun RecuperarClaveScreen(
    onVolver: () -> Unit,
    vm: RecuperarClaveViewModel = viewModel(factory = AppViewModelFactory(LocalContext.current))
) {
    val state = vm.uiState
    val context = LocalContext.current

    LaunchedEffect(state.listo) {
        if (state.listo) {
            Toast.makeText(context, "Contraseña actualizada. Ya puedes iniciar sesión", Toast.LENGTH_LONG).show()
            onVolver()
        }
    }

    MaterialTheme(colorScheme = ColoresApp) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { BarraSuperior("Recuperar contraseña", onVolver) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Paso ${state.paso} de 2",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    // Transición deslizante entre el paso 1 y el paso 2
                    AnimatedContent(
                        targetState = state.paso,
                        transitionSpec = {
                            (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
                        },
                        label = "pasoRecuperacion"
                    ) { paso ->
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (paso == 1) {
                                Text("Escribe el correo de tu cuenta y te enviaremos un código de 6 dígitos.")
                                CampoTexto(state.correo, vm::onCorreoChange, "Correo", state.correoError)
                                Button(
                                    onClick = vm::solicitarCodigo,
                                    enabled = !state.cargando,
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) { Text(if (state.cargando) "Enviando..." else "Enviar código") }
                            } else {
                                Text("Enviamos un código a ${state.correo}. Revisa la notificación.")
                                AnimatedVisibility(visible = state.codigoDemo != null) {
                                    Text(
                                        "Código de demostración (envío simulado): ${state.codigoDemo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                CampoTexto(state.codigo, vm::onCodigoChange, "Código de 6 dígitos", state.codigoError)
                                CampoTexto(state.nuevaClave, vm::onNuevaClaveChange, "Nueva contraseña", state.claveError, esClave = true)
                                CampoTexto(state.confirmarClave, vm::onConfirmarChange, "Repite la contraseña", state.confirmarError, esClave = true)
                                Button(
                                    onClick = vm::cambiarClave,
                                    enabled = !state.cargando,
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) { Text(if (state.cargando) "Guardando..." else "Cambiar contraseña") }
                                TextButton(onClick = vm::solicitarCodigo, modifier = Modifier.fillMaxWidth()) {
                                    Text("Reenviar código")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
