package com.zine.prayer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.provider.Settings

class AdhanPlaybackService : Service() {
    private var player: MediaPlayer? = null
    private val notificationId = 8100
    private val channelId = "prayer_adhan_v3"
    private var currentPrayer = "prayer"
    private var controlsRegistered = false
    private var lastAlarmVolume = -1
    private var mutedFallbackPosted = false
    private val audioManager by lazy { getSystemService(AudioManager::class.java) }

    private val ringerModeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                switchToSilentNotification()
            }
        }
    }

    private val alarmVolumeObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
            if (lastAlarmVolume >= 0 && currentVolume < lastAlarmVolume) {
                switchToSilentNotification()
            }
            lastAlarmVolume = currentVolume
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlayback()
            return START_NOT_STICKY
        }

        val prayer = intent?.getStringExtra("prayer") ?: "prayer"
        currentPrayer = prayer
        mutedFallbackPosted = false
        ensureChannel()
        startForeground(notificationId, buildNotification(prayer))
        registerAudioControls()

        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL ||
            audioManager.getStreamVolume(AudioManager.STREAM_ALARM) == 0
        ) {
            switchToSilentNotification()
            return START_NOT_STICKY
        }

        stopPlayerOnly()
        try {
            val prefs = getSharedPreferences("lenzin_prayer_settings", MODE_PRIVATE)
            val customUri = prefs.getString("custom_adhan_uri", null)
            val selectedVoice = prefs.getString("adhan_voice", "adam") ?: "adam"
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val media = MediaPlayer()
            player = media
            media.setAudioAttributes(attributes)
            media.setWakeMode(applicationContext, android.os.PowerManager.PARTIAL_WAKE_LOCK)
            media.setVolume(1.0f, 1.0f)
            media.isLooping = false
            media.setOnCompletionListener { stopPlayback() }
            media.setOnErrorListener { _, _, _ -> stopPlayback(); true }
            if (customUri != null) {
                media.setDataSource(this, Uri.parse(customUri))
                media.setOnPreparedListener { mp -> if (player === mp) mp.start() }
                media.prepareAsync()
            } else {
                val audioRes = when (selectedVoice) {
                    "sabah" -> R.raw.adhan_sabah
                    "aqib" -> R.raw.adhan_aqib
                    "andrewler" -> R.raw.adhan_andrewler
                    "ejaz215" -> R.raw.adhan_ejaz215
                    "makkah2013" -> R.raw.adhan_makkah
                    else -> R.raw.adhan
                }
                val afd = resources.openRawResourceFd(audioRes)
                media.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                media.setOnPreparedListener { mp -> if (player === mp) mp.start() }
                media.prepareAsync()
            }
        } catch (_: Exception) {
            stopPlayback()
        }
        return START_NOT_STICKY
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            if (manager.getNotificationChannel(channelId) == null) {
                val channel = NotificationChannel(
                    channelId,
                    "Full Adhan",
                    NotificationManager.IMPORTANCE_LOW
                )
                channel.description = "Full offline Adhan playback"
                channel.setSound(null, null)
                manager.createNotificationChannel(channel)
            }
            if (manager.getNotificationChannel("prayer_silent_v2") == null) {
                val silent = NotificationChannel(
                    "prayer_silent_v2",
                    "Silent prayer notifications",
                    NotificationManager.IMPORTANCE_LOW
                )
                silent.description = "Silent prayer alerts when the phone is muted"
                silent.setSound(null, null)
                silent.enableVibration(false)
                manager.createNotificationChannel(silent)
            }
        }
    }

    private fun buildNotification(prayer: String): Notification {
        val prefs = getSharedPreferences("lenzin_prayer_settings", MODE_PRIVATE)
        val arabic = prefs.getString("lang", "ar") == "ar"
        val names = if (arabic) {
            mapOf("fajr" to "الفجر", "dhuhr" to "الظهر", "asr" to "العصر",
                "maghrib" to "المغرب", "isha" to "العشاء")
        } else {
            mapOf("fajr" to "Fajr", "dhuhr" to "Dhuhr", "asr" to "Asr",
                "maghrib" to "Maghrib", "isha" to "Isha")
        }
        val title = if (arabic) "حان موعد صلاة ${names[prayer] ?: prayer}"
            else "It is time for ${names[prayer] ?: prayer}"
        val stopIntent = Intent(this, PrayerAlarmReceiver::class.java)
            .setAction("com.zine.prayer.STOP_ADHAN")
            .putExtra("prayer", prayer)
        val stopPendingIntent = PendingIntent.getBroadcast(
            this, 8101, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openIntent = PendingIntent.getActivity(
            this, 8102, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopLabel = if (arabic) "إيقاف الأذان" else "Stop Adhan"
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(if (arabic) "LaZine Prayer • الأذان يعمل الآن" else "LaZine Prayer • Adhan is playing")
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, stopLabel, stopPendingIntent)
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .build()
    }

    private fun registerAudioControls() {
        if (controlsRegistered) return
        lastAlarmVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
        registerReceiver(ringerModeReceiver, IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION))
        contentResolver.registerContentObserver(
            Settings.System.getUriFor(Settings.System.VOLUME_ALARM),
            false,
            alarmVolumeObserver
        )
        controlsRegistered = true
    }

    private fun unregisterAudioControls() {
        if (!controlsRegistered) return
        runCatching { unregisterReceiver(ringerModeReceiver) }
        runCatching { contentResolver.unregisterContentObserver(alarmVolumeObserver) }
        controlsRegistered = false
        lastAlarmVolume = -1
    }

    private fun switchToSilentNotification() {
        if (mutedFallbackPosted) return
        mutedFallbackPosted = true
        stopPlayerOnly()

        val prefs = getSharedPreferences("lenzin_prayer_settings", MODE_PRIVATE)
        val arabic = prefs.getString("lang", "ar") == "ar"
        val names = if (arabic) {
            mapOf("fajr" to "الفجر", "dhuhr" to "الظهر", "asr" to "العصر",
                "maghrib" to "المغرب", "isha" to "العشاء")
        } else {
            mapOf("fajr" to "Fajr", "dhuhr" to "Dhuhr", "asr" to "Asr",
                "maghrib" to "Maghrib", "isha" to "Isha")
        }
        val openIntent = PendingIntent.getActivity(
            this, 8102, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val silentBuilder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, "prayer_silent_v2")
        } else {
            Notification.Builder(this)
        }
        val notification = silentBuilder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(
                if (arabic) "حان موعد صلاة ${names[currentPrayer] ?: currentPrayer}"
                else "It is time for ${names[currentPrayer] ?: currentPrayer}"
            )
            .setContentText(
                if (arabic) "تم كتم الأذان حسب وضع صوت الهاتف"
                else "Adhan muted by your phone's sound mode"
            )
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_ALARM)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        getSystemService(NotificationManager::class.java).cancel(notificationId)
        getSystemService(NotificationManager::class.java).notify(currentPrayer.hashCode(), notification)
        stopSelf()
    }

    private fun stopPlayerOnly() {
        try {
            player?.setOnCompletionListener(null)
            player?.setOnErrorListener(null)
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    private fun stopPlayback() {
        stopPlayerOnly()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        getSystemService(NotificationManager::class.java).cancel(notificationId)
        stopSelf()
    }

    override fun onDestroy() {
        unregisterAudioControls()
        stopPlayerOnly()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.zine.prayer.STOP_ADHAN_PLAYBACK"
    }
}
