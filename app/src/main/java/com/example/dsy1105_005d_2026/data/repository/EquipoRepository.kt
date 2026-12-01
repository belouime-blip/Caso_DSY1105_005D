package com.example.dsy1105_005d_2026.data.repository

import com.example.dsy1105_005d_2026.data.model.Equipo
import com.example.dsy1105_005d_2026.data.remote.ApiService
import com.example.dsy1105_005d_2026.data.remote.RetrofitInstance

/** Obtiene los equipos tecnológicos (activos con soporte) desde la API DummyJSON. */
class EquipoRepository(private val api: ApiService = RetrofitInstance.api) {

    /** Solo se piden categorías de tecnología, que son los activos que atiende la empresa. */
    val categorias = listOf("laptops", "smartphones", "tablets")

    suspend fun getEquipos(): List<Equipo> =
        categorias.flatMap { api.getEquiposPorCategoria(it).products }
}
