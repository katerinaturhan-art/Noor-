package com.example.data.model

import com.example.i18n.AppLanguage

enum class PrayerName(
    val key: String,
    val titleRu: String,
    val arabicName: String,
    val isObligatory: Boolean = true
) {
    FAJR("fajr", "Фаджр", "الفجر", true),
    SUNRISE("sunrise", "Восход", "الشروق", false),
    DHUHR("dhuhr", "Зухр", "الظهر", true),
    ASR("asr", "Аср", "العصر", true),
    MAGHRIB("maghrib", "Магриб", "المغرب", true),
    ISHA("isha", "Иша", "العشاء", true);

    companion object {
        val obligatory: List<PrayerName> = entries.filter { it.isObligatory }
    }
}

enum class CalculationMethod(
    val id: String,
    val titleRu: String,
    val shortTitle: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null
) {
    DUM_RF("dum_rf", "ДУМ РФ (16° / 15°)", "ДУМ РФ", 16.0, 15.0),
    MWL("mwl", "Всемирная исламская лига (18° / 17°)", "MWL", 18.0, 17.0),
    ISNA("isna", "Северная Америка, ISNA (15° / 15°)", "ISNA", 15.0, 15.0),
    UMM_AL_QURA("umm_al_qura", "Умм аль-Кура, Мекка (18.5° / 90 мин)", "Умм аль-Кура", 18.5, 0.0, 90),
    EGYPT("egypt", "Египетское управление (19.5° / 17.5°)", "Египет", 19.5, 17.5),
    KARACHI("karachi", "Университет Карачи (18° / 18°)", "Карачи", 18.0, 18.0),
    DIYANET("diyanet", "Диянет, Турция (18° / 17°)", "Диянет", 18.0, 17.0);

    companion object {
        fun fromId(id: String): CalculationMethod = entries.find { it.id == id } ?: DUM_RF
    }
}

enum class AsrMethod(val id: String, val titleRu: String, val shadowFactor: Int) {
    SHAFII("shafii", "Шафии, Малики, Ханбали", 1),
    HANAFI("hanafi", "Ханафи", 2);

    companion object {
        fun fromId(id: String): AsrMethod = entries.find { it.id == id } ?: SHAFII
    }
}

enum class HighLatitudeRule(val id: String, val titleRu: String) {
    MIDDLE_OF_NIGHT("middle", "Середина ночи"),
    ONE_SEVENTH("seventh", "1/7 ночи"),
    ANGLE_BASED("angle", "По углу");

    companion object {
        fun fromId(id: String): HighLatitudeRule = entries.find { it.id == id } ?: MIDDLE_OF_NIGHT
    }
}

data class CityPreset(
    val id: String,
    val nameRu: String,
    val countryRu: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String
)

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val hour: Int,
    val minute: Int,
    val totalMinutes: Int
) {
    val formatted: String
        get() = "%02d:%02d".format(hour, minute)
}

data class PrayerTimesSchedule(
    val dateKey: String,
    val entries: List<PrayerTimeEntry>,
    val qiblaDegrees: Double
) {
    fun entryFor(prayer: PrayerName): PrayerTimeEntry? = entries.find { it.prayer == prayer }
}

data class NextPrayerInfo(
    val prayer: PrayerName,
    val timeFormatted: String,
    val remainingSeconds: Long,
    val isTomorrow: Boolean
) {
    val countdownFormatted: String
        get() {
            val h = remainingSeconds / 3600
            val m = (remainingSeconds % 3600) / 60
            val s = remainingSeconds % 60
            return if (h > 0) "%d ч %02d мин %02d с".format(h, m, s)
            else "%02d мин %02d с".format(m, s)
        }
}

enum class ThemeMode(val id: String, val titleRu: String) {
    SYSTEM("system", "Системная"),
    LIGHT("light", "Светлая"),
    DARK("dark", "Тёмная");

    companion object {
        fun fromId(id: String): ThemeMode = entries.find { it.id == id } ?: SYSTEM
    }
}

data class DhikrPreset(
    val id: String,
    val titleRu: String,
    val arabic: String,
    val transliteration: String,
    val translationRu: String,
    val virtueRu: String,
    val defaultTarget: Int
)

enum class ContentType(val titleRu: String) {
    HADITH("Хадисы"),
    DUA("Дуа"),
    ARTICLE("Статьи")
}

enum class ContentCategory(val titleRu: String) {
    ALL("Все"),
    LIFESTYLE("Образ жизни"),
    MODEST_FASHION("Мода"),
    SELF_DEV("Саморазвитие"),
    MORNING("Утро"),
    EVENING("Вечер"),
    PEACE("Спокойствие"),
    FAMILY("Семья"),
    HAID("В дни хайда")
}

data class LibraryItem(
    val id: String,
    val type: ContentType,
    val category: ContentCategory,
    val titleRu: String,
    val subtitleRu: String,
    val bodyRu: String,
    val arabic: String? = null,
    val transliteration: String? = null,
    val source: String,
    val readTimeMinutes: Int = 2,
    val recommendedCount: Int = 1,
    val takeawayRu: String? = null
)

data class DayPrayerSummary(
    val dateKey: String,
    val completedCount: Int,
    val isMenstruation: Boolean,
    val label: String
) {
    val effectiveCompleted: Int get() = if (isMenstruation) 5 else completedCount
    val progressFraction: Float get() = effectiveCompleted / 5f
}

data class UserPreferences(
    val locationName: String = "Москва",
    val latitude: Double = 55.7558,
    val longitude: Double = 37.6173,
    val timezoneId: String = "Europe/Moscow",
    val isGpsLocation: Boolean = false,
    val calculationMethod: CalculationMethod = CalculationMethod.DUM_RF,
    val asrMethod: AsrMethod = AsrMethod.SHAFII,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val reminderEnabled: Map<PrayerName, Boolean> = mapOf(
        PrayerName.FAJR to true,
        PrayerName.DHUHR to true,
        PrayerName.ASR to true,
        PrayerName.MAGHRIB to true,
        PrayerName.ISHA to true
    ),
    val averageCycleLength: Int = 28,
    val averagePeriodLength: Int = 6,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.RU
)
