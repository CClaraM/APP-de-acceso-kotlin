package com.dcl.accessapp.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserLocal(
    @PrimaryKey val idUsuario: Long = 0,
    val documento: String,
    val nombre: String,
    val apellido: String,
    val rol: String,               // instructor, aprendiz, vigilancia
    val fichaNumero: Int?,         // para aprendices
    val asignado: Boolean?,        // para instructores
    val necesitaBiometria: Boolean // para control local
)