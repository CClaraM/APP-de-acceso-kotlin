package com.dcl.accessapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sesion")
data class SesionLocal(
    @PrimaryKey val idSesion: Int,
    val fichaNumero: Int,
    val horaInicio: String,
    val estado: String,   // en_curso | finalizada | cancelada
    val instructorId: Int
)