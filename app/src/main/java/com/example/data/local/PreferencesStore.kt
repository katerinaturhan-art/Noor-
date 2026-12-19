package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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

private val Context.sakinaDataStore: DataStore<Preferences> by preferencesDataStore(name = "sakina_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val IS_GPS = booleanPreferencesKey("is_gps")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIGH_LAT_RULE = stringPreferencesKey("high_lat_rule")
        val CYCLE_LENGTH = intPreferencesKey("cycle_length")
        val PERIOD_LENGTH = intPreferencesKey("period_length")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language_code")

        fun reminderKey(prayer: PrayerName) = booleanPreferencesKey("reminder_${prayer.key}")
    }

    val preferencesFlow: Flow<UserPreferences> = context.sakinaDataStore.data.map { prefs ->
        val reminders = PrayerName.obligatory.associateWith { prayer ->
            prefs[Keys.reminderKey(prayer)] ?: true
        }
        UserPreferences(
            locationName = prefs[Keys.LOCATION_NAME] ?: "Москва",
            latitude = prefs[Keys.LATITUDE] ?: 55.7558,
            longitude = prefs[Keys.LONGITUDE] ?: 37.6173,
            timezoneId = prefs[Keys.TIMEZONE_ID] ?: "Europe/Moscow",
            isGpsLocation = prefs[Keys.IS_GPS] ?: false,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: CalculationMethod.DUM_RF.id),
            asrMethod = AsrMethod.fromId(prefs[Keys.ASR_METHOD] ?: AsrMethod.SHAFII.id),
            highLatitudeRule = HighLatitudeRule.fromId(prefs[Keys.HIGH_LAT_RULE] ?: HighLatitudeRule.MIDDLE_OF_NIGHT.id),
            reminderEnabled = reminders,
            averageCycleLength = prefs[Keys.CYCLE_LENGTH] ?: 28,
            averagePeriodLength = prefs[Keys.PERIOD_LENGTH] ?: 6,
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.id),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.RU.code)
        )
    }

    suspend fun setCity(city: CityPreset) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.LOCATION_NAME] = city.nameRu
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.TIMEZONE_ID] = city.timezoneId
            prefs[Keys.IS_GPS] = false
        }
    }

    suspend fun setGpsLocation(name: String, latitude: Double, longitude: Double, timezoneId: String) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.LOCATION_NAME] = name
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
            prefs[Keys.TIMEZONE_ID] = timezoneId
            prefs[Keys.IS_GPS] = true
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.CALC_METHOD] = method.id
        }
    }

    suspend fun setAsrMethod(method: AsrMethod) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.ASR_METHOD] = method.id
        }
    }

    suspend fun setHighLatitudeRule(rule: HighLatitudeRule) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.HIGH_LAT_RULE] = rule.id
        }
    }

    suspend fun setReminderEnabled(prayer: PrayerName, enabled: Boolean) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.reminderKey(prayer)] = enabled
        }
    }

    suspend fun setCycleLength(days: Int) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.CYCLE_LENGTH] = days.coerceIn(21, 40)
        }
    }

    suspend fun setPeriodLength(days: Int) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.PERIOD_LENGTH] = days.coerceIn(3, 10)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.id
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sakinaDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }
}
