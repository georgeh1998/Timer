package com.github.georgeh1998.timer.core

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeIntervalSince1970
import kotlin.time.TimeSource as KotlinTimeSource

private val processStartMark = KotlinTimeSource.Monotonic.markNow()

internal actual fun platformElapsedMillis(): Long =
    processStartMark.elapsedNow().inWholeMilliseconds

actual fun currentEpochMillis(): Long =
    (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun formatTimeHms(epochMillis: Long): String {
    val formatter = NSDateFormatter().apply { dateFormat = "HH:mm:ss" }
    return formatter.stringFromDate(
        NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)
    )
}
