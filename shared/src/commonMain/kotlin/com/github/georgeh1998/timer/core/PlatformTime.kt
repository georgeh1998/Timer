package com.github.georgeh1998.timer.core

/** 単調増加クロックの経過ミリ秒。タイマーの進行計算に使う。 */
internal expect fun platformElapsedMillis(): Long

/** 現在時刻のエポックミリ秒。 */
expect fun currentEpochMillis(): Long

/** エポックミリ秒を端末のタイムゾーンで HH:mm:ss 形式に整形する。 */
expect fun formatTimeHms(epochMillis: Long): String
