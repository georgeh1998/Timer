package com.github.georgeh1998.timer.core

import android.os.SystemClock
import javax.inject.Inject

interface TimeSource {
    fun elapsedRealtimeMillis(): Long
}

class SystemTimeSource @Inject constructor() : TimeSource {
    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
}
