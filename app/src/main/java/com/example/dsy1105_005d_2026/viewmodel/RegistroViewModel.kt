package com.example.dsy1105_005d_2026.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d_2026.data.local.UsuarioEntity
import com.example.dsy1105_005d_2026.data.model.Rol
import com.example.dsy1105_005d_2026.data.repository.AuthRepository
import com.example.dsy1105_005d_2026.data.repository.ResultadoRegistro
import com.example.dsy1105_005d_2026.util.Validaciones
import kotlinx.coroutines.launch

/** Estado del registro: un error por campo + un error general (por ejemplo, correo ya registrado). */
data class RegistroUiState(
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val clave: String = "",
    val direccion: String = "",
    val nombreError: String? = null,
    val apellidoError: String? = null,
    val correoError: String? = null,
    val claveError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class RegistroViewModel(
    private val repo: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(RegistroUiState())
        private set

    fun onNombreChange(v: String) { uiState = uiState.copy(nombre = v, nombreError = null, error = null) }
    fun onApellidoChange(v: String) { uiState = uiState.copy(apellido = v, apellidoError = null, error = null) }
    fun onCorreoChange(v: String) { uiState = uiState.copy(correo = v, correoError = null, error = null) }
    fun onClaveChange(v: String) { uiState = uiState.copy(clave = v, claveError = null, error = null) }
    fun onDireccionChange(v: String) { uiState = uiState.copy(direccion = v, error = null) }

    /** Valida cada campo por separado y crea un usuario con perfil CLIENTE en Room. */
    fun registrar(onRegistrado: () -> Unit) {
        val s = uiState
        val conErrores = s.copy(
            nombreError = if (!Validaciones.esNombreValido(s.nombre)) "Ingresa tu nombre (mínimo 2 letras)" else null,
            apellidoError = if (!Validaciones.esNombreValido(s.apellido)) "Ingresa tu apellido (mínimo 2 letras)" else null,
            correoError = if (!Validaciones.esCorreoValido(s.correo)) "Correo inválido (ej: nombre@correo.cl)" else null,
            claveError = if (!Validaciones.esClaveValida(s.clave)) "Mínimo 6 caracteres" else null
        )
        if (listOf(conErrores.nombreError, conErrores.apellidoError, conErrores.correoError, conErrores.claveError)
                .any { it != null }
        ) {
            uiState = conErrores
            return
        }

        uiState = s.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val resultado = repo.registrar(
                UsuarioEntity(
                    nombre = s.nombre.trim(),
                    apellido = s.apellido.trim(),
                    correo = s.correo,
                    clave = s.clave,
                    direccion = s.direccion.trim(),
                    rol = Rol.CLIENTE.name
                )
            )
            when (resultado) {
                is ResultadoRegistro.Exito -> {
                    uiState = uiState.copy(isLoading = false)
                    onRegistrado()
                }
                is ResultadoRegistro.Error -> {
                    uiState = uiState.copy(isLoading = false, error = resultado.mensaje)
                }
            }
        }
    }
}
