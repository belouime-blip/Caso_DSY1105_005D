package com.example.dsy1105_005d_2026.data.remote

import com.example.dsy1105_005d_2026.data.model.EquiposResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints de la API externa de prueba DummyJSON (https://dummyjson.com). */
interface ApiService {
    @GET("products/category/{categoria}")
    suspend fun getEquiposPorCategoria(
        @Path("categoria") categoria: String,
        @Query("select") campos: String = "title,brand,category,price,description,thumbnail"
    ): EquiposResponse
}
