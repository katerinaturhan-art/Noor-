package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SakinaDao {
    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    fun observePrayerLogsForDate(dateKey: String): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey BETWEEN :startDate AND :endDate")
    fun observePrayerLogsInRange(startDate: String, endDate: String): Flow<List<PrayerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerLog(log: PrayerLogEntity)

    @Query("SELECT * FROM cycle_days ORDER BY dateKey ASC")
    fun observeAllCycleDays(): Flow<List<CycleDayEntity>>

    @Query("SELECT * FROM cycle_days WHERE dateKey = :dateKey")
    fun observeCycleDay(dateKey: String): Flow<CycleDayEntity?>

    @Query("SELECT * FROM cycle_days WHERE dateKey = :dateKey")
    suspend fun getCycleDay(dateKey: String): CycleDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCycleDay(day: CycleDayEntity)

    @Query("SELECT * FROM dhikr_stats WHERE dateKey = :dateKey")
    fun observeDhikrStat(dateKey: String): Flow<DhikrStatEntity?>

    @Query("SELECT COALESCE(SUM(totalCount), 0) FROM dhikr_stats")
    fun observeAllTimeDhikrTotal(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDhikrStat(stat: DhikrStatEntity)

    @Query("SELECT * FROM dhikr_stats WHERE dateKey = :dateKey")
    suspend fun getDhikrStat(dateKey: String): DhikrStatEntity?

    @Query("SELECT contentId FROM bookmarks")
    fun observeBookmarkIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE contentId = :contentId")
    suspend fun deleteBookmark(contentId: String)

    @Query("SELECT * FROM qada_counters")
    fun observeQadaCounters(): Flow<List<QadaCounterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQadaCounter(counter: QadaCounterEntity)
}
