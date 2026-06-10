package com.github.georgeh1998.timer.feature.current

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class CurrentTimeViewModel @Inject constructor() : ViewModel() {

    val currentTime: StateFlow<String> = flow {
        while (true) {
            val now = System.currentTimeMillis()
            emit(formatTime(now))
            // 次の秒境界まで待つことでティックのずれを補正する
            delay(1_000 - now % 1_000)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = formatTime(System.currentTimeMillis()),
    )

    private fun formatTime(epochMillis: Long): String =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(epochMillis))
}
