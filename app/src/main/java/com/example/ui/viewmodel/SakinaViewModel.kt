package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.CuratedContent
import com.example.data.local.CycleDayEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.SakinaDatabase
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.ContentCategory
import com.example.data.model.ContentType
import com.example.data.model.DayPrayerSummary
import com.example.data.model.DhikrPreset
import com.example.data.model.HighLatitudeRule
import com.example.data.model.LibraryItem
import com.example.data.model.NextPrayerInfo
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimesSchedule
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.repository.SakinaRepository
import com.example.i18n.AppLanguage
import com.example.i18n.localized
import com.example.i18n.stringsFor
import com.example.reminder.PrayerReminderScheduler
import com.example.util.HijriCalendarUtil
import com.example.util.HijriDate
import com.example.util.LocationHelper
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class SakinaUiState(
    val todayKey: String = HijriCalendarUtil.todayKey(),
    val gregorianLabel: String = "",
    val hijriDate: HijriDate = HijriDate(1, 1, 1448),
    val preferences: UserPreferences = UserPreferences(),
    val schedule: PrayerTimesSchedule? = null,
    val nextPrayer: NextPrayerInfo? = null,
    val todayPrayerLogs: Map<String, Boolean> = emptyMap(),
    val isTodayMenstruation: Boolean = false,
    val weeklySummary: List<DayPrayerSummary> = emptyList(),
    val cycleDays: Map<String, CycleDayEntity> = emptyMap(),
    val currentCycleDay: Int? = null,
    val nextPeriodDaysAway: Int? = null,
    val qadaFasts: Int = 0,
    val qadaPrayers: Int = 0,
    val todayDhikrTotal: Int = 0,
    val allTimeDhikrTotal: Int = 0,
    val activePreset: DhikrPreset = CuratedContent.tasbihPresets.first(),
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihCycles: Int = 0,
    val bookmarkedIds: Set<String> = emptySet(),
    val dailyHadith: LibraryItem = CuratedContent.libraryItems.first(),
    val dailyDua: LibraryItem = CuratedContent.libraryItems.first { it.type == ContentType.DUA },
    val dailyArticle: LibraryItem = CuratedContent.libraryItems.first { it.type == ContentType.ARTICLE },
    val isLocating: Boolean = false,
    val statusMessage: String? = null,
    val selectedLibraryType: ContentType? = null,
    val selectedLibraryCategory: ContentCategory = ContentCategory.ALL,
    val librarySearchQuery: String = "",
    val showBookmarksOnly: Boolean = false
) {
    val effectiveCompletedToday: Int
        get() = if (isTodayMenstruation) 5 else PrayerName.obligatory.count { todayPrayerLogs[it.key] == true }

    val weeklyCompletionPercent: Int
        get() {
            if (weeklySummary.isEmpty()) return 0
            val done = weeklySummary.sumOf { it.effectiveCompleted }
            val total = weeklySummary.size * 5
            return ((done.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }
}

private data class LocalSlice(
    val todayLogs: Map<String, Boolean>,
    val rangeLogs: Map<String, Map<String, Boolean>>,
    val cycleDays: Map<String, CycleDayEntity>,
    val todayDhikr: Int,
    val allTimeDhikr: Int,
    val bookmarks: Set<String>,
    val qada: Map<String, Int>
)

private data class EphemeralSlice(
    val nowMillis: Long,
    val activePreset: DhikrPreset,
    val tasbihCount: Int,
    val tasbihTarget: Int,
    val tasbihCycles: Int,
    val isLocating: Boolean,
    val statusMessage: String?,
    val selectedType: ContentType?,
    val selectedCategory: ContentCategory,
    val searchQuery: String,
    val bookmarksOnly: Boolean
)

class SakinaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SakinaDatabase.getInstance(application)
    private val repository = SakinaRepository(
        dao = database.sakinaDao(),
        prefsStore = PreferencesStore(application)
    )

    private val todayKey = HijriCalendarUtil.todayKey()
    private val weekStartKey = HijriCalendarUtil.addDays(todayKey, -6)

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val _activePreset = MutableStateFlow(CuratedContent.tasbihPresets.first())
    private val _tasbihCount = MutableStateFlow(0)
    private val _tasbihTarget = MutableStateFlow(33)
    private val _tasbihCycles = MutableStateFlow(0)
    private val _isLocating = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _selectedLibraryType = MutableStateFlow<ContentType?>(null)
    private val _selectedLibraryCategory = MutableStateFlow(ContentCategory.ALL)
    private val _librarySearchQuery = MutableStateFlow("")
    private val _showBookmarksOnly = MutableStateFlow(false)

    private val localSliceFlow = combine(
        repository.observePrayerLogs(todayKey),
        repository.observePrayerLogsInRange(weekStartKey, todayKey),
        repository.allCycleDaysFlow,
        repository.observeDhikrCount(todayKey),
        repository.allTimeDhikrTotalFlow,
        repository.bookmarkIdsFlow,
        repository.qadaCountersFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val todayLogs = values[0] as Map<String, Boolean>
        @Suppress("UNCHECKED_CAST")
        val rangeList = values[1] as List<com.example.data.local.PrayerLogEntity>
        @Suppress("UNCHECKED_CAST")
        val cycleList = values[2] as List<CycleDayEntity>
        val todayDhikr = values[3] as Int
        val allTimeDhikr = values[4] as Int
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[5] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val qada = values[6] as Map<String, Int>

        val rangeGrouped = rangeList.groupBy { it.dateKey }
            .mapValues { (_, list) -> list.associate { it.prayerKey to it.completed } }

        LocalSlice(
            todayLogs = todayLogs,
            rangeLogs = rangeGrouped,
            cycleDays = cycleList.associateBy { it.dateKey },
            todayDhikr = todayDhikr,
            allTimeDhikr = allTimeDhikr,
            bookmarks = bookmarks,
            qada = qada
        )
    }

    private val ephemeralSliceFlow = combine(
        _nowMillis,
        _activePreset,
        _tasbihCount,
        _tasbihTarget,
        _tasbihCycles,
        _isLocating,
        _statusMessage,
        _selectedLibraryType,
        _selectedLibraryCategory,
        _librarySearchQuery,
        _showBookmarksOnly
    ) { values ->
        EphemeralSlice(
            nowMillis = values[0] as Long,
            activePreset = values[1] as DhikrPreset,
            tasbihCount = values[2] as Int,
            tasbihTarget = values[3] as Int,
            tasbihCycles = values[4] as Int,
            isLocating = values[5] as Boolean,
            statusMessage = values[6] as String?,
            selectedType = values[7] as ContentType?,
            selectedCategory = values[8] as ContentCategory,
            searchQuery = values[9] as String,
            bookmarksOnly = values[10] as Boolean
        )
    }

    val uiState: StateFlow<SakinaUiState> = combine(
        repository.preferencesFlow,
        localSliceFlow,
        ephemeralSliceFlow
    ) { prefs, local, eph ->
        val cal = Calendar.getInstance().apply { timeInMillis = eph.nowMillis }
        val currentKey = HijriCalendarUtil.calendarToKey(cal)
        val hijri = HijriCalendarUtil.toHijri(cal)
        val schedule = PrayerTimeCalculator.calculate(
            calendar = cal,
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timezoneId = prefs.timezoneId,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrMethod,
            highLatitudeRule = prefs.highLatitudeRule
        )
        val next = PrayerTimeCalculator.findNextPrayer(schedule, cal, prefs.timezoneId)

        val s = stringsFor(prefs.language)
        val isTodayHaid = local.cycleDays[currentKey]?.isMenstruation == true

        val weekly = (0..6).map { offset ->
            val key = HijriCalendarUtil.addDays(currentKey, offset - 6)
            val isHaid = local.cycleDays[key]?.isMenstruation == true
            val logs = local.rangeLogs[key] ?: emptyMap()
            val done = PrayerName.obligatory.count { logs[it.key] == true }
            DayPrayerSummary(
                dateKey = key,
                completedCount = done,
                isMenstruation = isHaid,
                label = HijriCalendarUtil.formatWeekdayShort(key, s)
            )
        }

        val (cycleDay, nextPeriodDays) = computeCycleInsights(
            cycleDays = local.cycleDays,
            todayKey = currentKey,
            averageCycleLength = prefs.averageCycleLength
        )

        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val hadiths = CuratedContent.libraryItems.filter { it.type == ContentType.HADITH }
        val duas = CuratedContent.libraryItems.filter { it.type == ContentType.DUA }
        val articles = CuratedContent.libraryItems.filter { it.type == ContentType.ARTICLE }

        SakinaUiState(
            todayKey = currentKey,
            gregorianLabel = HijriCalendarUtil.formatGregorianFull(cal, s),
            hijriDate = hijri,
            preferences = prefs,
            schedule = schedule,
            nextPrayer = next,
            todayPrayerLogs = local.todayLogs,
            isTodayMenstruation = isTodayHaid,
            weeklySummary = weekly,
            cycleDays = local.cycleDays,
            currentCycleDay = cycleDay,
            nextPeriodDaysAway = nextPeriodDays,
            qadaFasts = local.qada["fasts"] ?: 0,
            qadaPrayers = local.qada["prayers"] ?: 0,
            todayDhikrTotal = local.todayDhikr,
            allTimeDhikrTotal = local.allTimeDhikr,
            activePreset = eph.activePreset.localized(prefs.language),
            tasbihCount = eph.tasbihCount,
            tasbihTarget = eph.tasbihTarget,
            tasbihCycles = eph.tasbihCycles,
            bookmarkedIds = local.bookmarks,
            dailyHadith = hadiths[dayOfYear % hadiths.size].localized(prefs.language),
            dailyDua = duas[dayOfYear % duas.size].localized(prefs.language),
            dailyArticle = articles[dayOfYear % articles.size].localized(prefs.language),
            isLocating = eph.isLocating,
            statusMessage = eph.statusMessage,
            selectedLibraryType = eph.selectedType,
            selectedLibraryCategory = eph.selectedCategory,
            librarySearchQuery = eph.searchQuery,
            showBookmarksOnly = eph.bookmarksOnly
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SakinaUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
        // Sync reminders whenever preferences change
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                val schedule = PrayerTimeCalculator.calculate(
                    calendar = Calendar.getInstance(),
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    timezoneId = prefs.timezoneId,
                    method = prefs.calculationMethod,
                    asrMethod = prefs.asrMethod,
                    highLatitudeRule = prefs.highLatitudeRule
                )
                try {
                    PrayerReminderScheduler.syncReminders(
                        context = getApplication(),
                        schedule = schedule,
                        timezoneId = prefs.timezoneId,
                        enabledMap = prefs.reminderEnabled
                    )
                } catch (_: Exception) {
                    // Gracefully ignore scheduling exceptions in restricted environments
                }
            }
        }
    }

    private fun computeCycleInsights(
        cycleDays: Map<String, CycleDayEntity>,
        todayKey: String,
        averageCycleLength: Int
    ): Pair<Int?, Int?> {
        val periodKeys = cycleDays.values
            .filter { it.isMenstruation }
            .map { it.dateKey }
            .sorted()
        if (periodKeys.isEmpty()) return null to null

        // Identify cycle start dates (gaps > 3 days start a new period)
        val starts = mutableListOf<String>()
        periodKeys.forEach { key ->
            val prevStart = starts.lastOrNull()
            if (prevStart == null) {
                starts.add(key)
            } else {
                val prevKey = periodKeys.lastOrNull { it < key }
                if (prevKey == null || HijriCalendarUtil.daysBetween(prevKey, key) > 3) {
                    starts.add(key)
                }
            }
        }
        val latestStart = starts.lastOrNull { it <= todayKey } ?: return null to null
        val dayOfCycle = HijriCalendarUtil.daysBetween(latestStart, todayKey) + 1
        val nextStart = HijriCalendarUtil.addDays(latestStart, averageCycleLength)
        val daysUntilNext = HijriCalendarUtil.daysBetween(todayKey, nextStart)
        return dayOfCycle to daysUntilNext
    }

    fun togglePrayerCompleted(prayer: PrayerName) {
        val state = uiState.value
        val s = stringsFor(state.preferences.language)
        if (state.isTodayMenstruation) {
            _statusMessage.value = s.msgHaidCredited
            return
        }
        val current = state.todayPrayerLogs[prayer.key] == true
        viewModelScope.launch {
            repository.setPrayerCompleted(state.todayKey, prayer, !current)
        }
    }

    fun toggleTodayMenstruation() {
        toggleMenstruationForDate(uiState.value.todayKey)
    }

    fun toggleMenstruationForDate(dateKey: String) {
        val s = stringsFor(uiState.value.preferences.language)
        viewModelScope.launch {
            val isNowHaid = repository.toggleMenstruationDay(dateKey)
            _statusMessage.value = if (isNowHaid) s.msgHaidDayMarked else s.msgHaidDayRemoved
        }
    }

    fun toggleFastingForDate(dateKey: String) {
        viewModelScope.launch {
            repository.toggleFastingDay(dateKey)
        }
    }

    fun updateNoteForDate(dateKey: String, note: String) {
        viewModelScope.launch {
            repository.updateDayNote(dateKey, note)
        }
    }

    fun adjustQadaFasts(delta: Int) {
        viewModelScope.launch {
            repository.updateQadaCounter("fasts", uiState.value.qadaFasts + delta)
        }
    }

    fun adjustQadaPrayers(delta: Int) {
        viewModelScope.launch {
            repository.updateQadaCounter("prayers", uiState.value.qadaPrayers + delta)
        }
    }

    fun selectDhikrPreset(preset: DhikrPreset) {
        _activePreset.value = preset
        _tasbihCount.value = 0
        _tasbihTarget.value = preset.defaultTarget
    }

    fun setTasbihTarget(target: Int) {
        _tasbihTarget.value = target
        if (target > 0 && _tasbihCount.value >= target) {
            _tasbihCount.value = 0
        }
    }

    fun incrementTasbih() {
        val target = _tasbihTarget.value
        val nextCount = _tasbihCount.value + 1
        if (target > 0 && nextCount >= target) {
            _tasbihCount.value = 0
            _tasbihCycles.value += 1
        } else {
            _tasbihCount.value = nextCount
        }
        viewModelScope.launch {
            repository.incrementDhikrCount(uiState.value.todayKey, 1)
        }
    }

    fun resetTasbih() {
        _tasbihCount.value = 0
        _tasbihCycles.value = 0
    }

    fun toggleBookmark(contentId: String) {
        val isBookmarked = uiState.value.bookmarkedIds.contains(contentId)
        viewModelScope.launch {
            repository.toggleBookmark(contentId, isBookmarked)
        }
    }

    fun setLibraryType(type: ContentType?) {
        _selectedLibraryType.value = type
    }

    fun setLibraryCategory(category: ContentCategory) {
        _selectedLibraryCategory.value = category
    }

    fun setLibrarySearchQuery(query: String) {
        _librarySearchQuery.value = query
    }

    fun setShowBookmarksOnly(only: Boolean) {
        _showBookmarksOnly.value = only
    }

    fun selectCity(city: CityPreset) {
        val s = stringsFor(uiState.value.preferences.language)
        viewModelScope.launch {
            repository.setCity(city)
            _statusMessage.value = s.msgCitySelected(city.nameRu)
        }
    }

    fun detectLocationByGps() {
        if (_isLocating.value) return
        val s = stringsFor(uiState.value.preferences.language)
        _isLocating.value = true
        viewModelScope.launch {
            val resolved = LocationHelper.fetchCurrentLocation(getApplication())
            _isLocating.value = false
            if (resolved != null) {
                repository.setGpsLocation(
                    name = resolved.displayName,
                    lat = resolved.latitude,
                    lng = resolved.longitude,
                    timezoneId = resolved.timezoneId
                )
                _statusMessage.value = s.msgGpsUpdated(resolved.displayName)
            } else {
                _statusMessage.value = s.msgGpsFailed
            }
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            repository.setCalculationMethod(method)
        }
    }

    fun setAsrMethod(method: AsrMethod) {
        viewModelScope.launch {
            repository.setAsrMethod(method)
        }
    }

    fun setHighLatitudeRule(rule: HighLatitudeRule) {
        viewModelScope.launch {
            repository.setHighLatitudeRule(rule)
        }
    }

    fun setReminderEnabled(prayer: PrayerName, enabled: Boolean) {
        val s = stringsFor(uiState.value.preferences.language)
        val pName = s.prayerTitle(prayer)
        viewModelScope.launch {
            repository.setReminderEnabled(prayer, enabled)
            _statusMessage.value = if (enabled) s.msgReminderOn(pName) else s.msgReminderOff(pName)
        }
    }

    fun setCycleLength(days: Int) {
        viewModelScope.launch { repository.setCycleLength(days) }
    }

    fun setPeriodLength(days: Int) {
        viewModelScope.launch { repository.setPeriodLength(days) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
