package com.github.georgeh1998.timer.feature.current

import app.cash.turbine.test
import com.github.georgeh1998.timer.testutil.FakeWallClock
import com.github.georgeh1998.timer.testutil.ViewModelTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class CurrentTimeViewModelTest : ViewModelTest() {

    // 12:34:56.500 (UTC換算)。秒境界から500msずれた時刻で開始する
    private val baseEpoch = (12 * 3_600L + 34 * 60L + 56L) * 1_000L + 500L

    // C-01
    @Test
    fun 初期値はclockの現在時刻の整形文字列になる() = runTest(dispatcher) {
        val clock = FakeWallClock(dispatcher.scheduler, baseEpoch)
        val vm = CurrentTimeViewModel(clock)
        assertEquals("12:34:56", vm.currentTime.value)
    }

    // C-02 ★秒境界アライメント
    @Test
    fun 秒境界で新しい時刻がemitされる() = runTest(dispatcher) {
        val clock = FakeWallClock(dispatcher.scheduler, baseEpoch)
        val vm = CurrentTimeViewModel(clock)
        vm.currentTime.test {
            assertEquals("12:34:56", awaitItem())
            // 秒境界(残り500ms)まで進めると次の秒が emit される
            advanceTimeBy(500L)
            runCurrent()
            assertEquals("12:34:57", awaitItem())
            // 以降は1秒ごとに更新される
            advanceTimeBy(1_000L)
            runCurrent()
            assertEquals("12:34:58", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // C-03
    @Test
    fun 購読停止から5秒後にフローが止まる() = runTest(dispatcher) {
        val clock = FakeWallClock(dispatcher.scheduler, baseEpoch)
        val vm = CurrentTimeViewModel(clock)
        vm.currentTime.test {
            awaitItem()
            advanceTimeBy(2_000L)
            runCurrent()
            cancelAndIgnoreRemainingEvents()
        }
        // WhileSubscribed(5_000) の猶予を超えるとアップストリームが停止し、
        // それ以降は clock が呼ばれなくなる
        advanceTimeBy(6_000L)
        runCurrent()
        val countAfterStop = clock.nowCallCount
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(countAfterStop, clock.nowCallCount)
    }
}
