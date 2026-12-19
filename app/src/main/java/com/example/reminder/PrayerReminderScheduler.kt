package com.example.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.model.PrayerName
import com.example.data.model.PrayerTimesSchedule
import java.util.Calendar
import java.util.TimeZone

object PrayerReminderScheduler {

    fun syncReminders(
        context: Context,
        schedule: PrayerTimesSchedule,
        timezoneId: String,
        enabledMap: Map<PrayerName, Boolean>
    ) {
        PrayerReminderReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val tz = TimeZone.getTimeZone(timezoneId)
        val nowMillis = System.currentTimeMillis()

        PrayerName.obligatory.forEachIndexed { index, prayer ->
            val requestCode = 2000 + index
            val entry = schedule.entryFor(prayer)
            val isEnabled = enabledMap[prayer] == true

            val intent = Intent(context, PrayerReminderReceiver::class.java).apply {
                putExtra(PrayerReminderReceiver.EXTRA_PRAYER_TITLE, prayer.titleRu)
                putExtra(PrayerReminderReceiver.EXTRA_PRAYER_TIME, entry?.formatted ?: "")
                putExtra(PrayerReminderReceiver.EXTRA_REQUEST_CODE, requestCode)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!isEnabled || entry == null) {
                alarmManager.cancel(pendingIntent)
            } else {
                val trigger = Calendar.getInstance(tz).apply {
                    set(Calendar.HOUR_OF_DAY, entry.hour)
                    set(Calendar.MINUTE, entry.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= nowMillis + 1000L) {
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                }
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    trigger.timeInMillis,
                    pendingIntent
                )
            }
        }
    }
}
