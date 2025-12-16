package com.dcl.accessapp.data.remote.ato

data class BiometriaResponse(
    val usuario_id: Int,
    val version: Int,
    val embedding_base64: String
)