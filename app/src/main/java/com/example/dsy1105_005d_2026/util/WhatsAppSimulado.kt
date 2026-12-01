package com.example.dsy1105_005d_2026.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity

/**
 * Derivación por WhatsApp SIMULADA (según el caso: no hay integración con WhatsApp Business).
 * - Se arma un mensaje estructurado solo con datos de la solicitud (sin datos personales).
 * - Se abre WhatsApp con el mensaje ya escrito; el usuario decide si lo envía.
 * - O se "simula" el envío: queda registrado en el historial y se muestra un aviso local.
 */
object WhatsAppSimulado {
    const val PAQUETE_WHATSAPP = "com.whatsapp"

    /** Enlace ficticio de seguimiento (dominio reservado para ejemplos, no existe). */
    fun enlaceSeguimiento(codigo: String): String =
        "https://seguimiento.example.com/s/$codigo"

    /** Mensaje estructurado: código, título, categoría, estado y referencia de seguimiento. */
    fun mensaje(s: SolicitudEntity): String = buildString {
        appendLine("*Solicitud de servicio*")
        appendLine("Código: ${s.codigo}")
        appendLine("Título: ${s.titulo}")
        appendLine("Categoría: ${s.categoria}")
        appendLine("Estado: ${s.estado}")
        appendLine("Seguimiento: ${enlaceSeguimiento(s.codigo)}")
        append("(Mensaje de prueba con datos ficticios)")
    }

    /** Intent de texto dirigido a WhatsApp con el mensaje ya escrito. */
    fun intentWhatsApp(texto: String): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
        setPackage(PAQUETE_WHATSAPP)
    }

    /** Abre WhatsApp; si no está instalado (emulador), abre el selector para compartir. */
    fun abrir(context: Context, texto: String) {
        try {
            context.startActivity(intentWhatsApp(texto))
        } catch (e: ActivityNotFoundException) {
            val generico = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, texto)
            }
            context.startActivity(Intent.createChooser(generico, "Compartir referencia"))
        }
    }
}
