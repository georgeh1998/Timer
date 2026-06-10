package com.github.georgeh1998.timer.feature.pomodoro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.georgeh1998.timer.core.CountdownEngine
import com.github.georgeh1998.timer.core.TimeSource
import com.github.georgeh1998.timer.core.TimerEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@HiltViewModel
class PomodoroViewModel @Inject constructor(
    private val timeSource: TimeSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TimerEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<TimerEvent> = _events.asSharedFlow()

    private var tickJob: Job? = null

    // タイマーの論理的な進行は実時間(elapsedRealtime)基準。
    // ティックループは表示更新のみを担うため、止めても進行は狂わない。
    private var startElapsed = 0L
    private var accumulatedMillis = 0L
    private var uiVisible = true

    fun start() {
        val state = _uiState.value
        if (state.isRunning || state.isAllFinished) return
        if (state.settings.workMillis <= 0L) return
        startElapsed = timeSource.elapsedRealtimeMillis()
        _uiState.update { it.copy(isRunning = true) }
        startTickLoop()
    }

    fun pause() {
        if (!_uiState.value.isRunning) return
        stopTickLoop()
        accumulatedMillis += timeSource.elapsedRealtimeMillis() - startElapsed
        _uiState.update { it.copy(isRunning = false) }
    }

    fun reset() {
        stopTickLoop()
        accumulatedMillis = 0L
        val settings = _uiState.value.settings
        _uiState.value = PomodoroUiState(
            remainingMillis = settings.workMillis,
            settings = settings,
        )
    }

    fun updateSettings(workMinutes: Int, breakMinutes: Int, cycles: Int) {
        stopTickLoop()
        accumulatedMillis = 0L
        val settings = PomodoroSettings(
            workMinutes = workMinutes.coerceIn(1, 999),
            breakMinutes = breakMinutes.coerceIn(1, 999),
            cycles = cycles.coerceIn(1, 99),
        )
        _uiState.value = PomodoroUiState(
            remainingMillis = settings.workMillis,
            settings = settings,
        )
    }

    /** 画面が可視になった。実時間から残りを即時補正し、表示更新を再開する。 */
    fun onUiVisible() {
        uiVisible = true
        if (_uiState.value.isRunning) startTickLoop()
    }

    /** 画面が不可視になった。バッテリー節約のため表示更新を止める。 */
    fun onUiHidden() {
        uiVisible = false
        stopTickLoop()
    }

    private fun startTickLoop() {
        if (!uiVisible) return
        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (isActive) {
                val now = timeSource.elapsedRealtimeMillis()
                var remaining = CountdownEngine.remainingMillis(
                    totalMillis = phaseDurationMillis(),
                    startElapsed = startElapsed,
                    nowElapsed = now,
                    accumulatedMillis = accumulatedMillis,
                )
                // 超過分は次のフェーズへ引き継ぐ。長時間バックグラウンド後は
                // 複数フェーズを一気に進めて正しいフェーズ・サイクルに合わせる
                while (remaining <= 0L) {
                    val overshoot =
                        accumulatedMillis + (now - startElapsed) - phaseDurationMillis()
                    advancePhase(overshootMillis = overshoot, nowElapsed = now)
                    if (_uiState.value.isAllFinished) return@launch
                    remaining = CountdownEngine.remainingMillis(
                        totalMillis = phaseDurationMillis(),
                        startElapsed = startElapsed,
                        nowElapsed = now,
                        accumulatedMillis = accumulatedMillis,
                    )
                }
                _uiState.update { it.copy(remainingMillis = remaining) }
                delay(TICK_MILLIS)
            }
        }
    }

    private fun stopTickLoop() {
        tickJob?.cancel()
        tickJob = null
    }

    private fun phaseDurationMillis(): Long {
        val state = _uiState.value
        return when (state.phase) {
            PomodoroPhase.WORK -> state.settings.workMillis
            PomodoroPhase.BREAK -> state.settings.breakMillis
        }
    }

    private fun advancePhase(overshootMillis: Long, nowElapsed: Long) {
        startElapsed = nowElapsed
        accumulatedMillis = overshootMillis
        val state = _uiState.value
        when (state.phase) {
            PomodoroPhase.WORK -> {
                _uiState.update {
                    it.copy(
                        phase = PomodoroPhase.BREAK,
                        remainingMillis = (it.settings.breakMillis - overshootMillis)
                            .coerceAtLeast(0L),
                    )
                }
                _events.tryEmit(TimerEvent.PhaseChanged(PomodoroPhase.BREAK.name))
            }

            PomodoroPhase.BREAK -> {
                if (state.currentCycle >= state.settings.cycles) {
                    _uiState.update {
                        it.copy(
                            remainingMillis = 0L,
                            isRunning = false,
                            isAllFinished = true,
                        )
                    }
                    _events.tryEmit(TimerEvent.Finished)
                } else {
                    _uiState.update {
                        it.copy(
                            phase = PomodoroPhase.WORK,
                            currentCycle = it.currentCycle + 1,
                            remainingMillis = (it.settings.workMillis - overshootMillis)
                                .coerceAtLeast(0L),
                        )
                    }
                    _events.tryEmit(TimerEvent.PhaseChanged(PomodoroPhase.WORK.name))
                }
            }
        }
    }

    companion object {
        private const val TICK_MILLIS = 250L
    }
}
