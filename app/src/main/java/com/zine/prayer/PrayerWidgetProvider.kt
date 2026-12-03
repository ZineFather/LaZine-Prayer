package com.zine.prayer
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
private data class WidgetCity(val lat:Double,val lon:Double,val zone:String)
private fun widgetCity(p:android.content.SharedPreferences)=when(p.getString("city","alex")){
 "cairo"->WidgetCity(30.0444,31.2357,"Africa/Cairo")
 "mecca","medina","jeddah","riyadh"->WidgetCity(21.4225,39.8262,"Asia/Riyadh")
 else->WidgetCity(31.2001,29.9187,"Africa/Cairo")
}
private fun daysToRamadan(date:LocalDate):Long{
 val h=HijrahDate.from(date);val y=h.get(ChronoField.YEAR);val m=h.get(ChronoField.MONTH_OF_YEAR)
 return ChronoUnit.DAYS.between(h,HijrahDate.of(y+if(m>=9)1 else 0,9,1)).coerceAtLeast(0)
}
private fun updateWidget(c:Context,m:AppWidgetManager,ids:IntArray,type:Int){
 val p=c.getSharedPreferences("lenzin_prayer_settings",0);val city=widgetCity(p);val zone=ZoneId.of(city.zone);val date=LocalDate.now(zone)
 val hanafi=p.getBoolean("hanafi",false);val method=p.getString("method","egypt")?:"egypt"
 val offsets=listOf("fajr","dhuhr","asr","maghrib","isha").associateWith{p.getInt("off_$it",0)}
 val today=PrayerCalculator.calculate(date,city.lat,city.lon,zone,hanafi,offsets,method)
 val ar=p.getString("lang","ar")=="ar";val h=HijrahDate.from(date);val days=daysToRamadan(date)
 val names=if(ar)mapOf("fajr" to "الفجر","sunrise" to "الشروق","dhuhr" to "الظهر","asr" to "العصر","maghrib" to "المغرب","isha" to "العشاء") else mapOf("fajr" to "Fajr","sunrise" to "Sunrise","dhuhr" to "Dhuhr","asr" to "Asr","maghrib" to "Maghrib","isha" to "Isha")
 val tomorrow=date.plusDays(1);val nextDay=PrayerCalculator.calculate(tomorrow,city.lat,city.lon,zone,hanafi,offsets,method);val now=System.currentTimeMillis()
 val next=(listOf(date to today,tomorrow to nextDay)).flatMap{(d,t)->t.entries().filter{it.first in offsets.keys}.map{Triple(it.first,PrayerCalculator.instantMillis(d,it.second,zone),it.second)}}.filter{it.second>now}.minByOrNull{it.second}
 val remaining=next?.let{val minutes=((it.second-now)/60000L).coerceAtLeast(0);if(ar)"متبقي ${minutes/60} س ${minutes%60} د" else "${minutes/60}h ${minutes%60}m left"}
 val nextText=next?.let{"${names[it.first]} • ${PrayerCalculator.format(it.third,if(ar)"ar" else "en")} • ${remaining.orEmpty()}"}?:if(ar)"لا توجد صلاة قادمة" else "No upcoming prayer"
 ids.forEach{id->when(type){
  0->{val v=RemoteViews(c.packageName,R.layout.widget_prayer);v.setTextViewText(R.id.widget_title,"LaZine Prayer");v.setTextViewText(R.id.widget_ramadan,if(ar)"متبقي $days يوم على رمضان" else "$days days until Ramadan");v.setTextViewText(R.id.widget_times,today.entries().joinToString("\n"){(k,t)->"${names[k]?:k}     ${PrayerCalculator.format(t,if(ar)"ar" else "en")}"});m.updateAppWidget(id,v)}
  1->{val v=RemoteViews(c.packageName,R.layout.widget_compact);v.setTextViewText(R.id.compact_title,"LaZine Prayer");v.setTextViewText(R.id.compact_next,if(ar)"الصلاة القادمة: $nextText" else "Next prayer: $nextText");v.setTextViewText(R.id.compact_ramadan,if(ar)"رمضان بعد $days يوم" else "Ramadan in $days days");m.updateAppWidget(id,v)}
  2->{val v=RemoteViews(c.packageName,R.layout.widget_next);v.setTextViewText(R.id.next_title,if(ar)"الصلاة القادمة" else "NEXT PRAYER");v.setTextViewText(R.id.next_prayer,nextText);v.setTextViewText(R.id.next_city,if(ar)"حسب المدينة المحددة" else "Based on selected city");m.updateAppWidget(id,v)}
  else->{val v=RemoteViews(c.packageName,R.layout.widget_ramadan);v.setTextViewText(R.id.ramadan_title,if(ar)"رمضان كريم" else "Ramadan Mubarak");val inRamadan=h.get(ChronoField.MONTH_OF_YEAR)==9;v.setTextViewText(R.id.ramadan_count,if(inRamadan)if(ar)"اليوم ${h.get(ChronoField.DAY_OF_MONTH)} من رمضان" else "Ramadan day ${h.get(ChronoField.DAY_OF_MONTH)}" else if(ar)"متبقي $days يوم على رمضان" else "$days days until Ramadan");v.setTextViewText(R.id.ramadan_date,if(ar)"التاريخ الهجري: $h" else "Hijri date: $h");v.setTextViewText(R.id.ramadan_times,if(inRamadan)if(ar)"الإمساك: ${PrayerCalculator.format(today.fajr,if(ar)"ar" else "en")}  •  الإفطار: ${PrayerCalculator.format(today.maghrib,if(ar)"ar" else "en")}" else "Suhoor ends: ${PrayerCalculator.format(today.fajr,"en")}  •  Iftar: ${PrayerCalculator.format(today.maghrib,"en")}" else if(ar)"مواعيد الإمساك والإفطار ستظهر في رمضان" else "Suhoor and Iftar times appear during Ramadan");m.updateAppWidget(id,v)}
 }}
}
class PrayerWidgetProvider:AppWidgetProvider(){override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray)=updateWidget(c,m,ids,0)}
class CompactPrayerWidgetProvider:AppWidgetProvider(){override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray)=updateWidget(c,m,ids,1)}
class NextPrayerWidgetProvider:AppWidgetProvider(){override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray)=updateWidget(c,m,ids,2)}
class RamadanWidgetProvider:AppWidgetProvider(){override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray)=updateWidget(c,m,ids,3)}
internal fun refreshAllPrayerWidgets(c:Context){
 val manager=AppWidgetManager.getInstance(c)
 val providers=listOf(PrayerWidgetProvider::class.java,CompactPrayerWidgetProvider::class.java,NextPrayerWidgetProvider::class.java,RamadanWidgetProvider::class.java)
 providers.forEach{clazz->val ids=manager.getAppWidgetIds(ComponentName(c,clazz));if(ids.isNotEmpty())when(clazz){PrayerWidgetProvider::class.java->PrayerWidgetProvider().onUpdate(c,manager,ids);CompactPrayerWidgetProvider::class.java->CompactPrayerWidgetProvider().onUpdate(c,manager,ids);NextPrayerWidgetProvider::class.java->NextPrayerWidgetProvider().onUpdate(c,manager,ids);else->RamadanWidgetProvider().onUpdate(c,manager,ids)}}
}