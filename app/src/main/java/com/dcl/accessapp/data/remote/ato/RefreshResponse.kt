package com.dcl.accessapp.data.remote.ato

data class RefreshResponse(
    val accessToken: String,
    val refreshToken: String
)