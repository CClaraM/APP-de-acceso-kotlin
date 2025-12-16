package com.dcl.accessapp.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "event_log",
        foreignKeys = [ForeignKey(
            entity = UserLocal::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"]
        )])
data class EventLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idUsuario: Long,
    val typeEvent: String,
    val event: String,
    val generatedAt: Long = System.currentTimeMillis()
)