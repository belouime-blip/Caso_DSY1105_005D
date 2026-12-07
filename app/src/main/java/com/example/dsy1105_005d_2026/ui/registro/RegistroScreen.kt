package com.example.dsy1105_005d_2026.ui.registro

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import com.example.dsy1105_005d_2026.ui.components.CampoTexto
import com.example.dsy1105_005d_2026.ui.components.MensajeError
import androidx.compose.foundation.background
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dsy1105_005d_2026.ui.theme.ColoresApp
import com.example.dsy1105_005d_2026.viewmodel.AppViewModelFactory
import com.example.dsy1105_005d_2026.viewmodel.RegistroViewModel

/** Registro de nuevos usuarios. Siempre crea un perfil CLIENTE. */
@Composable
fun RegistroScreen(
    onRegistrado: () -> Unit,
    onVolver: () -> Unit,
    vm: RegistroViewModel = viewModel(factory = AppViewModelFactory(LocalContext.current))
) {
    val state = vm.uiState
    val context = LocalContext.current

    MaterialTheme(colorScheme = ColoresApp) {
        androidx.compose.material3.Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { com.example.dsy1105_005d_2026.ui.components.BarraSuperior("Registro", onVolver) }
        ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Crear cuenta de cliente",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CampoTexto(state.nombre, vm::onNombreChange, "Nombre", state.nombreError)
                    CampoTexto(state.apellido, vm::onApellidoChange, "Apellido", state.apellidoError)
                    CampoTexto(state.correo, vm::onCorreoChange, "Correo", state.correoError)
                    CampoTexto(state.clave, vm::onClaveChange, "Contraseña (mínimo 6 caracteres)", state.claveError, esClave = true)
                    CampoTexto(state.direccion, vm::onDireccionChange, "Dirección (opcional)")

                    AnimatedVisibility(visible = state.error != null) {
                        MensajeError(state.error.orEmpty())
                    }

                    Button(
                        onClick = {
                            vm.registrar {
                                Toast.makeText(
                                    context,
                                    "Cuenta creada. Ya puedes iniciar sesión",
                                    Toast.LENGTH_LONG
                                ).show()
                                onRegistrado()
                            }
                        },
                        enabled = !state.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(if (state.isLoading) "Guardando..." else "Registrarme")
                    }
                }
            }
        }
    }
}
}
