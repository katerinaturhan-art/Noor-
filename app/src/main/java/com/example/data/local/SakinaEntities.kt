package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_logs")
data class PrayerLogEntity(
    @PrimaryKey val id: String, // "$dateKey:$prayerKey"
    val dateKey: String,        // "YYYY-MM-DD"
    val prayerKey: String,      // fajr, dhuhr, asr, maghrib, isha
    val completed: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cycle_days")
data class CycleDayEntity(
    @PrimaryKey val dateKey: String, // "YYYY-MM-DD"
    val isMenstruation: Boolean = false,
    val isFasting: Boolean = false,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dhikr_stats")
data class DhikrStatEntity(
    @PrimaryKey val dateKey: String, // "YYYY-MM-DD"
    val totalCount: Int = 0
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val contentId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qada_counters")
data class QadaCounterEntity(
    @PrimaryKey val key: String, // "fasts", "prayers"
    val count: Int = 0
)
