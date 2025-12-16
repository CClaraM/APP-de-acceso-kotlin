package com.dcl.accessapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "biometria",
    foreignKeys = [
        ForeignKey(
            entity = UserLocal::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.Companion.CASCADE
        )
    ],
    indices = [Index("idUsuario")]
)
data class BiometricLocal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val idUsuario: Long,
    val version: Int,
    val embedding: String,
    val pendingUpload: Boolean = true,
    val lastUploadAt: Long? = null
)