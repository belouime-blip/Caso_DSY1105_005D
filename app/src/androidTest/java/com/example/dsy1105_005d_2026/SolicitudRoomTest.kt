package com.example.dsy1105_005d_2026

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.dsy1105_005d_2026.data.local.AppDatabase
import com.example.dsy1105_005d_2026.data.local.SolicitudEntity
import com.example.dsy1105_005d_2026.data.repository.SolicitudRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Persistencia local con Room (base en memoria): solicitud, búsqueda por código e historial. */
@RunWith(AndroidJUnit4::class)
class SolicitudRoomTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: SolicitudRepository

    @Before
    fun crearBase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = SolicitudRepository(db.solicitudDao(), db.historialDao())
    }

    @After
    fun cerrarBase() = db.close()

    private fun solicitud(codigo: String) = SolicitudEntity(
        codigo = codigo,
        titulo = "Cambio de banner",
        descripcion = "Actualizar el banner del sitio web",
        categoria = "Solicitud de cambio",
        servicio = "Mantención",
        evidenciaUri = null,
        estado = "Recibida",
        fecha = System.currentTimeMillis(),
        clienteCorreo = "cliente@duoc.cl"
    )

    @Test
    fun guarda_la_solicitud_y_la_encuentra_por_su_codigo() = runBlocking {
        val id = repo.guardar(solicitud("SOL-ROOM0001")).toInt()

        val encontrada = repo.buscarPorCodigo("SOL-ROOM0001")

        assertNotNull(encontrada)
        assertEquals(id, encontrada!!.id)
        assertEquals("Recibida", encontrada.estado)
    }

    @Test
    fun el_historial_queda_del_mas_reciente_al_mas_antiguo() = runBlocking {
        val id = repo.guardar(solicitud("SOL-ROOM0002")).toInt()
        repo.registrarHistorial(id, "cliente@duoc.cl", "Solicitud creada (Recibida)")
        Thread.sleep(5)
        repo.registrarHistorial(id, "admin@duoc.cl", "Estado: Recibida → En revisión")

        val historial = repo.historial(id).first()

        assertEquals(2, historial.size)
        assertEquals("Estado: Recibida → En revisión", historial.first().texto)
        assertEquals("admin@duoc.cl", historial.first().autor)
    }
}
