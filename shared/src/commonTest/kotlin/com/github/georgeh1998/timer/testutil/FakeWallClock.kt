package com.github.georgeh1998.timer.testutil

import com.github.georgeh1998.timer.core.WallClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler

/**
 * テスト用の WallClock。
 * scheduler を渡すと仮想クロックに同期してエポックが進む。
 *
 * SystemWallClock と異なり、formatHms はタイムゾーンに依存しない UTC 演算で整形する。
 * テストの baseEpochMillis は UTC 基準で指定すること(実行環境の TZ に左右されない)。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FakeWallClock(
    private val scheduler: TestCoroutineScheduler? = null,
    var baseEpochMillis: Long = 0L,
) : WallClock {

    var nowCallCount: Int = 0
        private set

    override fun nowEpochMillis(): Long {
        nowCallCount++
        return baseEpochMillis + (scheduler?.currentTime ?: 0L)
    }

    override fun formatHms(epochMillis: Long): String {
        val totalSeconds = epochMillis / 1_000
        val hours = (totalSeconds / 3_600) % 24
        val minutes = (totalSeconds % 3_600) / 60
        val seconds = totalSeconds % 60
        return "${hours.pad2()}:${minutes.pad2()}:${seconds.pad2()}"
    }

    private fun Long.pad2(): String = toString().padStart(2, '0')
}
