package com.zine.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import org.json.JSONArray

private const val SEASONAL_URL = "https://raw.githubusercontent.com/ZineFather/LaZine-Prayer/main/updates/seasonal.json"
private const val CHANNEL = "lazine_reminders"
private const val PREFS = "lenzin_prayer_settings"

internal fun scheduleLaZineReminders(context: Context) {
    createReminderChannel(context)
    val seasonal = PeriodicWorkRequestBuilder<SeasonalReminderWorker>(12, TimeUnit.HOURS).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "lazine_seasonal_feed", ExistingPeriodicWorkPolicy.KEEP, seasonal
    )
    WorkManager.getInstance(context).cancelUniqueWork("lazine_adhkar_reminder")
}

private fun createReminderChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= 26) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(
            CHANNEL, "LaZine reminders", NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Dhikr, Friday and seasonal Islamic reminders" })
    }
}

private fun notify(context: Context, id: Int, title: String, body: String) {
    if (Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return
    val notification = NotificationCompat.Builder(context, CHANNEL)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title).setContentText(body).setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setAutoCancel(true).build()
    context.getSystemService(NotificationManager::class.java).notify(id, notification)
}

class SeasonalReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val events = try {
                val connection = (URL(SEASONAL_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000; readTimeout = 8000; requestMethod = "GET"
                }
                val payload = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                JSONArray(payload)
            } catch (_: Exception) { JSONArray() }
            val today = LocalDate.now()
            for (i in 0 until events.length()) {
                val event = events.getJSONObject(i)
                if (applicationContext.getSharedPreferences(PREFS, 0).getBoolean("seasonal_reminders_enabled", true) && event.optString("date") == today.toString() && applicationContext.getSharedPreferences(PREFS, 0).getString("sent_event_"+today, "") != event.optString("title_en")) {
                    val ar = applicationContext.getSharedPreferences(PREFS, 0).getString("lang", "ar") == "ar"
                    notify(applicationContext, 7000 + i,
                        event.optString(if (ar) "title_ar" else "title_en"),
                        event.optString(if (ar) "body_ar" else "body_en"))
                    applicationContext.getSharedPreferences(PREFS, 0).edit().putString("sent_event_"+today, event.optString("title_en")).apply()
                }
            }
            val hijriToday = HijrahDate.from(today)
            val hijriMonth = hijriToday.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)
            val hijriDay = hijriToday.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
            if (applicationContext.getSharedPreferences(PREFS, 0).getBoolean("seasonal_reminders_enabled", true) && hijriMonth != 9 && today.dayOfWeek.value == 1) {
                val weekStart = today.with(java.time.DayOfWeek.MONDAY).toString()
                val key = "sent_ramadan_week_" + weekStart
                val prefs = applicationContext.getSharedPreferences(PREFS, 0)
                if (!prefs.getBoolean(key, false)) {
                    val hijriYear = hijriToday.get(java.time.temporal.ChronoField.YEAR_OF_ERA)
                    val nextYear = if (hijriMonth < 9) hijriYear else hijriYear + 1
                    val nextRamadan = LocalDate.from(HijrahDate.of(nextYear, 9, 1))
                    val daysLeft = ChronoUnit.DAYS.between(today, nextRamadan).coerceAtLeast(0)
                    val ar = prefs.getString("lang", "ar") == "ar"
                    notify(applicationContext, 7150,
                        if (ar) "رمضان يقترب" else "Ramadan countdown",
                        if (ar) "متبقي حوالي $daysLeft يومًا على بداية رمضان، وفقًا للتقويم الهجري التقديري." else "About $daysLeft days remain until Ramadan, based on the estimated Hijri calendar.")
                    prefs.edit().putBoolean(key, true).apply()
                }
            }
            // Hijri occasions are generated locally; the exact civil date can vary by moon sighting.
            val ar = applicationContext.getSharedPreferences(PREFS, 0).getString("lang", "ar") == "ar"
            val seasonalKey = "$hijriMonth-$hijriDay"
            val seasonalMessage = when (seasonalKey) {
                "1-1" -> if (ar) "بداية العام الهجري" to "عام هجري جديد، نسأل الله أن يجعله عام خير وطاعة." else "Islamic New Year" to "May the new Hijri year be filled with goodness and worship."
                "1-10" -> if (ar) "يوم عاشوراء" to "تذكير بصيام عاشوراء لمن أراد، مع مراعاة السنة النبوية." else "Day of Ashura" to "A reminder of the voluntary fast of Ashura."
                "3-12" -> if (ar) "ذكرى المولد النبوي" to "أكثروا من الصلاة والسلام على النبي ﷺ." else "Mawlid reminder" to "Send blessings and peace upon Prophet Muhammad ﷺ."
                "7-27" -> if (ar) "تذكير بليلة الإسراء والمعراج" to "تذكير بالسيرة والصلاة، مع العلم باختلاف أهل العلم في تخصيص هذه الليلة." else "Isra and Mi'raj reminder" to "A moment to reflect on the Seerah; scholars differ on special observances for this date."
                "8-15" -> if (ar) "منتصف شعبان" to "استعد لرمضان بالإكثار من الطاعة والعمل الصالح." else "Mid-Sha'ban" to "Prepare for Ramadan with good deeds and worship."
                "9-17" -> if (ar) "تذكير بغزوة بدر" to "تعرّف على دروس السيرة النبوية في شهر رمضان." else "Battle of Badr remembrance" to "Reflect on lessons from the Prophet's Seerah in Ramadan."
                "9-21" -> if (ar) "العشر الأواخر من رمضان" to "اجتهد في الدعاء والعبادة وتحري ليلة القدر." else "Last ten nights of Ramadan" to "Make time for prayer, remembrance, and seeking Laylat al-Qadr."
                "10-1" -> if (ar) "عيد الفطر المبارك" to "تقبل الله طاعتكم، وكل عام وأنتم بخير." else "Eid al-Fitr Mubarak" to "May Allah accept your worship. Eid Mubarak."
                "12-1" -> if (ar) "العشر الأوائل من ذي الحجة" to "أكثر من الذكر والعمل الصالح في هذه الأيام المباركة." else "First ten days of Dhul-Hijjah" to "Make the most of these blessed days with remembrance and good deeds."
                "12-9" -> if (ar) "يوم عرفة" to "يوم عظيم، تذكير بالدعاء والصيام لغير الحاج." else "Day of Arafah" to "A reminder for dua and the voluntary fast for those not performing Hajj."
                "12-10" -> if (ar) "عيد الأضحى المبارك" to "تقبل الله منا ومنكم صالح الأعمال." else "Eid al-Adha Mubarak" to "May Allah accept our good deeds."
                else -> null
            }
            if (applicationContext.getSharedPreferences(PREFS, 0).getBoolean("seasonal_reminders_enabled", true) && seasonalMessage != null) {
                val key = "sent_hijri_" + today
                if (applicationContext.getSharedPreferences(PREFS, 0).getString(key, "") != seasonalKey) {
                    notify(applicationContext, 7400, seasonalMessage.first, seasonalMessage.second)
                    applicationContext.getSharedPreferences(PREFS, 0).edit().putString(key, seasonalKey).apply()
                }
            }
            // Friday reminder is calculated locally; no server date is needed.
            if (today.dayOfWeek.value == 5 && applicationContext.getSharedPreferences(PREFS, 0).getBoolean("friday_reminder_enabled", true) && applicationContext.getSharedPreferences(PREFS, 0).getString("sent_friday", "") != today.toString()) {
                val ar = applicationContext.getSharedPreferences(PREFS, 0).getString("lang", "ar") == "ar"
                notify(applicationContext, 7100,
                    if (ar) "الجمعة" else "Friday",
                    if (ar) "لا تنسَ صلاة الجمعة، وأكثر من الصلاة على النبي ﷺ وقراءة سورة الكهف." else "Remember Jumu'ah prayer, send blessings upon the Prophet, and read Surah Al-Kahf.")
                applicationContext.getSharedPreferences(PREFS, 0).edit().putString("sent_friday", today.toString()).apply()
            }
            refreshAllPrayerWidgets(applicationContext)
            Result.success()
        } catch (_: Exception) { Result.retry() }
    }
}

class AdhkarReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(PREFS, 0)
        if (prefs.getBoolean("adhkar_enabled", true)) {
            val ar = prefs.getString("lang", "ar") == "ar"
            val phrases = if (ar) listOf(
                "سبحان الله وبحمده، سبحان الله العظيم.",
                "أستغفر الله وأتوب إليه.",
                "اللهم صل وسلم على نبينا محمد ﷺ.",
                "لا إله إلا الله وحده لا شريك له."
            ) else listOf(
                "Glory be to Allah and praise Him; glory be to Allah, the Magnificent.",
                "I seek Allah's forgiveness and repent to Him.",
                "Send blessings and peace upon Prophet Muhammad ﷺ.",
                "There is no deity except Allah, alone, without partner."
            )
            val index = ((System.currentTimeMillis() / TimeUnit.HOURS.toMillis(4)) % phrases.size).toInt()
            notify(applicationContext, 7200, if (ar) "ذكر الله" else "Remember Allah", phrases[index])
        }
        return Result.success()
    }
}
