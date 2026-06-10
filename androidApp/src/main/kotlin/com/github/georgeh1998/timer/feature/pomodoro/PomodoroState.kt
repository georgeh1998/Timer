package com.github.georgeh1998.timer.feature.pomodoro

enum class PomodoroPhase {
    WORK,
    BREAK,
}

data class PomodoroSettings(
    val workMinutes: Int = 30,
    val breakMinutes: Int = 5,
    val cycles: Int = 4,
) {
    val workMillis: Long get() = workMinutes * 60_000L
    val breakMillis: Long get() = breakMinutes * 60_000L
}

data class PomodoroUiState(
    val phase: PomodoroPhase = PomodoroPhase.WORK,
    val currentCycle: Int = 1,
    val remainingMillis: Long = PomodoroSettings().workMillis,
    val isRunning: Boolean = false,
    val isAllFinished: Boolean = false,
    val settings: PomodoroSettings = PomodoroSettings(),
)
