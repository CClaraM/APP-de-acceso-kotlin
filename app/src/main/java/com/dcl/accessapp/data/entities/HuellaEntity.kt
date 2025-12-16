package com.dcl.accessapp.data.entities

import androidx.room.Entity

@Entity(
    tableName = "huella",
    primaryKeys = ["usuarioId", "dedo"]
)
data class HuellaEntity(
    val usuarioId: Int,
    val dedo: String,
    val templateBase64: String,
    val calidad: Int?,
    val version: Int,
    val fechaSync: Long,
     // lo puedes mantener
    val pendingUpload: Boolean = true,
    val lastUploadAt: Long? = null
)