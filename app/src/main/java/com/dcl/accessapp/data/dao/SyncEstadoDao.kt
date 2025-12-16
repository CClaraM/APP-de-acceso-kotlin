package com.dcl.accessapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dcl.accessapp.data.entities.SyncEstado

@Dao
interface SyncEstadoDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(estado: SyncEstado)

    @Query("SELECT * FROM sync_estado WHERE pk = 1 LIMIT 1")
    suspend fun get(): SyncEstado?
}