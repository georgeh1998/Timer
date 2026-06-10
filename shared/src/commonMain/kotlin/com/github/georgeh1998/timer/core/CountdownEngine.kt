package com.github.georgeh1998.timer.core

object CountdownEngine {

    /**
     * 実時間(単調増加クロック)基準で残りミリ秒を算出する。
     * delay のティック誤差や一時停止・バックグラウンド復帰の影響を受けない。
     *
     * @param totalMillis カウントダウンの総時間
     * @param startElapsed 直近の再開時点の経過時刻
     * @param nowElapsed 現在の経過時刻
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

private fun Long.pad2(): String = toString().padStart(2, '0')

fun Long.toClockHMS(): String {
    val totalSeconds = (this + 999) / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return "${hours.pad2()}:${minutes.pad2()}:${seconds.pad2()}"
}

fun Long.toMinSec(): String {
    val totalSeconds = (this + 999) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "${minutes.pad2()}:${seconds.pad2()}"
}
