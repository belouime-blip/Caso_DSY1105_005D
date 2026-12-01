package com.example.dsy1105_005d_2026

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.dsy1105_005d_2026.data.model.Equipo
import com.example.dsy1105_005d_2026.data.model.EquiposResponse
import com.example.dsy1105_005d_2026.data.remote.ApiService
import com.example.dsy1105_005d_2026.data.repository.EquipoRepository
import com.example.dsy1105_005d_2026.ui.catalogo.CatalogoScreen
import com.example.dsy1105_005d_2026.viewmodel.CatalogoViewModel
import org.junit.Rule
import org.junit.Test

/**
 * Prueba de UI: el catálogo muestra los equipos que entrega la API.
 * La API se reemplaza por una falsa (sin internet) que devuelve datos ficticios.
 */
class CatalogoScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    /** API falsa: por categoría devuelve un equipo, o lanza error si [falla] es true. */
    private class ApiFalsa(private val falla: Boolean = false) : ApiService {
        override suspend fun getEquiposPorCategoria(categoria: String, campos: String): EquiposResponse {
            if (falla) throw RuntimeException("sin internet")
            val equipos = when (categoria) {
                "laptops" -> listOf(Equipo(1, "Notebook de prueba", "MarcaUno", "laptops", 999.0, "Equipo ficticio"))
                "smartphones" -> listOf(Equipo(2, "Teléfono de prueba", "MarcaDos", "smartphones", 499.0, "Equipo ficticio"))
                else -> emptyList()
            }
            return EquiposResponse(equipos)
        }
    }

    @Test
    fun muestra_los_equipos_con_su_categoria_y_marca() {
        val vm = CatalogoViewModel(EquipoRepository(ApiFalsa()))
        composeRule.setContent { CatalogoScreen(viewModel = vm) }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(hasText("Notebook de prueba")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Notebook de prueba").assertIsDisplayed()
        composeRule.onNodeWithText("Notebook · MarcaUno").assertIsDisplayed()
        composeRule.onNodeWithText("Teléfono · MarcaDos").assertIsDisplayed()
    }

    @Test
    fun si_la_api_falla_muestra_el_error_y_el_boton_reintentar() {
        val vm = CatalogoViewModel(EquipoRepository(ApiFalsa(falla = true)))
        composeRule.setContent { CatalogoScreen(viewModel = vm) }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(hasText("Reintentar")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("No se pudo cargar el catálogo: sin internet").assertIsDisplayed()
        composeRule.onNodeWithText("Reintentar").assertIsDisplayed()
    }
}
