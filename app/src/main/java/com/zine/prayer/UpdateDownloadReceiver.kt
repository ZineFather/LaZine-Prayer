package com.zine.prayer

import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class UpdateDownloadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
        val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
        val prefs = context.getSharedPreferences("lenzin_prayer_settings", 0)
        if (id == -1L || id != prefs.getLong("pending_update_download_id", -2L)) return
        val manager = context.getSystemService(DownloadManager::class.java)
        val query = DownloadManager.Query().setFilterById(id)
        manager.query(query).use { cursor ->
            if (!cursor.moveToFirst()) return
            val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            if (status != DownloadManager.STATUS_SUCCESSFUL) {
                val nm = context.getSystemService(NotificationManager::class.java)
                if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel("lazine_update_install", "LaZine Prayer updates", NotificationManager.IMPORTANCE_DEFAULT))
                nm.notify(8301, NotificationCompat.Builder(context, "lazine_update_install")
                    .setSmallIcon(android.R.drawable.stat_sys_warning)
                    .setContentTitle(if (prefs.getString("lang", "ar") == "ar") "فشل تحميل التحديث" else "Update download failed")
                    .setContentText(if (prefs.getString("lang", "ar") == "ar") "افتح مركز التحديثات وحاول مرة أخرى." else "Open Update Center and try again.")
                    .setAutoCancel(true).build())
                return
            }
        }
        val open = PendingIntent.getActivity(
            context, 8302,
            Intent(context, UpdateInstallActivity::class.java).putExtra(DownloadManager.EXTRA_DOWNLOAD_ID, id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val ar = prefs.getString("lang", "ar") == "ar"
        val nm = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel("lazine_update_install", "LaZine Prayer updates", NotificationManager.IMPORTANCE_HIGH))
        nm.notify(8300, NotificationCompat.Builder(context, "lazine_update_install")
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(if (ar) "التحديث جاهز للتثبيت" else "Update ready to install")
            .setContentText(if (ar) "اضغط هنا لفتح مُثبّت أندرويد وإكمال التحديث." else "Tap to open Android's installer and finish updating.")
            .setContentIntent(open).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_HIGH).build())
    }
}
