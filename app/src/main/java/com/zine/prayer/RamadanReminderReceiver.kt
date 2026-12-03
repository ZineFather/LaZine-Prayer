package com.zine.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat

class RamadanReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val kind = intent.getStringExtra("kind") ?: return
        val prefs = context.getSharedPreferences("lenzin_prayer_settings", 0)
        val enabled = if (kind == "suhoor") prefs.getBoolean("ramadan_suhoor_enabled", false)
            else prefs.getBoolean("ramadan_iftar_enabled", false)
        if (!enabled || runCatching { java.time.chrono.HijrahDate.from(java.time.LocalDate.now()).get(java.time.temporal.ChronoField.MONTH_OF_YEAR) != 9 }.getOrDefault(true)) return
        val ar = prefs.getString("lang", "ar") == "ar"
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                "lazine_ramadan", if (ar) "تنبيهات رمضان" else "Ramadan reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = if (ar) "تذكيرات السحور والإفطار" else "Suhoor and Iftar reminders" })
        }
        val title = when (kind) {
            "suhoor" -> if (ar) "اقترب موعد الإمساك" else "Suhoor is ending soon"
            else -> if (ar) "حان وقت الإفطار" else "Time for Iftar"
        }
        val body = when (kind) {
            "suhoor" -> if (ar) "باقي نحو 30 دقيقة على الفجر. راجع توقيت مدينتك." else "About 30 minutes until Fajr. Check your local prayer time."
            else -> if (ar) "تقبّل الله صيامكم. حان وقت المغرب والإفطار حسب مواقيت مدينتك." else "May your fast be accepted. Maghrib and Iftar time has arrived for your selected city."
        }
        val notification = NotificationCompat.Builder(context, "lazine_ramadan")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .build()
        manager.notify(if (kind == "suhoor") 7301 else 7302, notification)
    }
}
