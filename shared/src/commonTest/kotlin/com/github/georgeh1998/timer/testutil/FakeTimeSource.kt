package com.github.georgeh1998.timer.testutil

import com.github.georgeh1998.timer.core.TimeSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler

/**
 * 仮想クロックと完全に同期する TimeSource。
 * advanceTimeBy がそのまま「実時間の経過」になるため、
 * delay のティックとタイマーの経過時間計算を1本の時間軸で制御できる。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FakeTimeSource(
    private val scheduler: TestCoroutineScheduler,
) : TimeSource {
    override fun elapsedRealtimeMillis(): Long = scheduler.currentTime
}

/**
 * テストコードから now を直接書き換えられる TimeSource。
 * 仮想クロックを使わない Compose UI テストで使う。
 */
class ManualTimeSource(
    var now: Long = 0L,
) : TimeSource {
    override fun elapsedRealtimeMillis(): Long = now
}
