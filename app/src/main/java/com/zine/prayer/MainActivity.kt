package com.zine.prayer
import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.*
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.json.JSONObject
import org.json.JSONArray
import kotlinx.coroutines.delay
private val Black=Color(0xFF050609)
private val Panel=Color(0xCC111A28)
private val Blue=Color(0xFF8CC7FF)
private val Glass=Color(0xD011151B)
private val GlassBorder=Color(0x36FFFFFF)
private val Muted=Color(0xFF9BAEC4)
private const val PREF="lenzin_prayer_settings"
private data class AdhanVoice(val id:String,val ar:String,val en:String,val note:String)
private val adhanVoices=listOf(AdhanVoice("adam","الأذان الأساسي","الأذان الأساسي","الصوت الافتراضي • CC0 1.0"),AdhanVoice("sabah","صباح فخري","صباح فخري","تسجيل صباح فخري • 2:38"),AdhanVoice("aqib","عاقب عزيز","عاقب عزيز","تسجيل منشور باسم عاقب عزيز • CC BY-SA 4.0"),AdhanVoice("andrewler","أندرو لير","أندرو لير","تسجيل أندرو لير • CC BY-SA 4.0"),AdhanVoice("ejaz215","أذان المسجد النبوي","Prophet’s Mosque Adhan","تسجيل ejaz215 • 3:07 • 128 kbps • CC BY 3.0"),AdhanVoice("makkah2013","أذان المسجد الحرام – مكة","Masjid al-Haram, Makkah","تسجيل سيڤولا إسلام • 3:17 • CC BY 3.0"))
private data class City(val id:String,val ar:String,val en:String,val lat:Double,val lon:Double,val zone:String="Africa/Cairo")
private val cityList=listOf(
 City("alex","الإسكندرية","Alexandria",31.2001,29.9187,"Africa/Cairo"),
 City("cairo","القاهرة","Cairo",30.0444,31.2357,"Africa/Cairo"),
 City("giza","الجيزة","Giza",29.9870,31.2118,"Africa/Cairo"),
 City("mecca","مكة المكرمة","Makkah",21.4225,39.8262,"Asia/Riyadh"),
 City("medina","المدينة المنورة","Madinah",24.4672,39.6111,"Asia/Riyadh"),
 City("riyadh","الرياض","Riyadh",24.7136,46.6753,"Asia/Riyadh"),
 City("jeddah","جدة","Jeddah",21.4858,39.1925,"Asia/Riyadh"),
 City("dubai","دبي","Dubai",25.2048,55.2708,"Asia/Dubai"),
 City("abu_dhabi","أبوظبي","Abu Dhabi",24.4539,54.3773,"Asia/Dubai"),
 City("kuwait","الكويت","Kuwait City",29.3759,47.9774,"Asia/Kuwait"),
 City("doha","الدوحة","Doha",25.2854,51.5310,"Asia/Qatar"),
 City("amman","عمّان","Amman",31.9539,35.9106,"Asia/Amman"),
 City("jerusalem","القدس","Jerusalem",31.7683,35.2137,"Asia/Jerusalem"),
 City("istanbul","إسطنبول","Istanbul",41.0082,28.9784,"Europe/Istanbul"),
 City("london","لندن","London",51.5072,-0.1276,"Europe/London"),
 City("paris","باريس","Paris",48.8566,2.3522,"Europe/Paris"),
 City("berlin","برلين","Berlin",52.5200,13.4050,"Europe/Berlin"),
 City("new_york","نيويورك","New York",40.7128,-74.0060,"America/New_York"),
 City("toronto","تورونتو","Toronto",43.6532,-79.3832,"America/Toronto"),
 City("kuala_lumpur","كوالالمبور","Kuala Lumpur",3.1390,101.6869,"Asia/Kuala_Lumpur"),
 City("jakarta","جاكرتا","Jakarta", -6.2088,106.8456,"Asia/Jakarta"),
 City("karachi","كراتشي","Karachi",24.8607,67.0011,"Asia/Karachi"),
 City("delhi","نيودلهي","New Delhi",28.6139,77.2090,"Asia/Kolkata"),
 City("singapore","سنغافورة","Singapore",1.3521,103.8198,"Asia/Singapore")
)
private val keys=listOf("fajr","dhuhr","asr","maghrib","isha")
private val arNames=mapOf("fajr" to "الفجر","sunrise" to "الشروق","dhuhr" to "الظهر","asr" to "العصر","maghrib" to "المغرب","isha" to "العشاء")
private val enNames=mapOf("fajr" to "Fajr","sunrise" to "Sunrise","dhuhr" to "Dhuhr","asr" to "Asr","maghrib" to "Maghrib","isha" to "Isha")
class MainActivity:ComponentActivity(){
 private val permission=registerForActivityResult(ActivityResultContracts.RequestPermission()){}
 override fun onResume(){super.onResume();runCatching{reschedulePrayerAlarms(this)}}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); createChannel(this); scheduleLaZineReminders(this); scheduleDailyAdhkarAlarms(this); scheduleReleaseChecks(this)
  if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(this,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
  setContent {
   val prefs=getSharedPreferences(PREF,0)
   var appearance by remember { mutableStateOf(prefs.getString("appearance","system") ?: "system") }
   val systemDark=androidx.compose.foundation.isSystemInDarkTheme()
   val dark=when(appearance){"dark"->true;"light"->false;else->systemDark}
   val scheme=if(dark) darkColorScheme(
    primary=Blue,onPrimary=Color(0xFF07111D),background=Black,onBackground=Color(0xFFF2F6FC),
    surface=Glass,onSurface=Color(0xFFF2F6FC),surfaceVariant=Color(0xD91B293A),
    onSurfaceVariant=Muted,outline=Color(0x557FA9D4),outlineVariant=GlassBorder,
    secondary=Color(0xFFB5D9FF),onSecondary=Color(0xFF081421)
   ) else lightColorScheme(
    primary=Color(0xFF174F7D),onPrimary=Color.White,background=Color(0xFFF3F6FA),
    onBackground=Color(0xFF152536),surface=Color(0xFFFFFFFF),onSurface=Color(0xFF17283A),
    surfaceVariant=Color(0xFFEAF0F6),onSurfaceVariant=Color(0xFF43586D),
    outline=Color(0xFF8298AD),outlineVariant=Color(0xFFD5DFE9),secondary=Color(0xFF315F87),onSecondary=Color.White
   )
   MaterialTheme(colorScheme=scheme){
    val backdrop=if(dark) Brush.linearGradient(listOf(Color(0xFF070B12),Color(0xFF050609),Color(0xFF091321))) else Brush.linearGradient(listOf(Color(0xFFFAFCFF),Color(0xFFE9F0F7),Color(0xFFF4F7FB)))
    Box(Modifier.fillMaxSize().background(backdrop)) {
     if(dark){
      Box(Modifier.size(360.dp).align(Alignment.TopEnd).offset(x=110.dp,y=(-100).dp).background(Brush.radialGradient(listOf(Color(0x243B8DCE),Color.Transparent))))
      Box(Modifier.size(300.dp).align(Alignment.BottomStart).offset(x=(-120).dp,y=80.dp).background(Brush.radialGradient(listOf(Color(0x182C5D9B),Color.Transparent))))
     }
     Surface(color=Color.Transparent,contentColor=scheme.onBackground,modifier=Modifier.fillMaxSize()){
      App(open={url->runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url))) }},appearance=appearance,onAppearanceChange={appearance=it;prefs.edit().putString("appearance",it).apply()})
     }
    }
   }
  }
 }
}
@Composable private fun App(open:(String)->Unit,appearance:String,onAppearanceChange:(String)->Unit){
 val ctx=androidx.compose.ui.platform.LocalContext.current; val pref=remember{ctx.getSharedPreferences(PREF,0)}
 var showExactAlarmDialog by remember { mutableStateOf(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) }
 val backupExport=androidx.activity.compose.rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->
  if(uri!=null) runCatching{
   val root=JSONObject().put("format","lazine-prayer-backup").put("version",1)
   listOf(PREF,"lazine_prayer_tracking").forEach{name->
    val values=JSONObject()
    ctx.getSharedPreferences(name,0).all.forEach{(k,v)->when(v){is String->values.put(k,v);is Boolean->values.put(k,v);is Int->values.put(k,v);is Long->values.put(k,v);is Float->values.put(k,v);is Set<*>->values.put(k,JSONArray(v.toList()))}}
    root.put(name,values)
   }
   ctx.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use{it.write(root.toString(2))} ?: error("Cannot open backup destination")
   android.widget.Toast.makeText(ctx,"Backup saved",android.widget.Toast.LENGTH_LONG).show()
  }.onFailure{android.widget.Toast.makeText(ctx,it.message?: "Backup failed",android.widget.Toast.LENGTH_LONG).show()}
 }
 val backupImport=androidx.activity.compose.rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
  if(uri!=null) runCatching{
   val raw=ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use{it.readText()} ?: error("Cannot read backup")
   val root=JSONObject(raw);require(root.optString("format")=="lazine-prayer-backup" && root.optInt("version")==1){"Invalid LaZine backup"}
   listOf(PREF,"lazine_prayer_tracking").forEach{name->
    val values=root.optJSONObject(name) ?: return@forEach
    val editor=ctx.getSharedPreferences(name,0).edit().clear()
    values.keys().forEach{k->val v=values.get(k);when(v){is String->editor.putString(k,v);is Boolean->editor.putBoolean(k,v);is Int->editor.putInt(k,v);is Long->editor.putLong(k,v);is Double->editor.putFloat(k,v.toFloat());is JSONArray->editor.putStringSet(k,(0 until v.length()).map{v.getString(it)}.toSet())}}
    editor.apply()
   }
   android.widget.Toast.makeText(ctx,"Backup restored. Reopen the app to refresh settings.",android.widget.Toast.LENGTH_LONG).show()
  }.onFailure{android.widget.Toast.makeText(ctx,it.message?: "Restore failed",android.widget.Toast.LENGTH_LONG).show()}
 }
 var page by remember{mutableStateOf(if((ctx as? Activity)?.intent?.getBooleanExtra("open_adhkar",false)==true)5 else 0)}; var customAdhanUri by remember{mutableStateOf(pref.getString("custom_adhan_uri",null))}; var adhanVoice by remember{mutableStateOf(pref.getString("adhan_voice","adam")?:"adam")}; val audioPicker=androidx.activity.compose.rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->if(uri!=null){runCatching{ctx.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)};customAdhanUri=uri.toString();pref.edit().putString("custom_adhan_uri",customAdhanUri).apply()}}; var lang by remember{mutableStateOf(pref.getString("lang","ar")?:"ar")}
 var cityId by remember{mutableStateOf(pref.getString("city","alex")?:"alex")}; var method by remember{mutableStateOf(pref.getString("method","egypt")?:"egypt")}; var hanafi by remember{mutableStateOf(pref.getBoolean("hanafi",false))}
 var offsets by remember{mutableStateOf(keys.associateWith{pref.getInt("off_"+it,0)})}
 var modes by remember{mutableStateOf(keys.associateWith{
  val saved=pref.getString("mode_"+it,null)
  if(!pref.getBoolean("mode_v3_migrated",false) && saved=="NOTIFICATION") "ADHAN" else (saved?:"ADHAN")
 })}
 var refresh by remember{mutableIntStateOf(0)}
 var selectedPrayer by remember{mutableStateOf<String?>(null)}
 val selectPrayer = remember { { prayer: String -> selectedPrayer = prayer } }
 val resetSelectedPrayer = remember { { selectedPrayer = null } }
 BackHandler(enabled=page!=0){page=when(page){2->1;3,4->0;1->0;else->0}}
 if(showExactAlarmDialog) AlertDialog(
  onDismissRequest={showExactAlarmDialog=false},
  title={Text(if(lang=="ar")"فعّل تنبيهات الصلاة الدقيقة" else "Enable reliable prayer alerts")},
  text={Text(if(lang=="ar")"أندرويد قد يؤخر تنبيهات الصلاة إذا لم تسمح للتطبيق باستخدام «المنبهات والتذكيرات». فعّل الإذن حتى يصل التنبيه في موعد الصلاة، ثم ارجع للتطبيق." else "Android may delay prayer alerts unless LaZine Prayer is allowed to schedule exact alarms. Enable Alarms & reminders, then return to the app.")},
  confirmButton={TextButton(onClick={showExactAlarmDialog=false; if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.S) runCatching{ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:${ctx.packageName}")))}}){Text(if(lang=="ar")"فتح الإعدادات" else "Open settings")}},
  dismissButton={TextButton(onClick={showExactAlarmDialog=false}){Text(if(lang=="ar")"لاحقًا" else "Later")}}
 )
 LaunchedEffect(Unit){if(!pref.getBoolean("mode_v3_migrated",false))pref.edit().putBoolean("mode_v3_migrated",true).apply()}
 LaunchedEffect(lang,cityId,method,hanafi,offsets,modes,adhanVoice){val e=pref.edit().putString("adhan_voice",adhanVoice).putString("lang",lang).putString("city",cityId).putString("method",method).putBoolean("hanafi",hanafi);offsets.forEach{(k,v)->e.putInt("off_"+k,v)};modes.forEach{(k,v)->e.putString("mode_"+k,v)};e.apply();reschedulePrayerAlarms(ctx)}
 val city=cityList.first{it.id==cityId}; val zone=ZoneId.of(city.zone); val nowMillis=remember(refresh,cityId,method,hanafi,offsets){System.currentTimeMillis()}; val now=Instant.ofEpochMilli(nowMillis); val clock=now.atZone(zone); val date=clock.toLocalDate()
 val times=remember(date,city,hanafi,offsets,method){PrayerCalculator.calculate(date,city.lat,city.lon,zone,hanafi,offsets,method)}
 val tomorrow=date.plusDays(1)
 val tomorrowTimes=remember(tomorrow,city,hanafi,offsets,method){PrayerCalculator.calculate(tomorrow,city.lat,city.lon,zone,hanafi,offsets,method)}
 val upcoming=(listOf(date to times,tomorrow to tomorrowTimes)).flatMap{(day,pt)->pt.entries().filter{it.first in keys}.map{(key,hour)->Triple(key,PrayerCalculator.instantMillis(day,hour,zone),hour)}}.filter{it.second>nowMillis}.minByOrNull{it.second}!!
 val nextName=upcoming.first
 val selectedTarget=if(selectedPrayer==null) upcoming.second else (listOf(date to times,tomorrow to tomorrowTimes)).flatMap{(day,pt)->pt.entries().filter{it.first==selectedPrayer}.map{(_,hour)->PrayerCalculator.instantMillis(day,hour,zone)}}.filter{it>nowMillis}.minOrNull()?:upcoming.second
 val countdownName=selectedPrayer?:nextName
 val hijri=runCatching{HijrahDate.from(date).toString()}.getOrDefault("")
 LaunchedEffect(upcoming.second,page){if(page==0){delay((upcoming.second-System.currentTimeMillis()).coerceAtLeast(1000L));refresh++}}
 Column(Modifier.fillMaxSize().statusBarsPadding()){
  CompositionLocalProvider(LocalLayoutDirection provides if(lang=="ar")LayoutDirection.Rtl else LayoutDirection.Ltr){
  Row(Modifier.fillMaxWidth().padding(horizontal=18.dp, vertical=12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   Column{Text("LaZine Prayer",fontSize=23.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(if(lang=="ar")"مواقيت الصلاة بدون إنترنت" else "Offline prayer times",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp)}

  }
  Box(modifier=Modifier.weight(1f).fillMaxWidth()){
  when(page){
   0->Home(lang,city,date,hijri,times,selectedPrayer,countdownName,selectedTarget,nextName,selectPrayer,resetSelectedPrayer)
   1->SettingsScreen(lang,{lang=it},cityId,{cityId=it},method,{method=it},hanafi,{hanafi=it},offsets,{offsets=it},modes,{modes=it},
    {if(Build.VERSION.SDK_INT>=31 && !ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms())runCatching{ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:${ctx.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))};if(Build.VERSION.SDK_INT>=33)runCatching{ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}},
    {page=2},{runCatching{ctx.startActivity(Intent(ctx,UpdateActivity::class.java))}},{open("https://github.com/ZineFather/LaZine-Prayer")},{audioPicker.launch(arrayOf("audio/*"))},{customAdhanUri=null;pref.edit().remove("custom_adhan_uri").apply()},customAdhanUri,adhanVoice,{adhanVoice=it},{page=0},
    appearance,onAppearanceChange,{backupExport.launch("LaZinePrayer-backup.json")},{backupImport.launch(arrayOf("application/json","text/json","*/*"))})
   2->Developer(lang,{page=1})
   3->QiblaScreen(lang,city.lat,city.lon)
   4->PrayerTrackingScreen(lang)
   5->AdhkarScreen(lang,(ctx as? Activity)?.intent?.getStringExtra("adhkar_period")?:"morning",{page=0})
   else->Home(lang,city,date,hijri,times,selectedPrayer,countdownName,selectedTarget,nextName,selectPrayer,resetSelectedPrayer)
  }
  }
  NavigationBar(containerColor=MaterialTheme.colorScheme.surface,modifier=Modifier.navigationBarsPadding()){NavigationBarItem(page==0,{page=0},icon={Text("⌂")},label={Text(if(lang=="ar")"الرئيسية" else "Home")});NavigationBarItem(page==3,{page=3},icon={Text("Q")},label={Text(if(lang=="ar")"القبلة" else "Qibla")});NavigationBarItem(page==4,{page=4},icon={Text("✓")},label={Text(if(lang=="ar")"متابعة" else "Track")});NavigationBarItem(page==1||page==2,{page=1},icon={Text("⚙")},label={Text(if(lang=="ar")"الإعدادات" else "Settings")})}
 }
}
}
@Composable private fun Home(lang:String,city:City,date:LocalDate,hijri:String,t:PrayerTimes,selected:String?,countdownName:String,targetMillis:Long,next:String,onSelect:(String)->Unit,onReset:()->Unit){
 val ar=lang=="ar"
 Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=16.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Card(shape=RoundedCornerShape(30.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,Color(0x55FFFFFF)),modifier=Modifier.fillMaxWidth()){
   Box(Modifier.background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceVariant.copy(alpha=.62f),MaterialTheme.colorScheme.surface,MaterialTheme.colorScheme.surface)),RoundedCornerShape(30.dp)).padding(22.dp)){
    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)){
     Text(if(ar)city.ar else city.en,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold,fontSize=14.sp)
     Text(if(ar)"مواقيت الصلاة" else "Prayer times",fontSize=25.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
     Text(date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy",if(ar)Locale("ar") else Locale.ENGLISH)),color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp)
     Text(if(ar)"التاريخ الهجري: "+hijri else "Hijri: "+hijri,color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=11.sp)
     Spacer(Modifier.height(8.dp))
     Surface(shape=RoundedCornerShape(50),color=MaterialTheme.colorScheme.primary.copy(alpha=.14f)){Text(if(selected==null){if(ar)"الصلاة القادمة" else "NEXT PRAYER"}else{if(ar)"العد التنازلي للصلاة المختارة" else "SELECTED PRAYER"},modifier=Modifier.padding(horizontal=14.dp,vertical=7.dp),color=MaterialTheme.colorScheme.primary,fontSize=11.sp,fontWeight=FontWeight.Bold)}
     AnimatedContent(targetState=countdownName,label="countdown_prayer_name"){name->Text(if(ar)(arNames[name]?:name) else (enNames[name]?:name),fontSize=22.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)}
     CountdownDisplay(targetMillis)
     Text(if(ar)"الوقت المتبقي" else "TIME REMAINING",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=10.sp)
     if(selected!=null) TextButton(onClick=onReset){Text(if(ar)"↺ العودة للصلاة القادمة" else "↺ Back to next prayer",fontWeight=FontWeight.SemiBold)}
    }
   }
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   Column(verticalArrangement=Arrangement.spacedBy(2.dp)){Text(if(ar)"مواقيت اليوم" else "TODAY'S PRAYERS",color=MaterialTheme.colorScheme.primary,fontSize=12.sp,fontWeight=FontWeight.Bold);Text(if(ar)"اضغط على أي صلاة لعرض العد التنازلي لها" else "Tap any prayer to view its countdown",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=11.sp)}
   if(selected!=null) TextButton(onClick=onReset){Text(if(ar)"إعادة ضبط" else "Reset")}
  }
   PrayerRows(t,lang,selected,next,onSelect)
  Text(if(ar)"الحساب محلي وفق زوايا الهيئة المصرية للمساحة: الفجر 19.5° والعشاء 17.5°." else "Local calculation: Egyptian convention (Fajr 19.5°, Isha 17.5°).",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=10.sp)
 }
}

