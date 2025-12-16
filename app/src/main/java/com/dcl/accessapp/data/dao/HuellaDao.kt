package com.dcl.accessapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dcl.accessapp.data.entities.HuellaEntity

@Dao
interface HuellaDao {

    @Query("SELECT * FROM huella WHERE usuarioId = :uid")
    suspend fun getForUser(uid: Int): List<HuellaEntity>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertHuella(entity: HuellaEntity)

    @Query("DELETE FROM huella WHERE usuarioId IN (:ids)")
    suspend fun removeAllForUsers(ids: List<Int>)

    // 👉 versión actual de huella para un usuario
    @Query("SELECT MAX(version) FROM huella WHERE usuarioId = :uid")
    suspend fun getMaxVersionForUser(uid: Int): Int?

    // 👉 huellas pendientes de subir
    @Query("SELECT * FROM huella WHERE pendingUpload = 1")
    suspend fun getPending(): List<HuellaEntity>

    // 👉 marcar huella como subida (por usuario+dedo)
    @Query("""
        UPDATE huella 
        SET pendingUpload = 0, lastUploadAt = :uploadedAt 
        WHERE usuarioId = :uid AND dedo = :dedo
    """)
    suspend fun markUploaded(uid: Int, dedo: String, uploadedAt: Long)
}