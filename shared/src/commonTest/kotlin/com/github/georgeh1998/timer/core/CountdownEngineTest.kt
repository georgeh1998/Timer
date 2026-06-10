package com.github.georgeh1998.timer.core

import kotlin.test.Test
import kotlin.test.assertEquals

class CountdownEngineTest {

    // L1-01
    @Test
    fun 経過時間が総時間から減算される() {
        val remaining = CountdownEngine.remainingMillis(
            totalMillis = 10_000L,
            startElapsed = 0L,
            nowElapsed = 3_000L,
            accumulatedMillis = 0L,
        )
        assertEquals(7_000L, remaining)
    }

    // L1-02
    @Test
    fun 一時停止までの累積時間が消費に加算される() {
        val remaining = CountdownEngine.remainingMillis(
            totalMillis = 10_000L,
            startElapsed = 100_000L,
            nowElapsed = 103_000L,
            accumulatedMillis = 4_000L,
        )
        assertEquals(3_000L, remaining)
    }

    // L1-03
    @Test
    fun 総時間を超過しても負にならず0にクランプされる() {
        val remaining = CountdownEngine.remainingMillis(
            totalMillis = 10_000L,
            startElapsed = 0L,
            nowElapsed = 25_000L,
            accumulatedMillis = 0L,
        )
        assertEquals(0L, remaining)
    }

    // L1-04
    @Test
    fun 総時間0は常に0を返す() {
        val remaining = CountdownEngine.remainingMillis(
            totalMillis = 0L,
            startElapsed = 0L,
            nowElapsed = 0L,
            accumulatedMillis = 0L,
        )
        assertEquals(0L, remaining)
    }

    // L1-05
    @Test
    fun 経過0のときは総時間から累積分だけ引かれる() {
        val remaining = CountdownEngine.remainingMillis(
            totalMillis = 10_000L,
            startElapsed = 5_000L,
            nowElapsed = 5_000L,
            accumulatedMillis = 2_500L,
        )
        assertEquals(7_500L, remaining)
    }
}
