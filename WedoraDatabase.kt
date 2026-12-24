package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContractEntity::class,
        PaymentEntity::class,
        FavoriteEntity::class,
        ProviderRequestEntity::class,
        FieldTaskEntity::class,
        FieldReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class WedoraDatabase : RoomDatabase() {
    abstract fun wedoraDao(): WedoraDao

    companion object {
        @Volatile
        private var INSTANCE: WedoraDatabase? = null

        fun getInstance(context: Context): WedoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WedoraDatabase::class.java,
                    "wedora_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
