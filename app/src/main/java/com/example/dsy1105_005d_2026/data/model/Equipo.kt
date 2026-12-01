package com.example.dsy1105_005d_2026.data.model

/**
 * Equipo tecnológico (activo) que llega desde la API REST de prueba DummyJSON.
 * Representa los activos que la empresa da soporte: notebooks, teléfonos y tablets.
 */
data class Equipo(
    val id: Int,
    val title: String,
    val brand: String? = null,
    val category: String,
    val price: Double,
    val description: String,
    val thumbnail: String? = null
)

/** Respuesta de DummyJSON: la lista viene dentro del campo "products". */
data class EquiposResponse(
    val products: List<Equipo>,
    val total: Int = 0
)
