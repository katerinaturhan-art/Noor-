package com.example.data.repository

import com.example.data.local.BookmarkEntity
import com.example.data.local.CycleDayEntity
import com.example.data.local.DhikrStatEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.QadaCounterEntity
import com.example.data.local.SakinaDao
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.HighLatitudeRule
import com.example.data.model.PrayerName
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SakinaRepository(
    private val dao: SakinaDao,
    private val prefsStore: PreferencesStore
) {
    val preferencesFlow: Flow<UserPreferences> = prefsStore.preferencesFlow

    fun observePrayerLogs(dateKey: String): Flow<Map<String, Boolean>> =
        dao.observePrayerLogsForDate(dateKey).map { list ->
            list.associate { it.prayerKey to it.completed }
        }

    fun observePrayerLogsInRange(startDate: String, endDate: String): Flow<List<PrayerLogEntity>> =
        dao.observePrayerLogsInRange(startDate, endDate)

    suspend fun setPrayerCompleted(dateKey: String, prayer: PrayerName, completed: Boolean) {
        dao.upsertPrayerLog(
            PrayerLogEntity(
                id = "$dateKey:${prayer.key}",
                dateKey = dateKey,
                prayerKey = prayer.key,
                completed = completed
            )
        )
    }

    val allCycleDaysFlow: Flow<List<CycleDayEntity>> = dao.observeAllCycleDays()

    fun observeCycleDay(dateKey: String): Flow<CycleDayEntity?> = dao.observeCycleDay(dateKey)

    suspend fun toggleMenstruationDay(dateKey: String): Boolean {
        val current = dao.getCycleDay(dateKey)
        val newValue = !(current?.isMenstruation ?: false)
        dao.upsertCycleDay(
            (current ?: CycleDayEntity(dateKey = dateKey)).copy(
                isMenstruation = newValue,
                updatedAt = System.currentTimeMillis()
            )
        )
        return newValue
    }

    suspend fun toggleFastingDay(dateKey: String) {
        val current = dao.getCycleDay(dateKey)
        dao.upsertCycleDay(
            (current ?: CycleDayEntity(dateKey = dateKey)).copy(
                isFasting = !(current?.isFasting ?: false),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateDayNote(dateKey: String, note: String) {
        val current = dao.getCycleDay(dateKey)
        dao.upsertCycleDay(
            (current ?: CycleDayEntity(dateKey = dateKey)).copy(
                note = note.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun observeDhikrCount(dateKey: String): Flow<Int> =
        dao.observeDhikrStat(dateKey).map { it?.totalCount ?: 0 }

    val allTimeDhikrTotalFlow: Flow<Int> = dao.observeAllTimeDhikrTotal()

    suspend fun incrementDhikrCount(dateKey: String, delta: Int = 1) {
        val current = dao.getDhikrStat(dateKey)?.totalCount ?: 0
        dao.upsertDhikrStat(DhikrStatEntity(dateKey = dateKey, totalCount = (current + delta).coerceAtLeast(0)))
    }

    val bookmarkIdsFlow: Flow<Set<String>> = dao.observeBookmarkIds().map { it.toSet() }

    suspend fun toggleBookmark(contentId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(contentId)
        } else {
            dao.insertBookmark(BookmarkEntity(contentId = contentId))
        }
    }

    val qadaCountersFlow: Flow<Map<String, Int>> = dao.observeQadaCounters().map { list ->
        list.associate { it.key to it.count }
    }

    suspend fun updateQadaCounter(key: String, newCount: Int) {
        dao.upsertQadaCounter(QadaCounterEntity(key = key, count = newCount.coerceAtLeast(0)))
    }

    suspend fun setCity(city: CityPreset) = prefsStore.setCity(city)

    suspend fun setGpsLocation(name: String, lat: Double, lng: Double, timezoneId: String) =
        prefsStore.setGpsLocation(name, lat, lng, timezoneId)

    suspend fun setCalculationMethod(method: CalculationMethod) = prefsStore.setCalculationMethod(method)
    suspend fun setAsrMethod(method: AsrMethod) = prefsStore.setAsrMethod(method)
    suspend fun setHighLatitudeRule(rule: HighLatitudeRule) = prefsStore.setHighLatitudeRule(rule)
    suspend fun setReminderEnabled(prayer: PrayerName, enabled: Boolean) =
        prefsStore.setReminderEnabled(prayer, enabled)
    suspend fun setCycleLength(days: Int) = prefsStore.setCycleLength(days)
    suspend fun setPeriodLength(days: Int) = prefsStore.setPeriodLength(days)
    suspend fun setThemeMode(mode: ThemeMode) = prefsStore.setThemeMode(mode)
    suspend fun setLanguage(language: AppLanguage) = prefsStore.setLanguage(language)
}
