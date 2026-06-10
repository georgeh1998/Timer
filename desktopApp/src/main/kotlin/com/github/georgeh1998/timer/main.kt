package com.github.georgeh1998.timer

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Timer",
    ) {
        App()
    }
}