package com.zine.prayer

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class UpdateActivity:Activity(){
 private lateinit var status:TextView
 private lateinit var notes:TextView
 private lateinit var check:Button
 private lateinit var download:Button
 private var apkUrl:String?=null
 private var apkName:String="LaZinePrayer-update.apk"
 private var updateAvailable=false
 private fun installedVersion()=packageManager.getPackageInfo(packageName,0).versionName?: "0"
 private fun compareVersions(a:String,b:String):Int{val x=a.split(".").map{it.toIntOrNull()?:0};val y=b.split(".").map{it.toIntOrNull()?:0};for(i in 0 until maxOf(x.size,y.size)){val d=(x.getOrNull(i)?:0).compareTo(y.getOrNull(i)?:0);if(d!=0)return d};return 0}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val ar=getSharedPreferences("lenzin_prayer_settings",0).getString("lang","ar")=="ar"
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(24),dp(20),dp(24));setBackgroundColor(0xFF050609.toInt())}
  val title=TextView(this).apply{text=if(ar)"تحديث LaZine Prayer" else "LaZine Prayer Updates";textSize=24f;setTextColor(0xFFF2F6FC.toInt());gravity=Gravity.CENTER_VERTICAL}
  status=TextView(this).apply{text=if(ar)"الإصدار المثبت: ${(packageManager.getPackageInfo(packageName,0).versionName ?: "?")}" else "Installed version: ${(packageManager.getPackageInfo(packageName,0).versionName ?: "?")}";textSize=14f;setTextColor(0xFF8CC7FF.toInt());setPadding(0,dp(16),0,dp(16))}
  check=Button(this).apply{text=if(ar)"فحص التحديثات" else "Check Updates";setOnClickListener{checkUpdates(ar)}}
  notes=TextView(this).apply{text=if(ar)"تفاصيل الإصدار ستظهر هنا." else "Release notes will appear here.";textSize=14f;setTextColor(0xFFDCE5F0.toInt());setPadding(0,dp(18),0,dp(18))}
  download=Button(this).apply{text=if(ar)"تحميل APK" else "Download APK";isEnabled=false;setOnClickListener{startDownload(ar)}}
  root.addView(title);root.addView(status);root.addView(check);root.addView(notes,LinearLayout.LayoutParams(-1,0,1f));root.addView(download)
  val scroll=ScrollView(this);scroll.addView(root);setContentView(scroll)
 }
 private fun checkUpdates(ar:Boolean){
  check.isEnabled=false;status.text=if(ar)"جارٍ فحص GitHub..." else "Checking GitHub..."
  thread{
   try{
    val c=URL("https://api.github.com/repos/ZineFather/LaZine-Prayer/releases/latest").openConnection() as HttpURLConnection
    c.connectTimeout=12000;c.readTimeout=12000;c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","LaZine-Prayer")
    val root=JSONObject(c.inputStream.bufferedReader().use{it.readText()});c.disconnect()
    val assets=root.optJSONArray("assets")?:org.json.JSONArray();val legacy=packageName.endsWith(".legacy")
    var chosen:JSONObject?=null
    for(i in 0 until assets.length()){val a=assets.optJSONObject(i)?:continue;val n=a.optString("name");if(n.endsWith(".apk")&&(if(legacy)n.contains("Legacy",true) else n.contains("Modern",true))){chosen=a;break}}
    val asset=chosen?:error("No matching APK asset")
    apkUrl=asset.optString("browser_download_url");apkName=asset.optString("name")
    val releaseName=root.optString("name",root.optString("tag_name"));val body=root.optString("body","")
    val remoteVersion=Regex("[0-9]+(\\\\.[0-9]+)+").find(root.optString("tag_name")+" "+releaseName)?.value.orEmpty()
    updateAvailable=remoteVersion.isNotBlank() && compareVersions(remoteVersion,installedVersion())>0
    runOnUiThread{status.text=if(updateAvailable)(if(ar)"يتوفر تحديث: " else "Update available: ")+releaseName else (if(ar)"تطبيقك محدث: " else "You are up to date: ")+releaseName;notes.text=body.ifBlank{if(ar)"لا توجد ملاحظات إصدار." else "No release notes."};download.isEnabled=updateAvailable&&!apkUrl.isNullOrBlank();download.text=if(updateAvailable)(if(ar)"تحميل " else "Download ")+apkName else if(ar)"لا يوجد تحديث جديد" else "No update available";check.isEnabled=true}
   }catch(e:Exception){runOnUiThread{status.text=if(ar)"فشل الفحص: تحقق من الإنترنت وحاول مجددًا." else "Update check failed. Check internet and retry.";check.isEnabled=true}}
  }
 }
 private fun startDownload(ar:Boolean){
  val url=apkUrl?:return
  try{
   val request=DownloadManager.Request(Uri.parse(url)).setTitle(apkName).setDescription(if(ar)"تحميل تحديث LaZine Prayer" else "Downloading LaZine Prayer update").setMimeType("application/vnd.android.package-archive").setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,apkName)
   (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
   status.text=if(ar)"بدأ التحميل. اضغط إشعار اكتمال التنزيل لبدء التثبيت." else "Download started. Tap the completed-download notification to install."
  }catch(e:Exception){status.text=if(ar)"تعذر بدء التحميل." else "Could not start download."}
 }
}