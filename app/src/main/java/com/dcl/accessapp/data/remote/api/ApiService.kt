package com.dcl.accessapp.data.remote.api

import retrofit2.Response
import retrofit2.http.*
import com.dcl.accessapp.data.remote.ato.EnrollRequest
import com.dcl.accessapp.data.remote.ato.RegistrationResponse
import com.dcl.accessapp.data.remote.ato.PingResponse
import com.dcl.accessapp.data.remote.ato.RefreshRequest
import com.dcl.accessapp.data.remote.ato.RefreshResponse
import com.dcl.accessapp.data.remote.ato.TstResponse
import com.dcl.accessapp.data.remote.ato.SyncFullResponse
import com.dcl.accessapp.data.remote.ato.SyncStatusResponse
interface ApiService {

    // ---------------------------
    // 1) Validar TST
    // ---------------------------
    @GET("api/tst/validate")
    suspend fun validateTst(
        @Query("code") code: String
    ): Response<TstResponse>


    // ---------------------------
    // 2) Registrar dispositivo
    // ---------------------------
    @POST("api/device/enroll")
    suspend fun enrollDevice(
        @Body request: EnrollRequest
    ): Response<RegistrationResponse>


    // ---------------------------
    // 3) Ping
    // ---------------------------
    @GET("api/device/ping")
    suspend fun ping(): Response<PingResponse>


    // ---------------------------
    // 4) Refresh token
    // ---------------------------
    @POST("api/auth/refresh")
    suspend fun refresh(
        @Body request: RefreshRequest
    ): Response<RefreshResponse>

    @GET("api/sync/full")
    suspend fun syncFull(): Response<SyncFullResponse>

    @GET("api/sync/status")
    suspend fun syncStatus(): Response<SyncStatusResponse>
}
