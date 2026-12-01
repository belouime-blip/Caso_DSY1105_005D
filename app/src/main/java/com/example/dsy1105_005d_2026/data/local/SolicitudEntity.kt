package com.example.dsy1105_005d_2026.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solicitudes")
data class SolicitudEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val codigo: String,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val servicio: String,
    val evidenciaUri: String?,
    val estado: String,
    val fecha: Long,                               // fecha y hora de creación
    val prioridad: String = "Media",               // la define el administrador
    val tecnicoCorreo: String? = null,             // responsable asignado por el administrador
    val clienteCorreo: String = "",                // cliente que creó la solicitud
    val fechaActualizacion: Long = 0L,             // última actualización (cualquier cambio)
    val resolucion: String? = null,                // solución que registra el técnico
    val fechaResolucion: Long? = null,             // cuándo quedó "Resuelta"
    val motivoCancelacion: String? = null          // obligatorio al cancelar
)
