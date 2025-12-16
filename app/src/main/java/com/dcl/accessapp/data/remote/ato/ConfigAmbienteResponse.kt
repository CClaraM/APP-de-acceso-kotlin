package com.dcl.accessapp.data.remote.ato

data class ConfigAmbienteResponse(
    val numero: String,
    val capacidad: Int,
    val nombre: String,
    val restriccion: Boolean
)
