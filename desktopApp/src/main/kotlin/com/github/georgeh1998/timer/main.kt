package com.github.georgeh1998.timer

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.github.georgeh1998.timer.di.initKoin

fun main() {
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Timer",
        ) {
            App()
        }
    }
}