@Composable private fun CountdownDisplay(targetMillis:Long){
 var nowMillis by remember{mutableLongStateOf(System.currentTimeMillis())}
 LaunchedEffect(targetMillis){
  while(true){
   nowMillis=System.currentTimeMillis()
   val remaining=(targetMillis-nowMillis).coerceAtLeast(0L)
   delay(if(remaining>0) minOf(1000L,remaining) else 1000L)
  }
 }
 val seconds=((targetMillis-nowMillis)/1000L).coerceAtLeast(0L)
 
  Text("%02d:%02d:%02d".format(seconds/3600,(seconds%3600)/60,seconds%60),fontSize=42.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
}

@Composable private fun PrayerRows(t:PrayerTimes,lang:String,selected:String?,next:String,onSelect:(String)->Unit){
 val ar=lang=="ar"
 val haptic=LocalHapticFeedback.current
 t.entries().forEach{(k,v)->
  val isSelected=selected==k
  val isNext=selected==null&&k==next
  Card(onClick={haptic.performHapticFeedback(HapticFeedbackType.LongPress);onSelect(k)},shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=if(isSelected)MaterialTheme.colorScheme.secondaryContainer else if(isNext)MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,if(isSelected)MaterialTheme.colorScheme.primary.copy(alpha=.65f) else MaterialTheme.colorScheme.outlineVariant),modifier=Modifier.fillMaxWidth()){
   Row(Modifier.fillMaxWidth().padding(horizontal=17.dp,vertical=15.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
     Box(Modifier.size(38.dp).clip(CircleShape).background(if(isSelected||isNext)MaterialTheme.colorScheme.primary.copy(alpha=.20f) else MaterialTheme.colorScheme.surfaceVariant),contentAlignment=Alignment.Center){Text(when(k){"fajr"->"☾";"sunrise"->"☀";"dhuhr"->"◉";"asr"->"◷";"maghrib"->"◒";else->"☽"},color=MaterialTheme.colorScheme.primary,fontSize=17.sp)}
     Column(verticalArrangement=Arrangement.spacedBy(2.dp)){Text(if(ar)arNames[k]?:k else enNames[k]?:k,fontWeight=if(isSelected||isNext)FontWeight.Bold else FontWeight.Medium,color=MaterialTheme.colorScheme.onSurface);if(isSelected)Text(if(ar)"محدد للعد التنازلي" else "Countdown selected",fontSize=10.sp,color=MaterialTheme.colorScheme.primary) else if(isNext)Text(if(ar)"القادمة" else "Next",fontSize=10.sp,color=MaterialTheme.colorScheme.primary)}
    }
    Text(PrayerCalculator.format(v,lang),color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=16.sp)
   }
  }
 }
}
@Composable private fun AdhkarScreen(lang:String,period:String,back:()->Unit){
 val ar=lang=="ar"
 val title=if(ar)when(period){"morning"->"أذكار الصباح";"evening"->"أذكار المساء";else->"أذكار اليوم"}else when(period){"morning"->"Morning adhkar";"evening"->"Evening adhkar";else->"Daily adhkar"}
 val items=if(period=="midday"||period=="afternoon") { if(ar) listOf("سبحان الله." to "٣٣ مرة","الحمد لله." to "٣٣ مرة","الله أكبر." to "٣٤ مرة","لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير." to "مرة واحدة","اللهم صل وسلم على نبينا محمد ﷺ." to "١٠ مرات") else listOf("Subhan Allah." to "33 times","Alhamdulillah." to "33 times","Allahu Akbar." to "34 times","There is no deity except Allah alone, without partner. His is the dominion and praise, and He is over all things capable." to "Once","Send blessings upon Prophet Muhammad ﷺ." to "10 times") } else if(ar) listOf("آية الكرسي." to "مرة واحدة","سورة الإخلاص، والفلق، والناس." to "ثلاث مرات","أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له." to "مرة واحدة","رضيت بالله ربًا، وبالإسلام دينًا، وبمحمد ﷺ نبيًا." to "ثلاث مرات","سبحان الله وبحمده." to "مائة مرة") else listOf("Ayat al-Kursi." to "Once","Surah Al-Ikhlas, Al-Falaq and An-Nas." to "Three times","We have reached the morning and all sovereignty belongs to Allah." to "Once","I am pleased with Allah as my Lord, Islam as my religion, and Muhammad ﷺ as my Prophet." to "Three times","Glory be to Allah and praise Him." to "100 times")
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  TextButton(onClick=back){Text(if(ar)"رجوع للرئيسية" else "Back home")}
  Text(title,fontSize=26.sp,fontWeight=FontWeight.Bold)
  Text(if(ar)"اقرأ الأذكار بهدوء، ويمكنك الرجوع إليها في أي وقت." else "Read at your own pace. You can return anytime.",fontSize=13.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
  items.forEach{item->Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),shape=RoundedCornerShape(20.dp)){Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(item.first,fontSize=17.sp,lineHeight=27.sp);Text(item.second,color=MaterialTheme.colorScheme.primary,fontSize=12.sp)}}}
 }
}
@Composable private fun SettingsScreen(lang:String,setLang:(String)->Unit,city:String,setCity:(String)->Unit,method:String,setMethod:(String)->Unit,hanafi:Boolean,setHanafi:(Boolean)->Unit,offs:Map<String,Int>,setOffs:(Map<String,Int>)->Unit,modes:Map<String,String>,setModes:(Map<String,String>)->Unit,permissions:()->Unit,developer:()->Unit,checkUpdates:()->Unit,sourceCode:()->Unit,pickAudio:()->Unit,clearAudio:()->Unit,customAudio:String?,adhanVoice:String,setAdhanVoice:(String)->Unit,developerBack:()->Unit,appearance:String,setAppearance:(String)->Unit,exportBackup:()->Unit,importBackup:()->Unit){
 val ctx=androidx.compose.ui.platform.LocalContext.current
 val haptic=LocalHapticFeedback.current
 val ar=lang=="ar"
 val reminderPrefs=remember{ctx.getSharedPreferences("lenzin_prayer_settings",0)}
 var adhkarEnabled by remember{mutableStateOf(reminderPrefs.getBoolean("adhkar_enabled",true))}
 var suhoorEnabled by remember{mutableStateOf(reminderPrefs.getBoolean("ramadan_suhoor_enabled",false))}
 var iftarEnabled by remember{mutableStateOf(reminderPrefs.getBoolean("ramadan_iftar_enabled",false))}
 var fridayEnabled by remember{mutableStateOf(reminderPrefs.getBoolean("friday_reminder_enabled",true))}
 var seasonalEnabled by remember{mutableStateOf(reminderPrefs.getBoolean("seasonal_reminders_enabled",true))}
 val ramadanActive=runCatching{HijrahDate.from(LocalDate.now()).get(java.time.temporal.ChronoField.MONTH_OF_YEAR)==9}.getOrDefault(false)
 LazyColumn(Modifier.fillMaxSize().padding(horizontal=16.dp,vertical=14.dp),contentPadding=PaddingValues(bottom=16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  item(key = "preferences") {
  Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
 var cityMenu by remember{mutableStateOf(false)}
 var methodMenu by remember{mutableStateOf(false)}
  Text(if(ar)"التفضيلات" else "Preferences",fontSize=26.sp,fontWeight=FontWeight.Bold)
  Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,GlassBorder),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   Text(if(ar)"المظهر" else "Appearance",fontWeight=FontWeight.SemiBold)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("system" to (if(ar)"تلقائي" else "System"),"light" to (if(ar)"فاتح" else "Light"),"dark" to (if(ar)"داكن" else "Dark")).forEach{(id,label)->FilterChip(selected=appearance==id,onClick={setAppearance(id)},label={Text(label)})}}
   Text(if(ar)"اللغة" else "Language",fontWeight=FontWeight.SemiBold)
   Row{FilterChip(lang=="ar",{setLang("ar")},{Text("العربية")});Spacer(Modifier.width(8.dp));FilterChip(lang=="en",{setLang("en")},{Text("English")})}
  }}
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant),shape=RoundedCornerShape(22.dp)){Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(if(ar)"المدينة" else "City",fontWeight=FontWeight.SemiBold);Box{OutlinedButton(onClick={cityMenu=true},modifier=Modifier.fillMaxWidth()){Text(if(ar)cityList.first{it.id==city}.ar else cityList.first{it.id==city}.en)};DropdownMenu(expanded=cityMenu,onDismissRequest={cityMenu=false}){cityList.forEach{c->DropdownMenuItem(text={Text(if(ar)c.ar else c.en)},onClick={setCity(c.id);cityMenu=false})}}}}}
  Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(if(ar)"طريقة حساب المواقيت" else "Calculation method",fontWeight=FontWeight.SemiBold);Box{OutlinedButton(onClick={methodMenu=true},modifier=Modifier.fillMaxWidth()){Text(when(method){"egypt"->if(ar)"الهيئة المصرية" else "Egyptian Survey";"mwl"->"Muslim World League";"isna"->"ISNA";"karachi"->"Karachi";"dubai"->"Dubai";"kuwait"->"Kuwait";"qatar"->"Qatar";"singapore"->"Singapore";"turkey"->"Diyanet / Turkey";else->"Umm al-Qura"})};DropdownMenu(expanded=methodMenu,onDismissRequest={methodMenu=false}){listOf("egypt" to (if(ar)"الهيئة المصرية" else "Egyptian Survey"),"mwl" to "Muslim World League","isna" to "ISNA","karachi" to "Karachi","dubai" to "Dubai","kuwait" to "Kuwait","qatar" to "Qatar","singapore" to "Singapore","turkey" to "Diyanet / Turkey","ummalqura" to "Umm al-Qura").forEach{(id,label)->DropdownMenuItem(text={Text(label)},onClick={setMethod(id);methodMenu=false})}}}}}
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Column(Modifier.padding(14.dp)){Text(if(ar)"حساب العصر" else "Asr method");Row(verticalAlignment=Alignment.CenterVertically){RadioButton(!hanafi,{setHanafi(false)});Text(if(ar)"قياسي" else "Standard")};Row(verticalAlignment=Alignment.CenterVertically){RadioButton(hanafi,{setHanafi(true)});Text(if(ar)"حنفي" else "Hanafi")}}}
  }
  }
  item(key = "minute-adjustments") {
  Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text(if(ar)"تعديل المواقيت بالدقائق" else "Minute adjustments",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
  keys.forEach{k->Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Row(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){Text(if(ar)arNames[k]!! else enNames[k]!!);TextButton(onClick={haptic.performHapticFeedback(HapticFeedbackType.LongPress);setOffs(offs+(k to ((offs[k]?:0)-1)))}){Text("−")};Text((offs[k]?:0).toString(),color=MaterialTheme.colorScheme.primary);TextButton(onClick={haptic.performHapticFeedback(HapticFeedbackType.LongPress);setOffs(offs+(k to ((offs[k]?:0)+1)))}){Text("+")}}}}
  }
  }
  item(key = "adhan-audio") {
  Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(if(ar)"اختيار صوت المؤذن" else "Choose Adhan voice",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text(if(ar)"كل التسجيلات مضبوطة على مستوى صوت متوازن وواضح. اختر الصوت ثم اضغط تجربة." else "Recordings are loudness-normalized for clear, balanced playback. Select a voice, then tap Test.",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp);adhanVoices.forEach{voice->Row(Modifier.fillMaxWidth().clickable{setAdhanVoice(voice.id)},verticalAlignment=Alignment.CenterVertically){RadioButton(selected=adhanVoice==voice.id,onClick={setAdhanVoice(voice.id)});Column{Text(voice.ar,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.SemiBold);Text(voice.note,color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=10.sp)}}};OutlinedButton(onClick={val test=Intent(ctx,PrayerAlarmReceiver::class.java).setAction("com.zine.prayer.TEST_VOICE").putExtra("prayer","fajr");ctx.sendBroadcast(test)},modifier=Modifier.fillMaxWidth()){Text(if(ar)"تجربة الصوت المختار" else "Test selected voice")}}}
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(if(ar)"ملف أذان مخصص" else "Custom Adhan audio",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold);Text(if(customAudio!=null)if(ar)"تم اختيار ملف صوتي خاص بك" else "Your custom audio file is selected" else if(ar)"سيستخدم التطبيق صوت الأذان المرفق." else "The bundled Adhan will be used.",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp);Button(onClick=pickAudio,modifier=Modifier.fillMaxWidth()){Text(if(ar)"اختيار ملف صوتي (MP3 / M4A / OGG)" else "Choose audio file (MP3 / M4A / OGG)")};if(customAudio!=null)OutlinedButton(onClick=clearAudio,modifier=Modifier.fillMaxWidth()){Text(if(ar)"العودة للصوت الأصلي" else "Use bundled Adhan")}}}
  }
  }
  item(key = "reminders") {
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),shape=RoundedCornerShape(22.dp)){
   Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
    Text(if(ar)"التذكيرات اليومية والموسمية" else "Daily & seasonal reminders",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Column(Modifier.weight(1f)){Text(if(ar)"تذكير الأذكار" else "Adhkar reminders");Text(if(ar)"٧ ص • ١١ ص • ٣ م • ٧ م" else "7 AM • 11 AM • 3 PM • 7 PM",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     Switch(checked=adhkarEnabled,onCheckedChange={adhkarEnabled=it;reminderPrefs.edit().putBoolean("adhkar_enabled",it).apply();scheduleDailyAdhkarAlarms(ctx)})
    }
    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Column(Modifier.weight(1f)){Text(if(ar)"تذكير الجمعة" else "Friday reminders");Text(if(ar)"صلاة الجمعة • سورة الكهف • الصلاة على النبي ﷺ" else "Jumu’ah prayer • Al-Kahf • Salawat",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     Switch(checked=fridayEnabled,onCheckedChange={fridayEnabled=it;reminderPrefs.edit().putBoolean("friday_reminder_enabled",it).apply()})
    }
    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Column(Modifier.weight(1f)){Text(if(ar)"المناسبات الهجرية والموسمية" else "Hijri & seasonal occasions");Text(if(ar)"تذكيرات المناسبات والأيام الإسلامية" else "Islamic dates and seasonal reminders",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     Switch(checked=seasonalEnabled,onCheckedChange={seasonalEnabled=it;reminderPrefs.edit().putBoolean("seasonal_reminders_enabled",it).apply()})
    }
    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Column(Modifier.weight(1f)){Text(if(ar)"تنبيه الإمساك والسحور" else "Suhoor / Fajr reminder");Text(if(ar)"قبل الفجر بحوالي 30 دقيقة خلال رمضان" else "About 30 minutes before Fajr in Ramadan",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     Switch(checked=suhoorEnabled&&ramadanActive,enabled=ramadanActive,onCheckedChange={suhoorEnabled=it;reminderPrefs.edit().putBoolean("ramadan_suhoor_enabled",it).apply()})
    }
    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
     Column(Modifier.weight(1f)){Text(if(ar)"تنبيه الإفطار" else "Iftar reminder");Text(if(ar)"عند موعد المغرب حسب المدينة المختارة" else "At Maghrib for the selected city",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
     Switch(checked=iftarEnabled&&ramadanActive,enabled=ramadanActive,onCheckedChange={iftarEnabled=it;reminderPrefs.edit().putBoolean("ramadan_iftar_enabled",it).apply()})
    }
    if(!ramadanActive) Text(if(ar)"تنبيهات رمضان متوقفة حاليًا، وستُتاح عند دخول شهر رمضان. يوجد تذكير أسبوعي بعدد الأيام المتبقية." else "Ramadan alerts stay disabled until Ramadan begins. A weekly countdown reminder remains active.",fontSize=10.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
  }
  item(key = "mute-adhan") {
  var muteAllAdhan by remember { mutableStateOf(reminderPrefs.getBoolean("mute_adhan_all", false)) }
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),modifier=Modifier.fillMaxWidth()){
   Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
    Column(Modifier.weight(1f)){Text(if(ar)"كتم صوت الأذان لكل الصلوات" else "Mute Adhan for all prayers",fontWeight=FontWeight.SemiBold);Text(if(ar)"يوقف تشغيل صوت الأذان مع الاحتفاظ بإشعارات الصلاة" else "Stops Adhan playback while keeping prayer notifications",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}
    Switch(checked=muteAllAdhan,onCheckedChange={muteAllAdhan=it;reminderPrefs.edit().putBoolean("mute_adhan_all",it).apply()})
   }
  }
  }
  item(key = "prayer-notifications") {
  Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text(if(ar)"تنبيه كل صلاة" else "Prayer notifications",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
  Text(if(ar)"اختر الأذان الكامل أو نغمة إشعار أو الصامت أو إيقاف التنبيه. استخدم تجربة للتأكد من الصوت." else "Choose full Adhan, a short notification tone, silent, or off. Use Test to verify.",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=12.sp)
  keys.forEach{k->var expanded by remember(k){mutableStateOf(false)};Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(if(ar)arNames[k]!! else enNames[k]!!,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.SemiBold);Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){Box(Modifier.weight(1f)){OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()){Text(when(modes[k]){"ADHAN"->if(ar)"أذان كامل" else "Full Adhan";"SHORT"->if(ar)"نغمة قصيرة" else "Short tone";"SILENT"->if(ar)"صامت" else "Silent";"OFF"->if(ar)"إيقاف" else "Off";else->if(ar)"إشعار عادي" else "Notification"})};DropdownMenu(expanded,{expanded=false}){listOf("ADHAN","SHORT","NOTIFICATION","SILENT","OFF").forEach{v->DropdownMenuItem(text={Text(when(v){"ADHAN"->if(ar)"أذان كامل" else "Full Adhan";"SHORT"->if(ar)"نغمة قصيرة" else "Short tone";"NOTIFICATION"->if(ar)"إشعار عادي" else "Notification";"SILENT"->if(ar)"صامت" else "Silent";else->if(ar)"إيقاف" else "Off"})},onClick={setModes(modes+(k to v));expanded=false})}}};val test=Intent(ctx,PrayerAlarmReceiver::class.java).setAction("com.zine.prayer.TEST").putExtra("prayer",k);OutlinedButton(onClick={ctx.sendBroadcast(test)}){Text(if(ar)"تجربة" else "Test")}};if(modes[k]=="ADHAN")Text(if(ar)"الأذان يعمل من ملف محلي مرفق داخل التطبيق." else "Adhan plays from an audio file bundled in the app.",color=MaterialTheme.colorScheme.onSurfaceVariant,fontSize=10.sp)}}}
  }
  }
  item(key = "app-and-backup") {
  Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Button(onClick=permissions,modifier=Modifier.fillMaxWidth()){Text(if(ar)"إدارة أذونات الإشعارات والمنبهات" else "Notification & alarm permissions")}
  TextButton(onClick={runCatching{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/ZineFather"))) }},modifier=Modifier.fillMaxWidth()){Text(if(ar)"المطور: Zine Father • Telegram" else "Developer: Zine Father • Telegram")}
  OutlinedButton(onClick={runCatching{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/ZineROMProject/9477"))) }},modifier=Modifier.fillMaxWidth()){Text(if(ar)"اقتراح أو الإبلاغ عن مشكلة" else "Suggestion or report a problem")}

  Button(onClick=checkUpdates,modifier=Modifier.fillMaxWidth()){Text(if(ar)"فحص التحديثات  ↻" else "Check Updates  ↻")}
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth()){
   Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
    Text(if(ar)"النسخ الاحتياطي والاستعادة" else "Backup & restore",fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
    Text(if(ar)"احفظ إعدادات التطبيق ومتابعة الصلوات في ملف محلي يمكنك نقله بنفسك. لا يتم رفع أي بيانات إلى الإنترنت." else "Save app settings and prayer tracking to a local file you control. Nothing is uploaded.",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    Button(onClick=exportBackup,modifier=Modifier.fillMaxWidth()){Text(if(ar)"إنشاء نسخة احتياطية" else "Create backup")}
    OutlinedButton(onClick=importBackup,modifier=Modifier.fillMaxWidth()){Text(if(ar)"استعادة نسخة احتياطية" else "Restore backup")}
   }
  }
  OutlinedButton(onClick=sourceCode,modifier=Modifier.fillMaxWidth()){Text(if(ar)"Source Code • الكود المصدري على GitHub" else "Source Code • GitHub")}
  }
  }
 }
}
@Composable private fun Developer(lang:String,back:()->Unit){
 val ar=lang=="ar"
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=18.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
  TextButton(onClick=back){Text("‹  "+if(ar)"رجوع للإعدادات" else "Back to Settings")}
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,GlassBorder),shape=RoundedCornerShape(28.dp),modifier=Modifier.fillMaxWidth()){
   Column(Modifier.fillMaxWidth().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)){
    Text("ZineFather",fontSize=27.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface)
    Text("@ZineFather",fontSize=14.sp,color=MaterialTheme.colorScheme.primary)
    Text("Android Developer • ROM Maintainer",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
  }
  Text(if(ar)"نبذة عن المطور" else "ABOUT THE DEVELOPER",fontSize=12.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
  Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant),shape=RoundedCornerShape(22.dp),modifier=Modifier.fillMaxWidth()){
   Text(if(ar)"مطور رومات أندرويد ومؤسس ZineROM. يعمل على تطوير رومات Samsung وأدوات أندرويد ومواقع وتطبيقات، ويهتم بتحسين تجربة الاستخدام ودعم الأجهزة." else "Android ROM developer and founder of ZineROM. Focused on Samsung custom ROMs, Android tools, websites and apps, with an emphasis on usability and device support.",modifier=Modifier.padding(18.dp),fontSize=14.sp,lineHeight=22.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
  }

 }
}
private fun createChannel(c:Context){if(Build.VERSION.SDK_INT>=26){val nm=c.getSystemService(NotificationManager::class.java)
 val alarm=NotificationChannel("prayer_adhan_v3","Full Adhan",NotificationManager.IMPORTANCE_LOW)
 alarm.description="Full offline Adhan playback; stop it from the notification"
 alarm.setSound(null,null);alarm.enableVibration(false)
 val normal=NotificationChannel("prayer_alerts_v2","Prayer notification sound",NotificationManager.IMPORTANCE_HIGH)
 normal.description="Normal Android notification sound at prayer time"
 normal.setSound(android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION),android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION).build())
 val short=NotificationChannel("prayer_short_v2","Short prayer tone",NotificationManager.IMPORTANCE_HIGH)
 short.description="Short Android notification tone at prayer time"
 short.setSound(android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION),android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION).build())
 val silent=NotificationChannel("prayer_silent_v2","Silent prayer notifications",NotificationManager.IMPORTANCE_LOW);silent.setSound(null,null);silent.enableVibration(false)
 nm.createNotificationChannel(alarm);nm.createNotificationChannel(normal);nm.createNotificationChannel(short);nm.createNotificationChannel(silent)}}
