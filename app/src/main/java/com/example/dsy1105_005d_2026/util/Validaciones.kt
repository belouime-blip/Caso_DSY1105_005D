package com.example.dsy1105_005d_2026.util

/** Validaciones simples de formularios (kotlin puro, sin Android). */
object Validaciones {
    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun esCorreoValido(correo: String): Boolean = regexCorreo.matches(correo.trim())

    fun esClaveValida(clave: String): Boolean = clave.length >= 6

    fun esNombreValido(texto: String): Boolean = texto.trim().length >= 2

    /** Formatos de evidencia permitidos (solo imágenes de prueba). */
    val tiposEvidencia = setOf("image/jpeg", "image/png", "image/webp")

    /** Tamaño máximo de una evidencia: 5 MB. */
    const val TAMANO_MAX_EVIDENCIA: Long = 5L * 1024 * 1024

    /** Devuelve el error a mostrar, o null si el archivo se puede adjuntar. */
    fun errorEvidencia(tipo: String?, tamanoBytes: Long?): String? = when {
        tipo == null || tipo !in tiposEvidencia -> "Formato no permitido. Usa JPG, PNG o WEBP"
        tamanoBytes != null && tamanoBytes > TAMANO_MAX_EVIDENCIA -> "La imagen supera el máximo de 5 MB"
        else -> null
    }
}
