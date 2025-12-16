package com.dcl.accessapp.data.remote

import android.content.Context
import com.dcl.accessapp.data.secure.SecureStorage
import com.dcl.accessapp.data.remote.ato.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        var accessToken = SecureStorage.getAccessToken(context)
        val refreshToken = SecureStorage.getRefreshToken(context)

        // Añadir token
        val requestWithToken = chain.request().newBuilder().apply {
            if (!accessToken.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $accessToken")
            }
        }.build()

        var response = chain.proceed(requestWithToken)

        // Si token expiró → 401
        if (response.code == 401 && !refreshToken.isNullOrBlank()) {
            response.close()

            // intento de refresh
            val refreshed = runBlocking { refreshTokens(refreshToken) }

            if (refreshed) {
                // cargar nuevo access token
                accessToken = SecureStorage.getAccessToken(context)

                val newRequest = chain.request().newBuilder().apply {
                    if (!accessToken.isNullOrBlank()) {
                        addHeader("Authorization", "Bearer $accessToken")
                    }
                }.build()

                return chain.proceed(newRequest)
            } else {
                // refresh falló → limpiar sesión
                SecureStorage.wipeTokens(context)
            }
        }

        return response
    }

    private suspend fun refreshTokens(refreshToken: String): Boolean {
        val api = RetrofitClient.getApi()

        return try {
            val response = api.refresh(RefreshRequest(refreshToken))

            if (response.isSuccessful) {
                response.body()?.let {
                    SecureStorage.saveAccessToken(context, it.accessToken)
                    SecureStorage.saveRefreshToken(context, it.refreshToken)
                    return true
                }
                false
            } else false
        } catch (e: Exception) {
            false
        }
    }
}