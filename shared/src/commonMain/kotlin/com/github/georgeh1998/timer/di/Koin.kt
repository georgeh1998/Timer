package com.github.georgeh1998.timer.di

import com.github.georgeh1998.timer.core.SystemTimeSource
import com.github.georgeh1998.timer.core.SystemWallClock
import com.github.georgeh1998.timer.core.TimeSource
import com.github.georgeh1998.timer.core.WallClock
import com.github.georgeh1998.timer.feature.current.CurrentTimeViewModel
import com.github.georgeh1998.timer.feature.pomodoro.PomodoroViewModel
import com.github.georgeh1998.timer.feature.timer.TimerViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    singleOf(::SystemTimeSource) { bind<TimeSource>() }
    singleOf(::SystemWallClock) { bind<WallClock>() }
    viewModelOf(::PomodoroViewModel)
    viewModelOf(::TimerViewModel)
    viewModelOf(::CurrentTimeViewModel)
}

/** 各プラットフォームのエントリポイントから一度だけ呼び出す。 */
fun initKoin() {
    startKoin {
        modules(appModule)
    }
}
