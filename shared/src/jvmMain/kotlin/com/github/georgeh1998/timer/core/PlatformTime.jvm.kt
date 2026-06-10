package com.github.georgeh1998.timer.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal actual fun platformElapsedMillis(): Long = System.nanoTime() / 1_000_000

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun formatTimeHms(epochMillis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(epochMillis))
