package com.dcl.accessapp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dcl.accessapp.data.dao.BiometriaDao
import com.dcl.accessapp.data.dao.HuellaDao
import com.dcl.accessapp.data.dao.SyncEstadoDao
import com.dcl.accessapp.data.dao.UserDao
import com.dcl.accessapp.data.entities.UserLocal
import com.dcl.accessapp.data.entities.BiometricLocal
import com.dcl.accessapp.data.entities.SyncEstado
import com.dcl.accessapp.data.entities.HuellaEntity

@Database(
    entities = [
        UserLocal::class,  // puedes agregar Role, Log después si quieres
        //AsistenciaLocal::class,
        //SesionLocal::class,
        BiometricLocal::class,
        HuellaEntity::class,
        SyncEstado::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    //abstract fun asistenciaDao(): AsistenciaDao
    //abstract fun sesionDao(): SesionDao
    abstract fun biometriaDao(): BiometriaDao
    abstract fun syncEstadoDao(): SyncEstadoDao
    abstract fun huellaDao(): HuellaDao


    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "face_sdk_users.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}