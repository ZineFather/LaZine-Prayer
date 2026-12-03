package com.zine.prayer

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable
internal fun QiblaScreen(lang: String, latitude: Double, longitude: Double) {
    val ar = lang == "ar"
    val context = LocalContext.current
    var heading by remember { mutableFloatStateOf(Float.NaN) }
    var sensorAvailable by remember { mutableStateOf(true) }
    val bearing = remember(latitude, longitude) { qiblaBearing(latitude, longitude) }
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetic = manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val field = FloatArray(3)
        var hasGravity = false
        var hasField = false
        sensorAvailable = accelerometer != null && magnetic != null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3); hasGravity = true
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, field, 0, 3); hasField = true
                }
                if (hasGravity && hasField) {
                    val rotation = FloatArray(9)
                    val orientation = FloatArray(3)
                    if (SensorManager.getRotationMatrix(rotation, null, gravity, field)) {
                        SensorManager.getOrientation(rotation, orientation)
                        heading = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        magnetic?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { manager.unregisterListener(listener) }
    }
    val delta = if (heading.isFinite()) ((bearing - heading + 540f) % 360f) - 180f else Float.NaN
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(if (ar) "اتجاه القبلة" else "Qibla direction", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(24.dp)) {
                Text(if (delta.isFinite()) "↑" else "🧭", modifier = Modifier.rotate(if(delta.isFinite()) delta else 0f), fontSize = 76.sp, color = MaterialTheme.colorScheme.primary)
                Text("${bearing.roundToInt()}°", fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Text(if (!sensorAvailable) { if (ar) "البوصلة غير متاحة على هذا الجهاز" else "Compass sensor unavailable" }
                    else if (!heading.isFinite()) { if (ar) "حرّك الهاتف لتحديد الاتجاه" else "Move your phone to detect heading" }
                    else if (ar) "لف الهاتف حتى يتجه السهم نحو القبلة" else "Turn your phone toward the Qibla", fontSize = 14.sp)
                if (heading.isFinite()) {
                    Text(if (ar) "اتجاه الهاتف: ${heading.roundToInt()}°" else "Phone heading: ${heading.roundToInt()}°", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (ar) "اتجاه السهم بالنسبة للهاتف: ${delta.roundToInt()}°" else "Arrow offset: ${delta.roundToInt()}°", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
        Text(if (ar) "الحساب محلي باستخدام إحداثيات المدينة المختارة. قد تحتاج البوصلة إلى المعايرة." else "Calculated offline from your selected city. Compass calibration may be needed.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun qiblaBearing(latitude: Double, longitude: Double): Float {
    val kaabaLat = Math.toRadians(21.4225)
    val kaabaLon = Math.toRadians(39.8262)
    val lat = Math.toRadians(latitude)
    val lon = Math.toRadians(longitude)
    val y = sin(kaabaLon - lon)
    val x = cos(lat) * tan(kaabaLat) - sin(lat) * cos(kaabaLon - lon)
    return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
}
