package com.zine.prayer
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

private data class PrayerCity(val lat:Double,val lon:Double,val zone:String)

internal fun reschedulePrayerAlarms(context:Context){
 val prefs=context.getSharedPreferences("lenzin_prayer_settings",0)
 val city=when(prefs.getString("city","alex")){
  "cairo"->PrayerCity(30.0444,31.2357,"Africa/Cairo")
  "giza"->PrayerCity(29.9870,31.2118,"Africa/Cairo")
  "mecca"->PrayerCity(21.4225,39.8262,"Asia/Riyadh")
  "medina"->PrayerCity(24.4672,39.6111,"Asia/Riyadh")
  "riyadh"->PrayerCity(24.7136,46.6753,"Asia/Riyadh")
  "jeddah"->PrayerCity(21.4858,39.1925,"Asia/Riyadh")
  "dubai"->PrayerCity(25.2048,55.2708,"Asia/Dubai")
  "abu_dhabi"->PrayerCity(24.4539,54.3773,"Asia/Dubai")
  "kuwait"->PrayerCity(29.3759,47.9774,"Asia/Kuwait")
  "doha"->PrayerCity(25.2854,51.5310,"Asia/Qatar")
  "amman"->PrayerCity(31.9539,35.9106,"Asia/Amman")
  "jerusalem"->PrayerCity(31.7683,35.2137,"Asia/Jerusalem")
  "istanbul"->PrayerCity(41.0082,28.9784,"Europe/Istanbul")
  "london"->PrayerCity(51.5072,-0.1276,"Europe/London")
  "paris"->PrayerCity(48.8566,2.3522,"Europe/Paris")
  "berlin"->PrayerCity(52.5200,13.4050,"Europe/Berlin")
  "new_york"->PrayerCity(40.7128,-74.0060,"America/New_York")
  "toronto"->PrayerCity(43.6532,-79.3832,"America/Toronto")
  "kuala_lumpur"->PrayerCity(3.1390,101.6869,"Asia/Kuala_Lumpur")
  "jakarta"->PrayerCity(-6.2088,106.8456,"Asia/Jakarta")
  "karachi"->PrayerCity(24.8607,67.0011,"Asia/Karachi")
  "delhi"->PrayerCity(28.6139,77.2090,"Asia/Kolkata")
  "singapore"->PrayerCity(1.3521,103.8198,"Asia/Singapore")
  else->PrayerCity(31.2001,29.9187,"Africa/Cairo")
 }
 val zone=ZoneId.of(city.zone)
 val method=prefs.getString("method","egypt")?:"egypt"
 val hanafi=prefs.getBoolean("hanafi",false)
 val prayerKeys=listOf("fajr","dhuhr","asr","maghrib","isha")
 val offsets=prayerKeys.associateWith{prefs.getInt("off_"+it,0)}
 val modes=prayerKeys.associateWith{prefs.getString("mode_"+it,"ADHAN")?:"ADHAN"}
 val today=LocalDate.now(zone)
 for(day in 0..3){
  val date=today.plusDays(day.toLong())
  val times=PrayerCalculator.calculate(date,city.lat,city.lon,zone,hanafi,offsets,method)
  scheduleAlarms(context,times,date,modes,city.zone)
 }
 scheduleRamadanReminders(context,city,zone,hanafi,offsets,method,today)
 scheduleDailyAdhkarAlarms(context)
 val refreshAt=today.plusDays(1).atStartOfDay(zone).plusMinutes(2).toInstant().toEpochMilli()
 val intent=Intent(context,BootReceiver::class.java).setAction("com.zine.prayer.REFRESH")
 val pi=PendingIntent.getBroadcast(context,9012,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
 val alarm=context.getSystemService(AlarmManager::class.java)
 runCatching{
  if(Build.VERSION.SDK_INT>=31&&!alarm.canScheduleExactAlarms()) {
   android.util.Log.w("LaZinePrayer","Exact-alarm access is missing; scheduling a best-effort inexact refresh")
   alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,refreshAt,pi)
  } else {
   alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,refreshAt,pi)
  }
 }
}
class BootReceiver:BroadcastReceiver(){
 override fun onReceive(context:Context,intent:Intent){
  android.util.Log.i("LaZinePrayer","Rescheduling prayer alarms after ${intent.action}")
  reschedulePrayerAlarms(context)
 }
}


private fun scheduleRamadanReminders(context:Context,city:PrayerCity,zone:ZoneId,hanafi:Boolean,offsets:Map<String,Int>,method:String,today:LocalDate){
 val alarm=context.getSystemService(AlarmManager::class.java)
 for(day in 0..4){
  val date=today.plusDays(day.toLong())
  val hijri=runCatching{HijrahDate.from(date)}.getOrNull()?:continue
  if(hijri.get(ChronoField.MONTH_OF_YEAR)!=9)continue
  val times=PrayerCalculator.calculate(date,city.lat,city.lon,zone,hanafi,offsets,method)
  val reminders=listOf("suhoor" to (PrayerCalculator.instantMillis(date,times.fajr,zone)-30L*60L*1000L),"iftar" to PrayerCalculator.instantMillis(date,times.maghrib,zone))
  reminders.forEach{(kind,whenAt)->
   if(whenAt<=System.currentTimeMillis())return@forEach
   val requestCode=(date.year*10000+date.monthValue*100+date.dayOfMonth)*2+(if(kind=="suhoor")0 else 1)
   val intent=Intent(context,RamadanReminderReceiver::class.java).putExtra("kind",kind)
   val pending=PendingIntent.getBroadcast(context,requestCode,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
   runCatching{
    if(Build.VERSION.SDK_INT>=31&&!alarm.canScheduleExactAlarms())alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,whenAt,pending)
    else alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,whenAt,pending)
   }.onFailure{runCatching{alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,whenAt,pending)}}
  }
 }
}
