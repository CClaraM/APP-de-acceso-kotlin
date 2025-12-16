package com.dcl.accessapp.data.sync

import android.content.Context
import com.dcl.accessapp.data.db.AppDatabase
import com.dcl.accessapp.data.entities.SyncEstado
import com.dcl.accessapp.data.remote.RetrofitClient
import com.dcl.accessapp.data.remote.ato.toLocal
import com.dcl.accessapp.data.entities.HuellaEntity
import com.dcl.accessapp.data.entities.BiometricLocal

import android.util.Log
object SyncService {

    suspend fun full(context: Context): Boolean {

        val db = AppDatabase.getInstance(context)
        val api = RetrofitClient.getApi()

        return try {
            Log.d("SYNC", "Full sync request started")
            val response = api.syncFull()
            Log.d("SYNC", "HTTP: ${response.code()}")
            //i f ( ! re sponse . is S uccessful) return false

            if (!response.isSuccessful) {
                Log.e("SYNC", "HTTP Error: ${response.code()}")
                return false
            }

            //val body = response.body() ?: return false
            val body = response.body()
            Log.d("SYNC", "Body: $body")
            if (body == null) {
                Log.e("SYNC", "Response body is null")
                return false
            }

            // 1) Guardar Usuarios
            db.userDao().insertAll(
                body.instructores.map { it.toLocal() } +
                        body.aprendices.map { it.toLocal() } +
                        body.vigilancia.map { it.toLocal() }
            )

            // 2) Guardar FACENET embeddings (FALTA)
            body.biometria.forEach { bio ->
                db.biometriaDao().insert(
                    BiometricLocal(
                        idUsuario = bio.usuario_id,
                        version = bio.version,
                        embedding = bio.embedding_base64
                    )
                )
            }

            // 2) Guardar huellas
            body.huellas.forEach { h ->
                db.huellaDao().insertHuella(
                    HuellaEntity(
                        usuarioId = h.usuario_id,
                        dedo = h.dedo,
                        templateBase64 = h.template_base64,
                        calidad = h.calidad,
                        version = h.version,
                        fechaSync = System.currentTimeMillis()
                    )
                )
            }

            // 3) Borrar biometría y usuarios removidos
            db.biometriaDao().eliminarBiometriaDeUsuarios(body.removed_users)
            db.userDao().deleteList(body.removed_users)
            db.huellaDao().removeAllForUsers(body.removed_users)

            // 5) Guardar estado de sync
            db.syncEstadoDao().insert(
                SyncEstado(
                    pk = 1,
                    lastFullSync = System.currentTimeMillis(),
                    lastDeltaSync = null,
                    tablaVersion = body.metadata.tabla_version
                )
            )

            true

        } catch (e: Exception) {
            Log.e("SYNC", "Exception during sync", e)
            e.printStackTrace()
            false
        }
    }

    suspend fun needsFullSync(context: Context): Boolean {
        val api = RetrofitClient.getApi()
        return try {
            val res = api.syncStatus()
            if (res.isSuccessful) {
                res.body()?.needsSync ?: true
            } else {
                true
            }
        } catch (e: Exception) {
            true
        }
    }


}
