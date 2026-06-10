package com.github.georgeh1998.timer

import android.app.Application
import com.github.georgeh1998.timer.di.initKoin

class TimerApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
