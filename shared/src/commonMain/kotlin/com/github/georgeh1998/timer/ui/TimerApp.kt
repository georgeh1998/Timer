package com.github.georgeh1998.timer.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.georgeh1998.timer.feature.current.CurrentTimeScreen
import com.github.georgeh1998.timer.feature.current.CurrentTimeViewModel
import com.github.georgeh1998.timer.feature.pomodoro.PomodoroScreen
import com.github.georgeh1998.timer.feature.pomodoro.PomodoroViewModel
import com.github.georgeh1998.timer.feature.timer.TimerScreen
import com.github.georgeh1998.timer.feature.timer.TimerViewModel

private const val PAGE_POMODORO = 0
private const val PAGE_CURRENT = 1
private const val PAGE_TIMER = 2
private const val PAGE_COUNT = 3

@Composable
fun TimerApp(
    pomodoroViewModel: PomodoroViewModel,
    currentTimeViewModel: CurrentTimeViewModel,
    timerViewModel: TimerViewModel,
) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val pagerState = rememberPagerState(pageCount = { PAGE_COUNT })
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding()
                    .pagerMouseDrag(pagerState),
            ) { page ->
                val isPageVisible = pagerState.currentPage == page
                when (page) {
                    PAGE_POMODORO -> PomodoroScreen(
                        viewModel = pomodoroViewModel,
                        isPageVisible = isPageVisible,
                    )

                    PAGE_CURRENT -> CurrentTimeScreen(viewModel = currentTimeViewModel)

                    PAGE_TIMER -> TimerScreen(
                        viewModel = timerViewModel,
                        isPageVisible = isPageVisible,
                    )
                }
            }
        }
    }
}
