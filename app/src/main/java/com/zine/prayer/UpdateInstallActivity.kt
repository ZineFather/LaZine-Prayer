package com.zine.prayer

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

class UpdateInstallActivity : Activity() {
    private var downloadId: Long = -1L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
        if (downloadId == -1L) downloadId = getSharedPreferences("lenzin_prayer_settings", 0).getLong("pending_update_download_id", -1L)
        continueInstall()
    }
    override fun onResume() {
        super.onResume()
        if (downloadId != -1L && Build.VERSION.SDK_INT >= 26 && packageManager.canRequestPackageInstalls()) continueInstall()
    }
    private fun continueInstall() {
        if (downloadId == -1L) { finish(); return }
        if (Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
            Toast.makeText(this, if (getSharedPreferences("lenzin_prayer_settings",0).getString("lang","ar")=="ar") "اسمح لـ LaZine Prayer بتثبيت التطبيقات من هذا المصدر، ثم ارجع." else "Allow LaZine Prayer to install apps from this source, then return.", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
            return
        }
        val dm = getSystemService(DownloadManager::class.java)
        val uri = dm.getUriForDownloadedFile(downloadId)
        if (uri == null) {
            Toast.makeText(this, if (getSharedPreferences("lenzin_prayer_settings",0).getString("lang","ar")=="ar") "ملف التحديث غير موجود. أعد التحميل." else "Update file not found. Download it again.", Toast.LENGTH_LONG).show()
            finish(); return
        }
        val install = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try { startActivity(install) } catch (e: Exception) {
            Toast.makeText(this, if (getSharedPreferences("lenzin_prayer_settings",0).getString("lang","ar")=="ar") "تعذر فتح مثبت أندرويد." else "Could not open Android installer.", Toast.LENGTH_LONG).show()
        }
        finish()
    }
}
