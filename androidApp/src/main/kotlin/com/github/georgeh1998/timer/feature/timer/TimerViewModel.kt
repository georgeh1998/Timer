package com.github.georgeh1998.timer.feature.timer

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

data class TimerUiState(
    val remainingMillis: Long = DEFAULT_TOTAL_MILLIS,
    val totalMillis: Long = DEFAULT_TOTAL_MILLIS,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val settingHours: Int = 0,
    val settingMinutes: Int = 5,
    val settingSeconds: Int = 0,
) {
    companion object {
        const val DEFAULT_TOTAL_MILLIS = 5 * 60 * 1_000L
    }
}

@HiltViewModel
class TimerViewModel @Inject constructor(
    private val timeSource: TimeSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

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
        if (state.isRunning || state.isFinished || state.totalMillis <= 0L) return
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
        _uiState.update {
            it.copy(remainingMillis = it.totalMillis, isRunning = false, isFinished = false)
        }
    }

    fun updateSettings(hours: Int, minutes: Int, seconds: Int) {
        stopTickLoop()
        accumulatedMillis = 0L
        val h = hours.coerceIn(0, 99)
        val m = minutes.coerceIn(0, 59)
        val s = seconds.coerceIn(0, 59)
        val total = (h * 3_600L + m * 60L + s) * 1_000L
        _uiState.value = TimerUiState(
            remainingMillis = total,
            totalMillis = total,
            settingHours = h,
            settingMinutes = m,
            settingSeconds = s,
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
                val remaining = CountdownEngine.remainingMillis(
                    totalMillis = _uiState.value.totalMillis,
                    startElapsed = startElapsed,
                    nowElapsed = now,
                    accumulatedMillis = accumulatedMillis,
                )
                if (remaining <= 0L) {
                    _uiState.update {
                        it.copy(remainingMillis = 0L, isRunning = false, isFinished = true)
                    }
                    _events.tryEmit(TimerEvent.Finished)
                    break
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

    companion object {
        private const val TICK_MILLIS = 250L
    }
}
