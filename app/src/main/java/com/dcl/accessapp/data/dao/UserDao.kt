package com.dcl.accessapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dcl.accessapp.data.entities.UserLocal
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insert(user: UserLocal)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAll(list: List<UserLocal>)

    @Query("SELECT * FROM users WHERE idUsuario = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserLocal?

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserLocal>

    @Query("DELETE FROM users WHERE idUsuario IN (:ids)")
    suspend fun deleteList(ids: List<Int>)

    @Query("""
    SELECT EXISTS (
        SELECT u.idUsuario
        FROM users u
        LEFT JOIN biometria b ON b.idUsuario = u.idUsuario
        LEFT JOIN huella h ON h.usuarioId = u.idUsuario
        WHERE u.rol = 'instructor'
        AND (b.id IS NOT NULL OR h.usuarioId IS NOT NULL)
    )
""")
    suspend fun existsInstructorWithBiometry(): Boolean

    @Query("""
    SELECT * FROM users
    WHERE NOT EXISTS (
        SELECT 1 FROM biometria b WHERE b.idUsuario = users.idUsuario
    )
    AND NOT EXISTS (
        SELECT 1 FROM huella h WHERE h.usuarioId = users.idUsuario
    )
    ORDER BY nombre, apellido
""")
    fun observeUsersNeedingBiometrics(): Flow<List<UserLocal>>


}