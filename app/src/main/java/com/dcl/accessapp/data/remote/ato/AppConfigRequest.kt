package com.dcl.accessapp.data.remote.ato

import com.dcl.accessapp.data.storage.AppConfig

data class EnrollRequest(
    val tst: String,
    val deviceKey: String,
    val config: AppConfig
)