internal fun scheduleAlarms(c:Context,t:PrayerTimes,d:LocalDate,modes:Map<String,String>,zoneName:String){
 val am=c.getSystemService(AlarmManager::class.java)
 val zone=ZoneId.of(zoneName)
 val now=System.currentTimeMillis()
 t.entries().filter{it.first in keys}.forEach{(k,v)->
  val requestCode=d.toEpochDay().toInt()*10+keys.indexOf(k)+1
  val i=Intent(c,PrayerAlarmReceiver::class.java).setAction("com.zine.prayer.PRAYER_ALARM").putExtra("prayer",k)
  val pi=PendingIntent.getBroadcast(c,requestCode,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  if(modes[k]=="OFF"){am.cancel(pi);pi.cancel();return@forEach}
  val at=PrayerCalculator.instantMillis(d,v,zone)
  if(at<=now){am.cancel(pi);return@forEach}
  try{
   if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()){
    android.util.Log.e("LaZinePrayer","Exact-alarm permission missing; prayer $k cannot be guaranteed on time")
    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi)
   }else{
    // User-visible exact alarm; avoids ordinary idle alarm delivery throttling.
    val showIntent=PendingIntent.getActivity(c,9100,Intent(c,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    am.setAlarmClock(AlarmManager.AlarmClockInfo(at,showIntent),pi)
    android.util.Log.i("LaZinePrayer","Scheduled exact alarm-clock prayer $k at $at")
   }
  }catch(e:SecurityException){
   android.util.Log.e("LaZinePrayer","Exact alarm permission denied for $k; using best-effort fallback",e)
   runCatching{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi)}
  }catch(e:RuntimeException){
   android.util.Log.e("LaZinePrayer","Could not schedule $k alarm; trying best-effort fallback",e)
   runCatching{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi)}
  }
 }
}
