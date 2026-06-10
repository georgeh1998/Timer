package com.github.georgeh1998.timer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.github.georgeh1998.timer.feature.current.CurrentTimeViewModel
import com.github.georgeh1998.timer.feature.pomodoro.PomodoroViewModel
import com.github.georgeh1998.timer.feature.timer.TimerViewModel
import com.github.georgeh1998.timer.ui.TimerApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val pomodoroViewModel: PomodoroViewModel by viewModels()
    private val currentTimeViewModel: CurrentTimeViewModel by viewModels()
    private val timerViewModel: TimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            TimerApp(
                pomodoroViewModel = pomodoroViewModel,
                currentTimeViewModel = currentTimeViewModel,
                timerViewModel = timerViewModel,
            )
        }
    }
}
