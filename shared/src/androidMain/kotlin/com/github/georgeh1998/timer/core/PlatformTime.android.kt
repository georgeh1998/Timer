package com.github.georgeh1998.timer.core

import android.os.SystemClock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// elapsedRealtime はディープスリープ中も進むため、バックグラウンド復帰後も正確
internal actual fun platformElapsedMillis(): Long = SystemClock.elapsedRealtime()

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun formatTimeHms(epochMillis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(epochMillis))
