package com.dcl.accessapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_estado")
data class SyncEstado(
    @PrimaryKey val pk: Int = 1,
    val lastFullSync: Long?,
    val lastDeltaSync: Long?,
    val tablaVersion: Int?
)