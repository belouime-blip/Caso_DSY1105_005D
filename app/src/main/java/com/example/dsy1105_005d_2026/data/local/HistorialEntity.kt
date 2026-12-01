package com.example.dsy1105_005d_2026.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Historial (trazabilidad) de una solicitud. Cada cambio de estado, prioridad, responsable,
 * comentario o evidencia genera una fila con la fecha, el usuario y el perfil que lo hizo.
 */
@Entity(tableName = "historial")
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val solicitudId: Int,
    val fecha: Long,
    val autor: String,                    // usuario ficticio responsable
    val texto: String,                    // comentario o detalle de la acción
    val fotoUri: String? = null,          // evidencia asociada
    val accion: String = "Comentario",    // acción realizada
    val perfil: String = "",              // perfil que realizó la acción
    val estadoAnterior: String? = null,
    val estadoNuevo: String? = null,
    val interno: Boolean = false          // comentario interno: el cliente no lo ve
)
