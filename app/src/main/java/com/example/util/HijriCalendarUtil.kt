package com.example.util

import com.example.i18n.NoorStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int
) {
    val monthNameRu: String
        get() = HijriCalendarUtil.HIJRI_MONTHS_GENITIVE.getOrElse(month - 1) { "Мухаррама" }

    val formattedRu: String
        get() = "$day $monthNameRu $year г. х."

    fun format(strings: NoorStrings): String {
        val m = strings.hijriMonthsGen.getOrElse(month - 1) { monthNameRu }
        return "$day $m $year ${strings.hijriYearSuffix}"
    }
}

object HijriCalendarUtil {
    val HIJRI_MONTHS_GENITIVE = listOf(
        "мухаррама", "сафара", "раби уль-авваль", "раби ус-сани",
        "джумада уль-уля", "джумада уль-ахира", "раджаба", "шаабана",
        "рамадана", "шавваля", "зуль-каада", "зуль-хиджа"
    )

    val GREGORIAN_MONTHS_NOMINATIVE = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )

    val GREGORIAN_MONTHS_GENITIVE = listOf(
        "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря"
    )

    val WEEKDAYS_SHORT = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

    val WEEKDAYS_FULL = mapOf(
        Calendar.MONDAY to "Понедельник",
        Calendar.TUESDAY to "Вторник",
        Calendar.WEDNESDAY to "Среда",
        Calendar.THURSDAY to "Четверг",
        Calendar.FRIDAY to "Пятница",
        Calendar.SATURDAY to "Суббота",
        Calendar.SUNDAY to "Воскресенье"
    )

    fun todayKey(): String = calendarToKey(Calendar.getInstance())

    fun calendarToKey(cal: Calendar): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun keyToCalendar(dateKey: String): Calendar {
        val parts = dateKey.split("-")
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (parts.size == 3) {
            cal.set(Calendar.YEAR, parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR))
            cal.set(Calendar.MONTH, (parts[1].toIntOrNull() ?: 1) - 1)
            cal.set(Calendar.DAY_OF_MONTH, parts[2].toIntOrNull() ?: 1)
        }
        return cal
    }

    fun addDays(dateKey: String, delta: Int): String {
        val cal = keyToCalendar(dateKey)
        cal.add(Calendar.DAY_OF_MONTH, delta)
        return calendarToKey(cal)
    }

    fun daysBetween(startKey: String, endKey: String): Int {
        val start = keyToCalendar(startKey).timeInMillis
        val end = keyToCalendar(endKey).timeInMillis
        return ((end - start) / 86_400_000L).toInt()
    }

    fun formatGregorianFullRu(cal: Calendar): String {
        val weekday = WEEKDAYS_FULL[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = GREGORIAN_MONTHS_GENITIVE[cal.get(Calendar.MONTH)]
        return "$weekday, $day $month"
    }

    fun formatGregorianFull(cal: Calendar, strings: NoorStrings): String {
        val weekday = strings.weekdaysFull.getOrElse(cal.get(Calendar.DAY_OF_WEEK) - 1) { "" }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = strings.gregorianMonthsGen.getOrElse(cal.get(Calendar.MONTH)) { "" }
        return "$weekday, $day $month"
    }

    fun formatShortDayRu(dateKey: String): String {
        val cal = keyToCalendar(dateKey)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = GREGORIAN_MONTHS_GENITIVE[cal.get(Calendar.MONTH)]
        return "$day $month"
    }

    fun formatShortDay(dateKey: String, strings: NoorStrings): String {
        val cal = keyToCalendar(dateKey)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = strings.gregorianMonthsGen.getOrElse(cal.get(Calendar.MONTH)) { "" }
        return "$day $month"
    }

    fun formatWeekdayShort(dateKey: String, strings: NoorStrings? = null): String {
        val cal = keyToCalendar(dateKey)
        val idx = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        return strings?.weekdaysShort?.getOrElse(idx) { "" } ?: WEEKDAYS_SHORT[idx]
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int, strings: NoorStrings? = null): String {
        val list = strings?.gregorianMonthsNom ?: GREGORIAN_MONTHS_NOMINATIVE
        val monthName = list.getOrElse(monthZeroBased) { "" }
        return "$monthName $year"
    }

    fun formatTime(cal: Calendar): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time)
    }

    /**
     * Converts a Gregorian date to a civil/tabular Hijri date (Kuwaiti algorithm).
     */
    fun toHijri(cal: Calendar): HijriDate {
        val day = cal.get(Calendar.DAY_OF_MONTH).toDouble()
        var month = (cal.get(Calendar.MONTH) + 1).toDouble()
        var year = cal.get(Calendar.YEAR).toDouble()

        if (month < 3) {
            year -= 1
            month += 12
        }

        val a = floor(year / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val jd = floor(365.25 * (year + 4716.0)) + floor(30.6001 * (month + 1.0)) + day + b - 1524.5

        val z = floor(jd + 0.5)
        val l = z - 1948440.0 + 10632.0
        val n = floor((l - 1.0) / 10631.0)
        val l1 = l - 10631.0 * n + 354.0
        val j = floor((10985.0 - l1) / 5316.0) * floor((50.0 * l1) / 17719.0) +
            floor(l1 / 5670.0) * floor((43.0 * l1) / 15238.0)
        val l2 = l1 - floor((30.0 - j) / 15.0) * floor((17719.0 * j) / 50.0) -
            floor(j / 16.0) * floor((15238.0 * j) / 43.0) + 29.0
        val hMonth = floor((24.0 * l2) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l2 - floor((709.0 * hMonth) / 24.0)).toInt().coerceIn(1, 30)
        val hYear = (30.0 * n + j - 30.0).toInt()

        return HijriDate(day = hDay, month = hMonth, year = hYear)
    }
}
