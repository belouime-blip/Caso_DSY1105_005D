package com.example.dsy1105_005d_2026

import com.example.dsy1105_005d_2026.data.model.Equipo
import com.example.dsy1105_005d_2026.data.model.EquiposResponse
import com.example.dsy1105_005d_2026.data.remote.ApiService
import com.example.dsy1105_005d_2026.data.repository.EquipoRepository
import com.example.dsy1105_005d_2026.viewmodel.CatalogoViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/**
 * PRUEBA 3 - CatalogoViewModel (equipos desde la API DummyJSON con Retrofit).
 * Se MOCKEA la API: no se llama a internet, se simulan las respuestas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    fun equipo(id: Int, categoria: String) = Equipo(
        id = id, title = "Equipo $id", brand = "Marca", category = categoria,
        price = 100.0, description = "Descripción $id"
    )

    "el repositorio junta notebooks, teléfonos y tablets en una sola lista" {
        runTest(dispatcher) {
            val api = mockk<ApiService>()
            coEvery { api.getEquiposPorCategoria("laptops", any()) } returns EquiposResponse(listOf(equipo(1, "laptops")))
            coEvery { api.getEquiposPorCategoria("smartphones", any()) } returns EquiposResponse(listOf(equipo(2, "smartphones")))
            coEvery { api.getEquiposPorCategoria("tablets", any()) } returns EquiposResponse(listOf(equipo(3, "tablets")))

            val vm = CatalogoViewModel(EquipoRepository(api))
            advanceUntilIdle()

            vm.equipos.value.map { it.id } shouldContainExactly listOf(1, 2, 3)
            vm.cargando.value shouldBe false
            vm.error.value shouldBe null
        }
    }

    "si la API falla, la lista queda vacía y se informa el error" {
        runTest(dispatcher) {
            val repo = mockk<EquipoRepository>()
            coEvery { repo.getEquipos() } throws RuntimeException("sin internet")

            val vm = CatalogoViewModel(repo)
            advanceUntilIdle()

            vm.equipos.value.shouldBeEmpty()
            vm.cargando.value shouldBe false
            vm.error.value!! shouldContain "sin internet"
        }
    }
})
