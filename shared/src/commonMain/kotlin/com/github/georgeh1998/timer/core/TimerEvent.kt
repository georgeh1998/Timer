package com.github.georgeh1998.timer.core

/**
 * タイマーの進行イベント。
 * 現状は画面表示のみが消費するが、将来的に音・バイブレーションなどの
 * 通知手段を追加できるよう ViewModel が SharedFlow で発行する。
 */
sealed interface TimerEvent {
    data object Finished : TimerEvent
    data class PhaseChanged(val phaseName: String) : TimerEvent
}
