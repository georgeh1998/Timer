package com.github.georgeh1998.timer.core

/**
 * 現在時刻(壁時計)へのアクセス。
 * テストから時刻を差し替えられるよう、プラットフォーム関数をインターフェースで覆う。
 */
interface WallClock {
    /** 現在時刻のエポックミリ秒。 */
    fun nowEpochMillis(): Long

    /** エポックミリ秒を端末のタイムゾーンで HH:mm:ss 形式に整形する。 */
    fun formatHms(epochMillis: Long): String
}

class SystemWallClock : WallClock {
    override fun nowEpochMillis(): Long = currentEpochMillis()
    override fun formatHms(epochMillis: Long): String = formatTimeHms(epochMillis)
}
