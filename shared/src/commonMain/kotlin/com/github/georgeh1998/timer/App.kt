package com.github.georgeh1998.timer

import androidx.compose.runtime.Composable
import com.github.georgeh1998.timer.feature.current.CurrentTimeViewModel
import com.github.georgeh1998.timer.feature.pomodoro.PomodoroViewModel
import com.github.georgeh1998.timer.feature.timer.TimerViewModel
import com.github.georgeh1998.timer.ui.TimerApp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    // ページ切替で破棄されないよう、Pager の外(ルート)で ViewModel を取得する
    val pomodoroViewModel: PomodoroViewModel = koinViewModel()
    val currentTimeViewModel: CurrentTimeViewModel = koinViewModel()
    val timerViewModel: TimerViewModel = koinViewModel()

    TimerApp(
        pomodoroViewModel = pomodoroViewModel,
        currentTimeViewModel = currentTimeViewModel,
        timerViewModel = timerViewModel,
    )
}
