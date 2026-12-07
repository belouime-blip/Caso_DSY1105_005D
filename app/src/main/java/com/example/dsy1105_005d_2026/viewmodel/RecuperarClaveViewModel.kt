package com.example.dsy1105_005d_2026.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dsy1105_005d_2026.data.repository.AuthRepository
import com.example.dsy1105_005d_2026.util.Validaciones
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Estado de "Recuperar contraseña" en 2 pasos:
 * 1) el usuario escribe su correo y recibe un código (simulado con un aviso local, no hay servidor de correo);
 * 2) escribe el código y la nueva contraseña (dos veces).
 */
data class RecuperarClaveUiState(
    val paso: Int = 1,
    val correo: String = "",
    val codigo: String = "",
    val nuevaClave: String = "",
    val confirmarClave: String = "",
    val correoError: String? = null,
    val codigoError: String? = null,
    val claveError: String? = null,
    val confirmarError: String? = null,
    val codigoDemo: String? = null,      // se muestra en pantalla por si el emulador bloquea las notificaciones
    val cargando: Boolean = false,
    val listo: Boolean = false
)

class RecuperarClaveViewModel(
    private val repo: AuthRepository,
    private val generarCodigo: () -> String = { Random.nextInt(100000, 1000000).toString() },
    private val enviarCodigo: (correo: String, codigo: String) -> Unit = { _, _ -> }
) : ViewModel() {

    var uiState by mutableStateOf(RecuperarClaveUiState())
        private set

    private var codigoEnviado: String? = null

    fun onCorreoChange(v: String) { uiState = uiState.copy(correo = v, correoError = null) }
    fun onCodigoChange(v: String) { uiState = uiState.copy(codigo = v.filter { it.isDigit() }.take(6), codigoError = null) }
    fun onNuevaClaveChange(v: String) { uiState = uiState.copy(nuevaClave = v, claveError = null) }
    fun onConfirmarChange(v: String) { uiState = uiState.copy(confirmarClave = v, confirmarError = null) }

    /** Paso 1: valida el correo, comprueba que la cuenta exista y "envía" el código. */
    fun solicitarCodigo() {
        val s = uiState
        if (!Validaciones.esCorreoValido(s.correo)) {
            uiState = s.copy(correoError = "Correo inválido (ej: nombre@correo.cl)")
            return
        }
        uiState = s.copy(cargando = true)
        viewModelScope.launch {
            repo.sembrarUsuariosDemo() // por si se abre antes del primer login
            val existe = repo.usuarioPorCorreo(s.correo) != null
            if (!existe) {
                uiState = uiState.copy(cargando = false, correoError = "No existe una cuenta con ese correo")
                return@launch
            }
            val codigo = generarCodigo()
            codigoEnviado = codigo
            enviarCodigo(s.correo.trim(), codigo)
            uiState = uiState.copy(cargando = false, paso = 2, codigoDemo = codigo)
        }
    }

    /** Paso 2: valida código y contraseñas campo por campo y guarda la nueva clave en Room. */
    fun cambiarClave() {
        val s = uiState
        val conErrores = s.copy(
            codigoError = when {
                s.codigo.length != 6 -> "El código tiene 6 dígitos"
                s.codigo != codigoEnviado -> "Código incorrecto"
                else -> null
            },
            claveError = if (!Validaciones.esClaveValida(s.nuevaClave)) "Mínimo 6 caracteres" else null,
            confirmarError = if (s.confirmarClave != s.nuevaClave) "Las contraseñas no coinciden" else null
        )
        if (listOf(conErrores.codigoError, conErrores.claveError, conErrores.confirmarError).any { it != null }) {
            uiState = conErrores
            return
        }
        uiState = s.copy(cargando = true)
        viewModelScope.launch {
            val ok = repo.cambiarClave(s.correo, s.nuevaClave)
            uiState = if (ok) uiState.copy(cargando = false, listo = true)
            else uiState.copy(cargando = false, paso = 1, correoError = "No existe una cuenta con ese correo")
        }
    }
}
