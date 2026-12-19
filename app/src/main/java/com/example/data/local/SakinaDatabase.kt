package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PrayerLogEntity::class,
        CycleDayEntity::class,
        DhikrStatEntity::class,
        BookmarkEntity::class,
        QadaCounterEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SakinaDatabase : RoomDatabase() {
    abstract fun sakinaDao(): SakinaDao

    companion object {
        @Volatile
        private var INSTANCE: SakinaDatabase? = null

        fun getInstance(context: Context): SakinaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakinaDatabase::class.java,
                    "sakina_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
