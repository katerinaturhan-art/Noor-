package com.example.util

import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.HighLatitudeRule
import com.example.data.model.NextPrayerInfo
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.PrayerTimesSchedule
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Astronomical prayer times calculator (based on Jean Meeus / PrayTimes solar equations)
 * with high-latitude adjustments and Great-Circle Qibla bearing.
 */
object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    fun calculate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timezoneId: String,
        method: CalculationMethod,
        asrMethod: AsrMethod,
        highLatitudeRule: HighLatitudeRule
    ): PrayerTimesSchedule {
        val tz = TimeZone.getTimeZone(timezoneId)
        val localCal = (calendar.clone() as Calendar).apply {
            timeZone = tz
        }
        val year = localCal.get(Calendar.YEAR)
        val month = localCal.get(Calendar.MONTH) + 1
        val day = localCal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(localCal.timeInMillis) / 3_600_000.0

        val jDate = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        var fajr = sunAngleTime(jDate, 5.0 / 24.0, latitude, method.fajrAngle, ccw = true)
        var sunrise = sunAngleTime(jDate, 6.0 / 24.0, latitude, 0.833, ccw = true)
        var dhuhr = midDay(jDate, 12.0 / 24.0)
        var asr = asrTime(jDate, 13.0 / 24.0, latitude, asrMethod.shadowFactor)
        var sunset = sunAngleTime(jDate, 18.0 / 24.0, latitude, 0.833, ccw = false)
        var isha = if (method.ishaIntervalMinutes != null) {
            sunset + method.ishaIntervalMinutes / 60.0
        } else {
            sunAngleTime(jDate, 18.0 / 24.0, latitude, method.ishaAngle, ccw = false)
        }

        // Convert to local time zone + longitude offset
        val shift = tzOffsetHours - longitude / 15.0
        fajr += shift
        sunrise += shift
        dhuhr += shift + 2.0 / 60.0 // slight safety margin after solar transit
        asr += shift
        sunset += shift
        isha += shift

        // High-latitude adjustments (crucial for Moscow, St. Petersburg, Kazan in summer)
        val nightDuration = timeDiff(sunset, sunrise)
        val fajrInvalid = fajr.isNaN() || timeDiff(fajr, sunrise) > nightPortion(method.fajrAngle, highLatitudeRule) * nightDuration
        if (fajrInvalid) {
            val portion = nightPortion(method.fajrAngle, highLatitudeRule) * nightDuration
            fajr = fixHour(sunrise - portion)
        }

        if (method.ishaIntervalMinutes == null) {
            val ishaInvalid = isha.isNaN() || timeDiff(sunset, isha) > nightPortion(method.ishaAngle, highLatitudeRule) * nightDuration
            if (ishaInvalid) {
                val portion = nightPortion(method.ishaAngle, highLatitudeRule) * nightDuration
                isha = fixHour(sunset + portion)
            }
        }

        val rawTimes = listOf(
            PrayerName.FAJR to fajr,
            PrayerName.SUNRISE to sunrise,
            PrayerName.DHUHR to dhuhr,
            PrayerName.ASR to asr,
            PrayerName.MAGHRIB to sunset,
            PrayerName.ISHA to isha
        )

        val entries = rawTimes.map { (prayer, hoursRaw) ->
            val h = if (hoursRaw.isNaN()) 12.0 else fixHour(hoursRaw)
            val roundedMinutes = kotlin.math.round(h * 60.0).toInt() % (24 * 60)
            val hour = (roundedMinutes / 60) % 24
            val minute = roundedMinutes % 60
            PrayerTimeEntry(prayer, hour, minute, hour * 60 + minute)
        }

        val dateKey = "%04d-%02d-%02d".format(year, month, day)
        val qibla = calculateQiblaBearing(latitude, longitude)

        return PrayerTimesSchedule(
            dateKey = dateKey,
            entries = entries,
            qiblaDegrees = qibla
        )
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LNG)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)
        val dLambda = lambdaK - lambda
        val y = sin(dLambda)
        val x = cos(phi) * tan(phiK) - sin(phi) * cos(dLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun findNextPrayer(
        schedule: PrayerTimesSchedule,
        nowCalendar: Calendar,
        timezoneId: String
    ): NextPrayerInfo {
        val tz = TimeZone.getTimeZone(timezoneId)
        val localNow = (nowCalendar.clone() as Calendar).apply { timeZone = tz }
        val nowSeconds = localNow.get(Calendar.HOUR_OF_DAY) * 3600L +
            localNow.get(Calendar.MINUTE) * 60L +
            localNow.get(Calendar.SECOND)

        val obligatoryEntries = schedule.entries.filter { it.prayer.isObligatory }
        for (entry in obligatoryEntries) {
            val targetSeconds = entry.totalMinutes * 60L
            if (targetSeconds > nowSeconds) {
                return NextPrayerInfo(
                    prayer = entry.prayer,
                    timeFormatted = entry.formatted,
                    remainingSeconds = targetSeconds - nowSeconds,
                    isTomorrow = false
                )
            }
        }

        // Next prayer is tomorrow's Fajr
        val fajr = obligatoryEntries.first()
        val remaining = (24L * 3600L - nowSeconds) + fajr.totalMinutes * 60L
        return NextPrayerInfo(
            prayer = fajr.prayer,
            timeFormatted = fajr.formatted,
            remainingSeconds = remaining,
            isTomorrow = true
        )
    }

    private fun nightPortion(angle: Double, rule: HighLatitudeRule): Double = when (rule) {
        HighLatitudeRule.MIDDLE_OF_NIGHT -> 0.5
        HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
        HighLatitudeRule.ANGLE_BASED -> angle / 60.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = darcsin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun midDay(jDate: Double, time: Double): Double {
        val (_, eqt) = sunPosition(jDate + time)
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(
        jDate: Double,
        time: Double,
        lat: Double,
        angle: Double,
        ccw: Boolean
    ): Double {
        val (decl, _) = sunPosition(jDate + time)
        val noon = midDay(jDate, time)
        val cosVal = (-dsin(angle) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))
        if (cosVal < -1.0 || cosVal > 1.0) return Double.NaN
        val t = darccos(cosVal) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun asrTime(jDate: Double, time: Double, lat: Double, factor: Int): Double {
        val (decl, _) = sunPosition(jDate + time)
        val angle = -darccot(factor + dtan(abs(lat - decl)))
        return sunAngleTime(jDate, time, lat, angle, ccw = false)
    }

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun darcsin(x: Double) = Math.toDegrees(asin(x))
    private fun darccos(x: Double) = Math.toDegrees(acos(x))
    private fun darccot(x: Double) = Math.toDegrees(atan(1.0 / x))
    private fun darctan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun timeDiff(time1: Double, time2: Double): Double = fixHour(time2 - time1)
}
