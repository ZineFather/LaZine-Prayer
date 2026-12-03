package com.zine.prayer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
internal fun PrayerTrackingScreen(lang: String) {
    val ar = lang == "ar"
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("lazine_prayer_tracking", 0) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", false)) }
    var revision by remember { mutableIntStateOf(0) }
    val today = LocalDate.now()
    val dayKey = today.toString()
    val keys = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    val names = if (ar) listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء") else listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    val weeklyCount = (0..6).sumOf { offset -> keys.count { prefs.getBoolean("${today.minusDays(offset.toLong())}_$it", false) } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(if (ar) "متابعة صلواتي" else "Prayer tracking", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(if (ar) "ميزة اختيارية تحفظ تسجيلاتك على هذا الجهاز فقط." else "Optional tracking. Your entries stay on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Card {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (ar) "تفعيل متابعة الصلاة" else "Enable prayer tracking", modifier = Modifier.padding(top = 12.dp))
                Switch(enabled, { enabled = it; prefs.edit().putBoolean("enabled", it).apply(); revision++ })
            }
        }
        if (enabled) {
            Text(if (ar) "صلوات اليوم" else "Today's prayers", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            keys.forEachIndexed { index, key ->
                val checked = remember(dayKey, key, revision) { prefs.getBoolean("${dayKey}_$key", false) }
                Card {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(names[index], modifier = Modifier.padding(top = 13.dp))
                        Checkbox(checked, { prefs.edit().putBoolean("${dayKey}_$key", it).apply(); revision++ })
                    }
                }
            }
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(if (ar) "ملخص آخر 7 أيام" else "Last 7 days", fontWeight = FontWeight.Bold)
                    Text(if (ar) "سجّلت $weeklyCount من 35 صلاة" else "$weeklyCount of 35 prayers recorded", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(progress = { weeklyCount / 35f }, modifier = Modifier.fillMaxWidth())
                    Text(if (ar) "سجل اختياري للتذكير الشخصي، وليس تقييمًا لك." else "A private personal log, not a judgement.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedButton(onClick = { prefs.edit().clear().putBoolean("enabled", true).apply(); revision++ }, modifier = Modifier.fillMaxWidth()) {
                Text(if (ar) "مسح سجل المتابعة" else "Clear tracking history")
            }
        }
    }
}
