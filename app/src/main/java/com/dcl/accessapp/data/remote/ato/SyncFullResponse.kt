package com.dcl.accessapp.data.remote.ato

data class SyncFullResponse(
    val ambiente_id: Int,
    val metadata: MetadataResponse,
    val config_ambiente: ConfigAmbienteResponse,
    val fichas: List<FichaResponse>,
    val aprendices: List<UserResponse>,
    val instructores: List<UserResponse>,
    val vigilancia: List<UserResponse>,
    val biometria: List<BiometriaResponse>,
    val huellas: List<HuellaSyncResponse>,
    val removed_users: List<Int>
)