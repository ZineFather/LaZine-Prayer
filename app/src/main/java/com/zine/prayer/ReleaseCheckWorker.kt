package com.zine.prayer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ReleaseCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val connection = (URL("https://api.github.com/repos/ZineFather/LaZine-Prayer/releases/latest").openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LaZine-Prayer")
            }
            val data = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            connection.disconnect()
            val tag = data.optString("tag_name")
            val remote = Regex("[0-9]+([.][0-9]+)+").find("$tag ${data.optString("name")}")?.value ?: return Result.success()
            val current = applicationContext.packageManager.getPackageInfo(applicationContext.packageName, 0).versionName ?: "0"
            if (compare(remote, current) > 0) {
                val prefs = applicationContext.getSharedPreferences("lenzin_prayer_settings", 0)
                if (prefs.getString("last_update_notified_version", "") != remote) {
                    postNotification(remote, data.optString("body"))
                    prefs.edit().putString("last_update_notified_version", remote).apply()
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun compare(a: String, b: String): Int {
        val x = a.split(".").map { it.toIntOrNull() ?: 0 }
        val y = b.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) {
            val c = (x.getOrNull(i) ?: 0).compareTo(y.getOrNull(i) ?: 0)
            if (c != 0) return c
        }
        return 0
    }

    private fun postNotification(version: String, body: String) {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel("release_updates", "تحديثات التطبيق", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val intent = Intent(applicationContext, UpdateActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pending = PendingIntent.getActivity(applicationContext, 9107, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val arabic = applicationContext.getSharedPreferences("lenzin_prayer_settings", 0).getString("lang", "ar") == "ar"
        val title = if (arabic) "تحديث جديد متاح • LaZine Prayer $version" else "New update available • LaZine Prayer $version"
        val text = if (arabic) "اضغط لعرض سجل التغييرات وتنزيل الإصدار الجديد." else "Tap to review the changelog and download the new version."
        val notification = NotificationCompat.Builder(applicationContext, "release_updates")
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(9107, notification)
    }
}
