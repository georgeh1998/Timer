package com.github.georgeh1998.timer.feature.pomodoro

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
class PomodoroViewModelTest : ViewModelTest() {

    // P-01
    @Test
    fun 初期状態はWORKフェーズのサイクル1で30分() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        val state = vm.uiState.value
        assertEquals(PomodoroPhase.WORK, state.phase)
        assertEquals(1, state.currentCycle)
        assertEquals(1_800_000L, state.remainingMillis)
        assertFalse(state.isRunning)
        assertFalse(state.isAllFinished)
    }

    // P-02
    @Test
    fun WORK完了でBREAKへ遷移しPhaseChangedが発行される() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 2)
        vm.events.test {
            vm.start()
            advanceTimeBy(61_000L)
            runCurrent()
            assertEquals(TimerEvent.PhaseChanged(PomodoroPhase.BREAK.name), awaitItem())
        }
        assertEquals(PomodoroPhase.BREAK, vm.uiState.value.phase)
        assertEquals(1, vm.uiState.value.currentCycle)
    }

    // P-03
    @Test
    fun BREAK完了で次サイクルのWORKへ遷移しサイクルが増える() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 2)
        vm.events.test {
            vm.start()
            advanceTimeBy(61_000L)
            runCurrent()
            assertEquals(TimerEvent.PhaseChanged(PomodoroPhase.BREAK.name), awaitItem())
            advanceTimeBy(60_000L) // 合計121秒: 休憩60秒も完了
            runCurrent()
            assertEquals(TimerEvent.PhaseChanged(PomodoroPhase.WORK.name), awaitItem())
        }
        assertEquals(PomodoroPhase.WORK, vm.uiState.value.phase)
        assertEquals(2, vm.uiState.value.currentCycle)
    }

    // P-04 ★overshoot 引き継ぎ
    @Test
    fun フェーズ超過分が次フェーズの残りから差し引かれる() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 2)
        vm.start()
        runCurrent()
        vm.onUiHidden()
        // 作業60秒 + 30秒超過した時点で復帰
        advanceTimeBy(90_000L)
        runCurrent()
        vm.onUiVisible()
        runCurrent()
        val state = vm.uiState.value
        assertEquals(PomodoroPhase.BREAK, state.phase)
        assertEquals(30_000L, state.remainingMillis)
    }

    // P-05
    @Test
    fun 最終サイクルのBREAK完了で全完了になりFinishedが発行される() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 1)
        vm.events.test {
            vm.start()
            advanceTimeBy(121_000L)
            runCurrent()
            assertEquals(TimerEvent.PhaseChanged(PomodoroPhase.BREAK.name), awaitItem())
            assertEquals(TimerEvent.Finished, awaitItem())
        }
        val state = vm.uiState.value
        assertTrue(state.isAllFinished)
        assertFalse(state.isRunning)
        assertEquals(0L, state.remainingMillis)
    }

    // P-06 ★複数フェーズ一括スキップ
    @Test
    fun 長時間バックグラウンド後は複数フェーズを一気に進めて正しい位置に合う() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 25, breakMinutes = 5, cycles = 4)
        vm.start()
        runCurrent()
        vm.onUiHidden()
        // (作業25 + 休憩5) × 2周 + 10分 = 70分放置
        advanceTimeBy(70 * 60_000L)
        runCurrent()
        vm.onUiVisible()
        runCurrent()
        val state = vm.uiState.value
        assertEquals(3, state.currentCycle)
        assertEquals(PomodoroPhase.WORK, state.phase)
        assertEquals(15 * 60_000L, state.remainingMillis)
        assertTrue(state.isRunning)
    }

    // P-07 ★全サイクル超過
    @Test
    fun 全サイクル分以上放置すると全完了で停止し無限ループしない() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 2)
        vm.start()
        runCurrent()
        vm.onUiHidden()
        advanceTimeBy(60 * 60_000L) // 全4分のところを1時間放置
        runCurrent()
        vm.onUiVisible()
        runCurrent()
        val state = vm.uiState.value
        assertTrue(state.isAllFinished)
        assertFalse(state.isRunning)
        assertEquals(0L, state.remainingMillis)
    }

    // P-08
    @Test
    fun 一時停止と再開がフェーズをまたいでも正確() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 2)
        vm.start()
        advanceTimeBy(30_000L) // 作業の途中まで
        runCurrent()
        vm.pause()
        advanceTimeBy(5 * 60_000L) // 停止中に放置
        runCurrent()
        assertEquals(30_000L, vm.uiState.value.remainingMillis)
        assertEquals(PomodoroPhase.WORK, vm.uiState.value.phase)
        vm.start()
        advanceTimeBy(31_000L) // 合計消費61秒: 作業完了+休憩1秒
        runCurrent()
        val state = vm.uiState.value
        assertEquals(PomodoroPhase.BREAK, state.phase)
        assertEquals(59_000L, state.remainingMillis)
    }

    // P-09
    @Test
    fun resetで設定は維持されWORKのサイクル1に戻る() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 2, breakMinutes = 1, cycles = 3)
        vm.start()
        advanceTimeBy(150_000L) // 作業2分を超えてBREAKに入る
        runCurrent()
        assertEquals(PomodoroPhase.BREAK, vm.uiState.value.phase)
        vm.reset()
        val state = vm.uiState.value
        assertEquals(PomodoroPhase.WORK, state.phase)
        assertEquals(1, state.currentCycle)
        assertEquals(120_000L, state.remainingMillis)
        assertFalse(state.isRunning)
        assertFalse(state.isAllFinished)
        assertEquals(PomodoroSettings(workMinutes = 2, breakMinutes = 1, cycles = 3), state.settings)
    }

    // P-10
    @Test
    fun updateSettingsの範囲外入力はコアースされる() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 0, breakMinutes = 1000, cycles = 0)
        assertEquals(PomodoroSettings(workMinutes = 1, breakMinutes = 999, cycles = 1), vm.uiState.value.settings)
        vm.updateSettings(workMinutes = 1000, breakMinutes = 0, cycles = 100)
        assertEquals(PomodoroSettings(workMinutes = 999, breakMinutes = 1, cycles = 99), vm.uiState.value.settings)
    }

    // P-11
    @Test
    fun 全完了後のstartはno_op() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 1, breakMinutes = 1, cycles = 1)
        vm.start()
        advanceTimeBy(121_000L)
        runCurrent()
        assertTrue(vm.uiState.value.isAllFinished)
        vm.start()
        advanceTimeBy(60_000L)
        runCurrent()
        assertTrue(vm.uiState.value.isAllFinished)
        assertFalse(vm.uiState.value.isRunning)
    }

    // P-12 ★可視性×フェーズ遷移(フェーズ境界ちょうどの放置)
    @Test
    fun UI非表示で長時間経過後の復帰でフェーズとサイクルが正しく補正される() = runTest(dispatcher) {
        val vm = PomodoroViewModel(timeSource)
        vm.updateSettings(workMinutes = 10, breakMinutes = 5, cycles = 3)
        vm.start()
        runCurrent()
        vm.onUiHidden()
        // (10+5)×2周 + 作業10分ちょうど = 40分。3周目の作業がちょうど終わった境界
        advanceTimeBy(40 * 60_000L)
        runCurrent()
        vm.onUiVisible()
        runCurrent()
        val state = vm.uiState.value
        assertEquals(3, state.currentCycle)
        assertEquals(PomodoroPhase.BREAK, state.phase)
        assertEquals(5 * 60_000L, state.remainingMillis)
    }
}
