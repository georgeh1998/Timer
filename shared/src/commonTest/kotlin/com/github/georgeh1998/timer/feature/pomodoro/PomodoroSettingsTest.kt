package com.github.georgeh1998.timer.feature.pomodoro

import kotlin.test.Test
import kotlin.test.assertEquals

class PomodoroSettingsTest {

    // L1-09
    @Test
    fun 作業時間と休憩時間が分からミリ秒に変換される() {
        val settings = PomodoroSettings(workMinutes = 25, breakMinutes = 5, cycles = 4)
        assertEquals(1_500_000L, settings.workMillis)
        assertEquals(300_000L, settings.breakMillis)
    }

    // L1-09
    @Test
    fun デフォルト設定は作業30分_休憩5分_4サイクル() {
        val settings = PomodoroSettings()
        assertEquals(1_800_000L, settings.workMillis)
        assertEquals(300_000L, settings.breakMillis)
        assertEquals(4, settings.cycles)
    }
}
