package com.dcl.accessapp.data.entities

import androidx.room.Entity

@Entity(
    tableName = "asistencia",
    primaryKeys = ["sesionId", "usuarioId"]
)
data class AsistenciaLocal(
    val sesionId: Int,
    val usuarioId: Int,
    val horaRegistro: Long,
    val estado: String, // presente | tarde
    val enviadoBackend: Boolean = false
)