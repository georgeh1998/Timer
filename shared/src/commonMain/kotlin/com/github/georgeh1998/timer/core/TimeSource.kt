package com.github.georgeh1998.timer.core

interface TimeSource {
    fun elapsedRealtimeMillis(): Long
}

class SystemTimeSource : TimeSource {
    override fun elapsedRealtimeMillis(): Long = platformElapsedMillis()
}
