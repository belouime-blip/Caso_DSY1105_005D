package com.example.dsy1105_005d_2026

import com.example.dsy1105_005d_2026.data.local.UsuarioEntity
import com.example.dsy1105_005d_2026.data.repository.AuthRepository
import com.example.dsy1105_005d_2026.viewmodel.RecuperarClaveViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/**
 * PRUEBA 5 - Recuperar contraseña. Se MOCKEA el AuthRepository y el código se fija en "123456"
 * para poder comprobar cada validación del formulario.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarClaveViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val usuario = UsuarioEntity(nombre = "Ana", apellido = "Rojas", correo = "ana@duoc.cl", clave = "viejo1")

    fun repoCon(existe: Boolean): AuthRepository = mockk<AuthRepository>().also { repo ->
        coEvery { repo.sembrarUsuariosDemo() } just Runs
        coEvery { repo.usuarioPorCorreo(any()) } returns (if (existe) usuario else null)
        coEvery { repo.cambiarClave(any(), any()) } returns existe
    }

    "un correo con formato inválido muestra el error en el campo y no avanza" {
        val vm = RecuperarClaveViewModel(repoCon(true), generarCodigo = { "123456" })
        vm.onCorreoChange("ana-duoc")
        vm.solicitarCodigo()
        vm.uiState.correoError shouldBe "Correo inválido (ej: nombre@correo.cl)"
        vm.uiState.paso shouldBe 1
    }

    "si la cuenta no existe se informa y no se envía código" {
        var enviado = false
        val vm = RecuperarClaveViewModel(repoCon(false), generarCodigo = { "123456" }, enviarCodigo = { _, _ -> enviado = true })
        vm.onCorreoChange("nadie@duoc.cl")
        vm.solicitarCodigo()
        vm.uiState.correoError shouldBe "No existe una cuenta con ese correo"
        enviado shouldBe false
    }

    "con correo válido se envía el código y pasa al paso 2" {
        var codigoRecibido = ""
        val vm = RecuperarClaveViewModel(repoCon(true), generarCodigo = { "123456" }, enviarCodigo = { _, c -> codigoRecibido = c })
        vm.onCorreoChange("ana@duoc.cl")
        vm.solicitarCodigo()
        vm.uiState.paso shouldBe 2
        codigoRecibido shouldBe "123456"
    }

    "valida código, largo de la clave y que ambas coincidan, y luego guarda" {
        val repo = repoCon(true)
        val vm = RecuperarClaveViewModel(repo, generarCodigo = { "123456" })
        vm.onCorreoChange("ana@duoc.cl")
        vm.solicitarCodigo()

        vm.onCodigoChange("999999")
        vm.onNuevaClaveChange("123")
        vm.onConfirmarChange("456")
        vm.cambiarClave()
        vm.uiState.codigoError shouldBe "Código incorrecto"
        vm.uiState.claveError shouldBe "Mínimo 6 caracteres"
        vm.uiState.confirmarError shouldBe "Las contraseñas no coinciden"

        vm.onCodigoChange("123456")
        vm.onNuevaClaveChange("nueva123")
        vm.onConfirmarChange("nueva123")
        vm.cambiarClave()
        vm.uiState.listo shouldBe true
        coVerify { repo.cambiarClave("ana@duoc.cl", "nueva123") }
    }
})
