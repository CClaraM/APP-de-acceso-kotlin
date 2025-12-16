package com.dcl.accessapp.data.remote.ato

data class HuellaSyncResponse(
    val usuario_id: Int,
    val dedo: String,
    val template_base64: String,
    val version: Int,
    val calidad: Int?
)