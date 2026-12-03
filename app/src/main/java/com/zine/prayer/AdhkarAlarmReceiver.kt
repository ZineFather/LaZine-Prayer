package com.zine.prayer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private val adhkarTimes = listOf(
    Triple("morning", 7, "أذكار الصباح"),
    Triple("midday", 11, "ذكر الله"),
    Triple("afternoon", 15, "ذكر الله"),
    Triple("evening", 19, "أذكار المساء")
)

internal fun scheduleDailyAdhkarAlarms(context: Context) {
    val manager = context.getSystemService(AlarmManager::class.java)
    val prefs = context.getSharedPreferences("lenzin_prayer_settings", 0)
    val enabled = prefs.getBoolean("adhkar_enabled", true)
    val zone = ZoneId.systemDefault()
    val now = java.time.ZonedDateTime.now(zone)
    adhkarTimes.forEachIndexed { index, item ->
        val alarmIntent = Intent(context, AdhkarAlarmReceiver::class.java)
            .setAction("com.zine.prayer.ADHkar_REMINDER")
            .putExtra("period", item.first)
        val pi = PendingIntent.getBroadcast(
            context, 7700 + index, alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.cancel(pi)
        if (!enabled) return@forEachIndexed
        var next = LocalDate.now(zone).atTime(LocalTime.of(item.second, 0)).atZone(zone)
        if (!next.isAfter(now)) next = next.plusDays(1)
        runCatching {
            if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), pi)
            } else {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), pi)
            }
        }.onFailure {
            runCatching { manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.toInstant().toEpochMilli(), pi) }
        }
    }
}

class AdhkarAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("lenzin_prayer_settings", 0)
        scheduleDailyAdhkarAlarms(context)
        if (!prefs.getBoolean("adhkar_enabled", true)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val period = intent.getStringExtra("period") ?: "morning"
        val ar = prefs.getString("lang", "ar") == "ar"
        val title = when (period) {
            "evening" -> if (ar) "أذكار المساء" else "Evening adhkar"
            "midday", "afternoon" -> if (ar) "وقت الذكر" else "Time for dhikr"
            else -> if (ar) "أذكار الصباح" else "Morning adhkar"
        }
        val body = if (ar) "اضغط لفتح الأذكار وقراءتها." else "Tap to open and read your adhkar."
        val open = Intent(context, MainActivity::class.java)
            .putExtra("open_adhkar", true)
            .putExtra("adhkar_period", period)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val content = PendingIntent.getActivity(
            context, 7800 + when (period) { "midday" -> 1; "afternoon" -> 2; "evening" -> 3; else -> 0 }, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                "lazine_adhkar", if (ar) "تذكيرات الأذكار" else "Adhkar reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ))
        }
        manager.notify(7800 + when (period) { "midday" -> 1; "evening" -> 2; else -> 0 },
            NotificationCompat.Builder(context, "lazine_adhkar")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title).setContentText(body)
                .setContentIntent(content).setAutoCancel(true).build()
        )
    }
}
