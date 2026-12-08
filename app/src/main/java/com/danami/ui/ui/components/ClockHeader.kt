package com.danami.ui.ui.components

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextPrimary
import com.danami.ui.ui.theme.TextSubtle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun greetingForHour(hourOfDay: Int): String {
    return when (hourOfDay) {
        in 4..10 -> "Pagi"
        in 11..14 -> "Siang"
        in 15..17 -> "Sore"
        else -> "Malam"
    }
}

private fun currentBatteryPercent(context: Context): Int? {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    if (level < 0 || scale <= 0) return null
    return (level * 100) / scale
}

@Composable
fun ClockHeader(
    customInfoText: String? = null
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    var batteryPercent by remember { mutableStateOf(currentBatteryPercent(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            val currentDate = Date()
            now = currentDate
            batteryPercent = currentBatteryPercent(context)
            val cal = Calendar.getInstance()
            val millisUntilNextMinute =
                ((60 - cal.get(Calendar.SECOND)) * 1000L) - cal.get(Calendar.MILLISECOND)
            delay(millisUntilNextMinute.coerceAtLeast(1000L))
        }
    }

    val timeText = remember(now) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    }
    val dateText = remember(now) {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now)
    }
    val infoText = remember(customInfoText, now, batteryPercent) {
        customInfoText?.takeIf { it.isNotBlank() } ?: run {
            val cal = Calendar.getInstance().apply { time = now }
            val greeting = greetingForHour(cal.get(Calendar.HOUR_OF_DAY))
            val batteryPart = batteryPercent?.let { "$it%" }
            if (batteryPart != null) "$greeting · $batteryPart" else greeting
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = timeText,
            color = TextPrimary,
            fontSize = 44.sp,
            fontWeight = FontWeight.Light
        )
        Text(
            text = dateText,
            color = TextMuted,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = infoText,
            color = TextSubtle,
            fontSize = 12.sp
        )
    }
}
