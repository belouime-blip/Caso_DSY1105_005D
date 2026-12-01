package com.example.dsy1105_005d_2026

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasText
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.ui.solicitud.DialogoWhatsApp
import com.example.dsy1105_005d_2026.util.WhatsAppSimulado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Derivación por WhatsApp simulada: mensaje estructurado, Intent y diálogo de vista previa. */
class WhatsAppSimuladoTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val solicitud = SolicitudEntity(
        id = 1,
        codigo = "SOL-TEST0001",
        titulo = "Sitio web caído",
        descripcion = "La página principal no carga desde la mañana",
        categoria = "Soporte",
        servicio = "Soporte técnico",
        evidenciaUri = null,
        estado = "Recibida",
        fecha = 0L,
        clienteCorreo = "cliente@duoc.cl"
    )

    @Test
    fun el_mensaje_trae_codigo_titulo_categoria_y_enlace_sin_datos_personales() {
        val mensaje = WhatsAppSimulado.mensaje(solicitud)

        assertTrue(mensaje.contains("Código: SOL-TEST0001"))
        assertTrue(mensaje.contains("Título: Sitio web caído"))
        assertTrue(mensaje.contains("Categoría: Soporte"))
        assertTrue(mensaje.contains("https://seguimiento.example.com/s/SOL-TEST0001"))
        assertFalse(mensaje.contains("cliente@duoc.cl"))
    }

    @Test
    fun el_intent_va_dirigido_a_whatsapp_con_el_texto() {
        val intent = WhatsAppSimulado.intentWhatsApp("hola")

        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("com.whatsapp", intent.`package`)
        assertEquals("hola", intent.getStringExtra(Intent.EXTRA_TEXT))
    }

    @Test
    fun el_dialogo_muestra_la_vista_previa_y_simula_el_envio() {
        var simulado = false
        val mensaje = WhatsAppSimulado.mensaje(solicitud)

        composeRule.setContent {
            DialogoWhatsApp(
                mensaje = mensaje,
                onAbrirWhatsApp = {},
                onSimularEnvio = { simulado = true },
                onCerrar = {}
            )
        }

        composeRule.onNode(hasText("SOL-TEST0001", substring = true)).assertIsDisplayed()
        composeRule.onNodeWithText("Simular envío").performClick()
        assertTrue(simulado)
    }
}
