package com.danami.ui.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.danami.ui.ui.theme.TextMuted
import com.danami.ui.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ClockHeader() {
    var now by remember { mutableStateOf(Date()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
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
    }
}
