package com.dcl.accessapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dcl.accessapp.data.entities.BiometricLocal

@Dao
interface BiometriaDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(item: BiometricLocal)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAll(list: List<BiometricLocal>)

    @Query("DELETE FROM biometria WHERE idUsuario IN (:ids)")
    suspend fun eliminarBiometriaDeUsuarios(ids: List<Int>)

    // 👉 versión actual para un usuario
    @Query("SELECT MAX(version) FROM biometria WHERE idUsuario = :uid")
    suspend fun getMaxVersionForUser(uid: Int): Int?

    // 👉 registros pendientes de subir
    @Query("SELECT * FROM biometria WHERE pendingUpload = 1")
    suspend fun getPending(): List<BiometricLocal>

    // 👉 marcar como subido
    @Query("UPDATE biometria SET pendingUpload = 0, lastUploadAt = :uploadedAt WHERE id = :id")
    suspend fun markUploaded(id: Long, uploadedAt: Long)
}