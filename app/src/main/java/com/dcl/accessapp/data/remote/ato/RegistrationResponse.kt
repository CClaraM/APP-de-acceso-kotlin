package com.dcl.accessapp.data.remote.ato

data class RegistrationResponse(
    val deviceId: String,
    val regional: String,
    val centro: String,
    val ambiente: String,
    val ambiente_id: String,
    val accessToken: String,
    val refreshToken: String

)