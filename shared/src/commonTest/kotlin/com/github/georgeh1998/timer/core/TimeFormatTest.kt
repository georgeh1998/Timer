package com.github.georgeh1998.timer.core

import kotlin.test.Test
import kotlin.test.assertEquals

class TimeFormatTest {

    // L1-06: 残り1msでも「00:00:01」と表示する切り上げ仕様の固定。
    // 0になった瞬間に終了表示へ切り替わるというUX上の意図がある。
    @Test
    fun toClockHMSは1ミリ秒でも1秒に切り上げる() {
        assertEquals("00:00:01", 1L.toClockHMS())
        assertEquals("00:00:01", 999L.toClockHMS())
        assertEquals("00:00:01", 1_000L.toClockHMS())
        assertEquals("00:00:02", 1_001L.toClockHMS())
    }

    // L1-06
    @Test
    fun toClockHMSはちょうど0のとき00_00_00() {
        assertEquals("00:00:00", 0L.toClockHMS())
    }

    // L1-07
    @Test
    fun toClockHMSの桁境界() {
        assertEquals("00:59:59", 3_599_000L.toClockHMS())
        assertEquals("01:00:00", 3_600_000L.toClockHMS())
        // 3599.001秒は切り上げで3600秒になるため 01:00:00 と表示する(仕様)
        assertEquals("01:00:00", 3_599_001L.toClockHMS())
        assertEquals("99:59:59", (99 * 3_600_000L + 59 * 60_000L + 59_000L).toClockHMS())
    }

    // L1-08
    @Test
    fun toMinSecは60分超で分が2桁を超えて伸びる() {
        assertEquals("00:00", 0L.toMinSec())
        assertEquals("05:00", 300_000L.toMinSec())
        assertEquals("90:00", 5_400_000L.toMinSec())
        assertEquals("120:01", (120 * 60_000L + 1L).toMinSec())
    }
}
