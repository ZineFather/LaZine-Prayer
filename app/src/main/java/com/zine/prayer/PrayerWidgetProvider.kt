package com.zine.prayer

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoUnit

class PrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val prefs = context.getSharedPreferences("lenzin_prayer_settings", 0)
        val city = when (prefs.getString("city", "alex")) {
            "cairo" -> Triple(30.0444, 31.2357, "Africa/Cairo")
            "mecca" -> Triple(21.4225, 39.8262, "Asia/Riyadh")
            else -> Triple(31.2001, 29.9187, "Africa/Cairo")
        }
        val zone = ZoneId.of(city.third)
        val today = LocalDate.now(zone)
        val hijri = HijrahDate.from(today)
        val hijriYear = hijri.get(java.time.temporal.ChronoField.YEAR)
        val ramadan = HijrahDate.of(hijriYear + if (hijri.get(java.time.temporal.ChronoField.MONTH_OF_YEAR) >= 9) 1 else 0, 9, 1)
        val days = ChronoUnit.DAYS.between(hijri, ramadan).coerceAtLeast(0)
        val prayers = PrayerCalculator.calculate(today, city.first, city.second, zone,
            prefs.getBoolean("hanafi", false),
            listOf("fajr", "dhuhr", "asr", "maghrib", "isha").associateWith { prefs.getInt("off_$it", 0) },
            prefs.getString("method", "egypt") ?: "egypt")
        val ar = prefs.getString("lang", "ar") == "ar"
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_prayer)
            views.setTextViewText(R.id.widget_title, if (ar) "LaZine Prayer" else "LaZine Prayer")
            views.setTextViewText(R.id.widget_ramadan, if (ar) "متبقي $days يوم على رمضان" else "$days days until Ramadan")
            val lines = prayers.entries().joinToString("\n") { (key, value) ->
                val name = if (ar) (mapOf("fajr" to "الفجر", "sunrise" to "الشروق", "dhuhr" to "الظهر", "asr" to "العصر", "maghrib" to "المغرب", "isha" to "العشاء")[key] ?: key) else key.replaceFirstChar { it.uppercase() }
                "$name     ${PrayerCalculator.format(value, if (ar) "ar" else "en")}"
            }
            views.setTextViewText(R.id.widget_times, lines)
            manager.updateAppWidget(id, views)
        }
    }
}
