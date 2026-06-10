package com.github.georgeh1998.timer.feature.current

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.georgeh1998.timer.core.WallClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class CurrentTimeViewModel(
    private val clock: WallClock,
) : ViewModel() {

    val currentTime: StateFlow<String> = flow {
        while (true) {
            val now = clock.nowEpochMillis()
            emit(clock.formatHms(now))
            // 次の秒境界まで待つことでティックのずれを補正する
            delay(1_000 - now % 1_000)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = clock.formatHms(clock.nowEpochMillis()),
    )
}
