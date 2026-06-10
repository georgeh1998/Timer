package com.github.georgeh1998.timer.feature.timer

import app.cash.turbine.test
import com.github.georgeh1998.timer.core.TimerEvent
import com.github.georgeh1998.timer.testutil.ViewModelTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest : ViewModelTest() {

    private val fiveMinutes = 5 * 60_000L

    // T-01
    @Test
    fun 初期状態は5分で停止している() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        val state = vm.uiState.value
        assertEquals(fiveMinutes, state.remainingMillis)
        assertEquals(fiveMinutes, state.totalMillis)
        assertFalse(state.isRunning)
        assertFalse(state.isFinished)
        assertEquals(0, state.settingHours)
        assertEquals(5, state.settingMinutes)
        assertEquals(0, state.settingSeconds)
    }

    // T-02
    @Test
    fun 開始して1分経過すると残りが4分になる() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(4 * 60_000L, vm.uiState.value.remainingMillis)
        assertTrue(vm.uiState.value.isRunning)
    }

    // T-03
    @Test
    fun 実行中のstartはタイマーをリセットしない() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        vm.start() // 二重開始は no-op
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(3 * 60_000L, vm.uiState.value.remainingMillis)
    }

    // T-04
    @Test
    fun 一時停止中は時間が経過しても残りが減らない() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        vm.pause()
        advanceTimeBy(10 * 60_000L)
        runCurrent()
        assertEquals(4 * 60_000L, vm.uiState.value.remainingMillis)
        assertFalse(vm.uiState.value.isRunning)
    }

    // T-05 ★補正ロジック
    @Test
    fun 一時停止から再開すると正確に続きから進む() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        vm.pause()
        advanceTimeBy(10 * 60_000L)
        runCurrent()
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(3 * 60_000L, vm.uiState.value.remainingMillis)
    }

    // T-06 ★累積誤差
    @Test
    fun 複数回の一時停止と再開でも合計消費時間が正確() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        repeat(3) {
            vm.start()
            advanceTimeBy(30_000L) // 30秒進める
            runCurrent()
            vm.pause()
            advanceTimeBy(77_000L) // 停止中の放置(中途半端な時間)
            runCurrent()
        }
        // 合計消費は 30秒 × 3 = 90秒
        assertEquals(fiveMinutes - 90_000L, vm.uiState.value.remainingMillis)
    }

    // T-07
    @Test
    fun 完了時にFinishedイベントが発行され状態が完了になる() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.events.test {
            vm.start()
            advanceTimeBy(fiveMinutes + 1_000L)
            runCurrent()
            assertEquals(TimerEvent.Finished, awaitItem())
        }
        val state = vm.uiState.value
        assertEquals(0L, state.remainingMillis)
        assertTrue(state.isFinished)
        assertFalse(state.isRunning)
    }

    // T-08
    @Test
    fun 完了後のstartはno_op() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(fiveMinutes + 1_000L)
        runCurrent()
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        val state = vm.uiState.value
        assertTrue(state.isFinished)
        assertFalse(state.isRunning)
        assertEquals(0L, state.remainingMillis)
    }

    // T-09
    @Test
    fun resetで総時間に戻りフラグがクリアされる() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        vm.reset()
        val state = vm.uiState.value
        assertEquals(fiveMinutes, state.remainingMillis)
        assertFalse(state.isRunning)
        assertFalse(state.isFinished)
        // リセット後に開始すると総時間から正しく進む(累積クリアの確認)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(4 * 60_000L, vm.uiState.value.remainingMillis)
    }

    // T-10
    @Test
    fun updateSettingsで総時間と設定値が反映される() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.updateSettings(hours = 1, minutes = 30, seconds = 0)
        val state = vm.uiState.value
        assertEquals(5_400_000L, state.totalMillis)
        assertEquals(5_400_000L, state.remainingMillis)
        assertEquals(1, state.settingHours)
        assertEquals(30, state.settingMinutes)
        assertEquals(0, state.settingSeconds)
    }

    // T-11
    @Test
    fun updateSettingsの範囲外入力はコアースされる() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.updateSettings(hours = 100, minutes = 75, seconds = -1)
        val state = vm.uiState.value
        assertEquals(99, state.settingHours)
        assertEquals(59, state.settingMinutes)
        assertEquals(0, state.settingSeconds)
        assertEquals((99 * 3_600L + 59 * 60L) * 1_000L, state.totalMillis)
    }

    // T-12
    @Test
    fun 実行中のupdateSettingsは停止して新設定で初期化される() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        advanceTimeBy(30_000L)
        runCurrent()
        vm.updateSettings(hours = 0, minutes = 10, seconds = 0)
        assertEquals(600_000L, vm.uiState.value.remainingMillis)
        assertFalse(vm.uiState.value.isRunning)
        // 停止しているので時間が経っても減らない
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(600_000L, vm.uiState.value.remainingMillis)
        // 再開すると新設定から正しく進む(累積クリアの確認)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(540_000L, vm.uiState.value.remainingMillis)
    }

    // T-13
    @Test
    fun 総時間0のときstartはno_op() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.updateSettings(hours = 0, minutes = 0, seconds = 0)
        vm.start()
        runCurrent()
        assertFalse(vm.uiState.value.isRunning)
    }

    // T-14 ★可視性制御
    @Test
    fun UI非表示中も論理的に進行し復帰時に即時補正される() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.start()
        runCurrent()
        vm.onUiHidden()
        advanceTimeBy(2 * 60_000L)
        runCurrent()
        // 非表示中は表示更新されない
        assertEquals(fiveMinutes, vm.uiState.value.remainingMillis)
        vm.onUiVisible()
        runCurrent()
        // 復帰した瞬間に実時間基準で補正される
        assertEquals(3 * 60_000L, vm.uiState.value.remainingMillis)
        assertTrue(vm.uiState.value.isRunning)
    }

    // T-15 ★復帰時完了
    @Test
    fun UI非表示中に完了時刻を過ぎると復帰時にFinishedになる() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.events.test {
            vm.start()
            runCurrent()
            vm.onUiHidden()
            advanceTimeBy(6 * 60_000L)
            runCurrent()
            vm.onUiVisible()
            runCurrent()
            assertEquals(TimerEvent.Finished, awaitItem())
        }
        val state = vm.uiState.value
        assertEquals(0L, state.remainingMillis)
        assertTrue(state.isFinished)
        assertFalse(state.isRunning)
    }

    // T-16
    @Test
    fun 非実行中のonUiVisibleではティックループが立ち上がらない() = runTest(dispatcher) {
        val vm = TimerViewModel(timeSource)
        vm.onUiVisible()
        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(fiveMinutes, vm.uiState.value.remainingMillis)
        assertFalse(vm.uiState.value.isRunning)
    }
}
