package com.dcl.accessapp.data.secure

import android.content.Context
import com.dcl.accessapp.data.storage.AppConfig
import com.dcl.accessapp.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.dcl.accessapp.data.remote.ato.EnrollRequest
import com.dcl.accessapp.data.remote.ato.RefreshRequest

object DeviceAuthService {

    // --------------------------------------------------------
    // REGISTRO REAL DEL DISPOSITIVO
    // --------------------------------------------------------
    suspend fun registerDevice(
        context: Context,
        config: AppConfig,
        tst: String
    ): Boolean = withContext(Dispatchers.IO) {

        try {
            // Obtener o generar deviceKey (segura)
            val deviceKey = SecureStorage.getDeviceKey(context)
                ?: SecureStorage.generateAndStoreDeviceKey(context)

            // Armar request para Retrofit
            val request = EnrollRequest(
                tst = tst,
                deviceKey = deviceKey,
                config = config
            )

            val api = RetrofitClient.getApi()

            val response = api.enrollDevice(request)

            // Si el API falló → regresar false
            if (!response.isSuccessful) return@withContext false

            val body = response.body() ?: return@withContext false

            // Guardar tokens y deviceId
            SecureStorage.setRegistered(
                context = context,
                deviceId = body.deviceId,
                accessToken = body.accessToken,
                refreshToken = body.refreshToken,
                tst_pin = tst,
                ambiente_id = body.ambiente_id,
                regional = body.regional,
                centro = body.centro,
                ambiente = body.ambiente
            )

            return@withContext true

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }


    // --------------------------------------------------------
    // TEST DE CONEXIÓN PARA BOOTSEQUENCE
    // --------------------------------------------------------
    suspend fun testConnection(context: Context): Boolean =
        withContext(Dispatchers.IO) {
            val api = RetrofitClient.getApi()

            try {
                // 1) Intentar leer el accessToken actual
                var accessToken = SecureStorage.getAccessToken(context)

                // Si no hay accessToken pero sí refresh, intentamos refrescar
                if (accessToken.isNullOrBlank()) {
                    val refreshed = refreshToken(context)
                    if (!refreshed) {
                        // No se pudo refrescar → no hay sesión válida
                        return@withContext false
                    }
                    accessToken = SecureStorage.getAccessToken(context)
                        ?: return@withContext false
                }

                // 2) Hacer ping con el accessToken actual
                //var response = api.ping("Bearer $accessToken")
                var response = api.ping()

                // 2.a) OK → servidor responde y reconoce al device
                if (response.isSuccessful) {
                    return@withContext true
                }

                // 2.b) Si es 401 → token expirado / inválido, intentamos refresh
                if (response.code() == 401) {
                    val refreshed = refreshToken(context)

                    if (!refreshed) {
                        // Aquí SÍ asumimos que el dispositivo ya no es válido:
                        // borramos tokens y marcamos como no registrado
                        SecureStorage.wipeTokens(context)
                        return@withContext false
                    }

                    // Releer nuevo accessToken
                    val newAccess = SecureStorage.getAccessToken(context)
                        ?: return@withContext false

                    // Reintentar el ping con el token renovado
                    response = api.ping()//api.ping("Bearer $newAccess")

                    if (response.isSuccessful) {
                        return@withContext true
                    }

                    // Si aún así no es exitoso (otro 401 o lo que sea),
                    // asumimos que el backend ya no reconoce el dispositivo.
                    SecureStorage.wipeTokens(context)
                    return@withContext false
                }

                // 2.c) Otros códigos HTTP (500, 404, etc.) → servidor con problemas
                //      pero NO borramos el registro local: pasamos a Offline Mode.
                return@withContext false

            } catch (e: Exception) {
                e.printStackTrace()
                // Error de red → se considera offline, pero sin borrar registro.
                return@withContext false
            }
        }


    // --------------------------------------------------------
    // TEST DE CONEXIÓN PARA BOOTSEQUENCE
    // --------------------------------------------------------
    /*suspend fun testConnection(context: Context): Boolean =
        withContext(Dispatchers.IO) {

            val api = RetrofitClient.getApi()

            try {
                val accessToken = SecureStorage.getAccessToken(context)
                    ?: return@withContext false    // no hay token → no está registrado

                val response = api.ping("Bearer $accessToken")

                // ---- 1. OK: servidor reconoce al dispositivo ----
                if (response.isSuccessful) {
                    return@withContext true
                }

                // ---- 2. SI ES 401 → dispositivo no autorizado ----
                if (response.code() == 401) {
                    // No intentamos refresh porque tu backend NO tiene refresh aún

                    // limpiar tokens locales
                    SecureStorage.wipeTokens(context)

                    return@withContext false
                }

                // ---- 3. Otros errores del servidor → offline ----
                return@withContext false

            } catch (e: Exception) {
                e.printStackTrace()
                // Error de red → offline
                return@withContext false
            }
        }*/

    // --------------------------------------------------------
    // REFRESCAR TOKENS
    // --------------------------------------------------------
    suspend fun refreshToken(context: Context): Boolean =
        withContext(Dispatchers.IO) {
            val api = RetrofitClient.getApi()
            try {
                val refresh = SecureStorage.getRefreshToken(context)
                    ?: return@withContext false

                val response = api.refresh(
                    RefreshRequest(refresh)
                )

                if (!response.isSuccessful) return@withContext false

                val body = response.body() ?: return@withContext false

                SecureStorage.saveAccessToken(context, body.accessToken)
                SecureStorage.saveRefreshToken(context, body.refreshToken)

                return@withContext true

            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext false
            }
        }
}


