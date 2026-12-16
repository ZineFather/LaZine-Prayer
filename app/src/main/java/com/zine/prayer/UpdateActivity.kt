package com.zine.prayer

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class UpdateActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var notes: TextView
    private lateinit var check: Button
    private lateinit var download: Button
    private lateinit var installed: TextView
    private lateinit var latest: TextView
    private var apkUrl: String? = null
    private var apkName = "LaZinePrayer-update.apk"
    private var updateAvailable = false
    private var isArabic = true

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun installedVersion() = packageManager.getPackageInfo(packageName, 0).versionName ?: "0"
    private fun compareVersions(a: String, b: String): Int {
        val x = a.split(".").map { it.toIntOrNull() ?: 0 }
        val y = b.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) {
            val d = (x.getOrNull(i) ?: 0).compareTo(y.getOrNull(i) ?: 0)
            if (d != 0) return d
        }
        return 0
    }

    private fun shape(color: Int, radius: Int, stroke: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = if (isArabic) Gravity.RIGHT else Gravity.LEFT
            textDirection = if (isArabic) View.TEXT_DIRECTION_RTL else View.TEXT_DIRECTION_LTR
            includeFontPadding = true
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(17), dp(18), dp(17))
        background = shape(0xFF111923.toInt(), 20, 0xFF25364A.toInt())
    }

    private fun addGap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isArabic = getSharedPreferences("lenzin_prayer_settings", 0).getString("lang", "ar") == "ar"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val statusBarId = resources.getIdentifier("status_bar_height", "dimen", "android")
            val statusBarInset = if (statusBarId > 0) resources.getDimensionPixelSize(statusBarId) else dp(24)
            setPadding(dp(20), statusBarInset + dp(16), dp(20), dp(28))
            setBackgroundColor(0xFF070B11.toInt())
            layoutDirection = if (isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = label("LaZine Prayer", 23f, 0xFFF4F7FB.toInt(), true)
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label(if (isArabic) "التحديثات" else "UPDATES", 11f, 0xFF82B9F5.toInt(), true))
        root.addView(top)
        addGap(root, 22)

        val hero = card().apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF142B43.toInt(), 0xFF101923.toInt())
            ).apply { cornerRadius = dp(22).toFloat(); setStroke(dp(1), 0xFF29496A.toInt()) }
        }
        hero.addView(label(if (isArabic) "مركز التحديثات" else "UPDATE CENTER", 11f, 0xFF91C5FF.toInt(), true))
        addGap(hero, 9)
        hero.addView(label(if (isArabic) "خلّ تطبيقك محدّثًا" else "Keep your app up to date", 21f, 0xFFFFFFFF.toInt(), true))
        addGap(hero, 5)
        hero.addView(label(if (isArabic) "آخر إصدار وسجل تغييراته وملف التحديث المناسب لجهازك في مكان واحد." else "Check the latest release and review what changed before downloading.", 13f, 0xFFBDCAD8.toInt()))
        root.addView(hero)
        addGap(root, 14)

        val versions = card()
        versions.addView(label(if (isArabic) "إصدارات التطبيق" else "VERSION DETAILS", 11f, 0xFF91A8C0.toInt(), true))
        addGap(versions, 12)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val currentBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        currentBox.addView(label(if (isArabic) "الإصدار المثبّت" else "INSTALLED", 11f, 0xFF9EADBD.toInt()))
        installed = label(installedVersion(), 18f, 0xFFF4F7FB.toInt(), true)
        currentBox.addView(installed)
        val latestBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.RIGHT }
        latestBox.addView(label(if (isArabic) "أحدث إصدار" else "LATEST RELEASE", 11f, 0xFF9EADBD.toInt()))
        val cached = getSharedPreferences("update_center_cache", 0)
        val cachedVersion = cached.getString("latest_version", null)
        latest = label(cachedVersion ?: if (isArabic) "جارٍ الفحص..." else "Checking...", 18f, 0xFF82B9F5.toInt(), true)
        latestBox.addView(latest)
        row.addView(currentBox, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(latestBox)
        versions.addView(row)
        addGap(versions, 12)
        status = label(if (isArabic) "جارٍ جلب حالة التحديثات..." else "Loading update status...", 13f, 0xFFB9C6D4.toInt())
        versions.addView(status)
        root.addView(versions)
        addGap(root, 14)

        val changelog = card()
        val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        heading.addView(label(if (isArabic) "سجل تغييرات أحدث إصدار" else "LATEST RELEASE NOTES", 15f, 0xFFF4F7FB.toInt(), true), LinearLayout.LayoutParams(0, -2, 1f))
        heading.addView(label(if (isArabic) "التغييرات" else "CHANGES", 10f, 0xFF6F9CC8.toInt(), true))
        changelog.addView(heading)
        addGap(changelog, 10)
        val cachedBody = cached.getString("latest_body", null)
        notes = label(if (cachedBody != null) formatReleaseNotes(cachedBody) else if (isArabic) "جارٍ تحميل سجل تغييرات أحدث إصدار..." else "Loading the latest release notes...", 13f, 0xFFD1DBE5.toInt()).apply { setLinkTextColor(0xFF82B9F5.toInt()); linksClickable = true; movementMethod = LinkMovementMethod.getInstance() }
        notes.setLineSpacing(dp(4).toFloat(), 1f)
        changelog.addView(notes)
        root.addView(changelog)
        addGap(root, 18)

        check = Button(this).apply {
            text = if (isArabic) "فحص التحديثات" else "Check for updates"
            textSize = 14f
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            background = shape(0xFF245F9B.toInt(), 14)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { checkUpdates() }
        }
        root.addView(check, LinearLayout.LayoutParams(-1, dp(52)))
        addGap(root, 10)
        download = Button(this).apply {
            text = if (isArabic) "تحميل التحديث" else "Download update"
            textSize = 14f
            isAllCaps = false
            isEnabled = false
            setTextColor(0xFFFFFFFF.toInt())
            background = shape(0xFF1B344C.toInt(), 14)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener { startDownload() }
        }
        root.addView(download, LinearLayout.LayoutParams(-1, dp(52)))
        addGap(root, 12)
        root.addView(label(
            if (isArabic) "يتم اختيار ملف APK المناسب تلقائيًا حسب نسخة التطبيق المثبّتة." else "The matching APK is selected automatically for your installed app.",
            11f, 0xFF7F8D9B.toInt()
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0xFF070B11.toInt())
            addView(root)
        }
        setContentView(scroll)
        if (cachedBody != null) status.text = if (isArabic) "آخر سجل تغييرات محفوظ: $cachedVersion" else "Cached release notes: $cachedVersion"
        checkUpdates()
    }

    private fun checkUpdates() {
        check.isEnabled = false
        status.text = if (isArabic) "جارٍ الاتصال بـ GitHub وفحص الإصدار..." else "Connecting to GitHub and checking..."
        thread {
            var connection: HttpURLConnection? = null
            try {
                connection = URL("https://api.github.com/repos/ZineFather/LaZine-Prayer/releases/latest")
                    .openConnection() as HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("User-Agent", "LaZine-Prayer")
                if (connection.responseCode !in 200..299) error("GitHub HTTP ${connection.responseCode}")
                val data = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val assets = data.optJSONArray("assets") ?: org.json.JSONArray()
                val legacy = packageName.endsWith(".legacy")
                var chosen: JSONObject? = null
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", true) && (if (legacy) name.contains("Legacy", true) else name.contains("Modern", true))) {
                        chosen = asset
                        break
                    }
                }
                val asset = chosen ?: error(if (isArabic) "لم يتم العثور على ملف APK المناسب." else "Matching APK asset not found.")
                val tag = data.optString("tag_name")
                val releaseName = data.optString("name", tag)
                val remoteVersion = Regex("[0-9]+([.][0-9]+)+").find("$tag $releaseName")?.value.orEmpty()
                val available = remoteVersion.isNotBlank() && compareVersions(remoteVersion, installedVersion()) > 0
                val url = asset.optString("browser_download_url")
                val name = asset.optString("name")
                val body = data.optString("body", "").trim()
                getSharedPreferences("update_center_cache", 0).edit().putString("latest_version", remoteVersion.ifBlank { tag }).putString("latest_body", body).apply()
                runOnUiThread {
                    apkUrl = url
                    apkName = name
                    updateAvailable = available && url.isNotBlank()
                    latest.text = remoteVersion.ifBlank { tag.ifBlank { "—" } }
                    status.text = if (updateAvailable) {
                        if (isArabic) "يتوفر إصدار أحدث — جاهز للتحميل." else "A newer version is available — ready to download."
                    } else {
                        if (isArabic) "أنت تستخدم أحدث إصدار متاح." else "You are using the latest available version."
                    }
                    notes.text = formatReleaseNotes(body.ifBlank {
                        if (isArabic) "لا توجد تفاصيل مرفقة لهذا الإصدار." else "No release notes were attached."
                    })
                    Linkify.addLinks(notes, Linkify.WEB_URLS)
                    download.isEnabled = updateAvailable
                    download.text = if (updateAvailable) {
                        if (isArabic) "تحميل $remoteVersion" else "Download $remoteVersion"
                    } else {
                        if (isArabic) "لا يوجد تحديث جديد" else "No update available"
                    }
                    download.background = shape(if (updateAvailable) 0xFF176B55.toInt() else 0xFF1B344C.toInt(), 14)
                    check.isEnabled = true
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = if (isArabic) "تعذر فحص التحديثات. تحقق من الإنترنت وحاول مرة أخرى." else "Update check failed. Check your connection and retry."
                    check.isEnabled = true
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun formatReleaseNotes(raw: String): String {
        return raw.lineSequence().map { line ->
            line.trim()
                .removePrefix("### ").removePrefix("## ").removePrefix("# ")
                .removePrefix("- ").let { if (line.trim().startsWith("- ")) "• $it" else it }
                .replace("**", "")
                .replace("`", "")
        }.filter { it.isNotBlank() && it != "---" }.joinToString("\n")
    }

    private fun startDownload() {
        val url = apkUrl ?: return
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(apkName)
                .setDescription(if (isArabic) "تحميل تحديث LaZine Prayer" else "Downloading LaZine Prayer update")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, apkName)
            val downloadId = (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            getSharedPreferences("lenzin_prayer_settings", 0).edit().putLong("pending_update_download_id", downloadId).apply()
            status.text = if (isArabic) "بدأ التحميل. عند اكتماله سيظهر إشعار «تثبيت التحديث»؛ اضغطه لإكمال التثبيت." else "Download started. When complete, tap the Install update notification to continue."
        } catch (_: Exception) {
            status.text = if (isArabic) "تعذر بدء التحميل." else "Could not start the download."
        }
    }
}
