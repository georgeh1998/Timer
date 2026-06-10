package com.github.georgeh1998.timer.core

import java.util.Locale

object CountdownEngine {

    /**
     * 実時間(elapsedRealtime)基準で残りミリ秒を算出する。
     * delay のティック誤差や一時停止・バックグラウンド復帰の影響を受けない。
     *
     * @param totalMillis カウントダウンの総時間
     * @param startElapsed 直近の再開時点の elapsedRealtime
     * @param nowElapsed 現在の elapsedRealtime
     * @param accumulatedMillis 一時停止までに消費済みの時間
     */
    fun remainingMillis(
        totalMillis: Long,
        startElapsed: Long,
        nowElapsed: Long,
        accumulatedMillis: Long,
    ): Long {
        val consumed = accumulatedMillis + (nowElapsed - startElapsed)
        return (totalMillis - consumed).coerceAtLeast(0L)
    }
}

fun Long.toClockHMS(): String {
    val totalSeconds = (this + 999) / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

fun Long.toMinSec(): String {
    val totalSeconds = (this + 999) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
