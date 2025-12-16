package com.dcl.accessapp.data.remote.ato

data class FichaResponse(
    val numero: Int,
    val fecha_inicio: String,
    val fecha_fin: String,
    val programa: String,
    val estado: String
)
