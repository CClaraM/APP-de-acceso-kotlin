package com.dcl.accessapp.data.secure

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.dcl.accessapp.data.storage.AppConfig
import com.google.gson.Gson
import java.util.UUID

object SecureStorage {

    private const val PREF_NAME = "secure_prefs"

    private const val KEY_APP_CONFIG = "app_config"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private const val KEY_TST_PIN = "tst_pin"
    private const val KEY_AMBIENTE_ID = "ambiente_id"
    private const val KEY_DEVICE_ID = "device_id"
    private const val KEY_REGISTERED = "registered"
    private const val KEY_DEVICE_KEY = "device_key"

    private const val KEY_REGIONAL = "regional"
    private const val KEY_CENTRO = "centro"
    private const val KEY_AMBIENTE = "ambiente"

    private val gson = Gson()

    // ---------------------------------------------------------------------
    // BASE DEL STORAGE — EncryptedSharedPreferences con AES256_GCM
    // ---------------------------------------------------------------------
    private fun prefs(context: Context) =
        EncryptedSharedPreferences.create(
            context,
            PREF_NAME,
            MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    // ---------------------------------------------------------------------
    // 1) DEVICE KEY (identificador seguro único)
    // ---------------------------------------------------------------------
    fun getDeviceKey(context: Context): String? {
        return prefs(context).getString(KEY_DEVICE_KEY, null)
    }

    fun generateAndStoreDeviceKey(context: Context): String {
        val newKey = "DCL-${UUID.randomUUID()}"
        prefs(context).edit().putString(KEY_DEVICE_KEY, newKey).apply()
        return newKey
    }

    // ---------------------------------------------------------------------
    // 2) GUARDAR CONFIG COMPLETA EN JSON
    // ---------------------------------------------------------------------
    fun saveConfig(context: Context, config: AppConfig) {
        val json = gson.toJson(config)
        prefs(context).edit().putString(KEY_APP_CONFIG, json).apply()
    }

    // ---------------------------------------------------------------------
    // 3) LEER CONFIG
    // ---------------------------------------------------------------------
    fun loadConfig(context: Context): AppConfig? {
        val json = prefs(context).getString(KEY_APP_CONFIG, null) ?: return null
        return try {
            gson.fromJson(json, AppConfig::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun hasConfig(context: Context): Boolean {
        return prefs(context).contains(KEY_APP_CONFIG)
    }

    // ---------------------------------------------------------------------
    // 4) REGISTRO COMPLETO: Guardar DeviceId + Tokens + Ubicación SENA
    // ---------------------------------------------------------------------
    fun setRegistered(
        context: Context,
        deviceId: String,
        accessToken: String,
        refreshToken: String,
        tst_pin: String,
        ambiente_id: String,
        regional: String,
        centro: String,
        ambiente: String
    ) {
        prefs(context).edit().apply {
            putBoolean(KEY_REGISTERED, true)
            putString(KEY_DEVICE_ID, deviceId)
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_REFRESH_TOKEN, refreshToken)
            putString(KEY_TST_PIN,tst_pin)
            putString(KEY_AMBIENTE_ID, ambiente_id)
            putString(KEY_REGIONAL, regional)
            putString(KEY_CENTRO, centro)
            putString(KEY_AMBIENTE, ambiente)
            apply()
        }
    }

    fun isRegistered(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_REGISTERED, false)
    }

    // ---------------------------------------------------------------------
    // 5) TOKENS
    // ---------------------------------------------------------------------
    fun saveAccessToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    fun saveRefreshToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_REFRESH_TOKEN, token).apply()
    }

    fun getAccessToken(context: Context): String? =
        prefs(context).getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(context: Context): String? =
        prefs(context).getString(KEY_REFRESH_TOKEN, null)

    // ---------------------------------------------------------------------
    // 6) DEVICE ID (ID asignado por el servidor)
    // ---------------------------------------------------------------------
    fun saveDeviceId(context: Context, id: String) {
        prefs(context).edit().putString(KEY_DEVICE_ID, id).apply()
    }

    fun getDeviceId(context: Context): String? =
        prefs(context).getString(KEY_DEVICE_ID, null)

    fun getAmbienteId(context: Context): String? =
        prefs(context).getString(KEY_AMBIENTE_ID, null)

    fun getAmbienteName(context: Context): String? =
        prefs(context).getString(KEY_AMBIENTE, null)

    fun saveTST_pin(context: Context, tst: String) {
        prefs(context).edit().putString(KEY_TST_PIN,tst).apply()
    }

    fun getTST_pin(context: Context): String? = prefs(context).getString(KEY_TST_PIN,null)

    // ---------------------------------------------------------------------
    // 7) BORRAR TOKENS PERO NO CONFIG (modo recuperación)
    // ---------------------------------------------------------------------
    fun wipeTokens(context: Context) {
        prefs(context).edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_DEVICE_ID)
            .putBoolean(KEY_REGISTERED, false)
            .apply()
    }

    // ---------------------------------------------------------------------
    // 8) RESET COMPLETO (Para técnico)
    // ---------------------------------------------------------------------
    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }
}

