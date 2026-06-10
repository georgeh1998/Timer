package com.github.georgeh1998.timer.feature.current

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import com.github.georgeh1998.timer.testutil.FakeWallClock
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CurrentTimeScreenTest {

    // U-11
    @Test
    fun clockの時刻がHHmmss形式で表示される() = runComposeUiTest {
        // 12:34:56 (UTC換算)
        val clock = FakeWallClock(baseEpochMillis = (12 * 3_600L + 34 * 60L + 56L) * 1_000L)
        val vm = CurrentTimeViewModel(clock)
        setContent { CurrentTimeScreen(viewModel = vm) }

        onNodeWithTag(CurrentTimeScreenTags.TIME_TEXT).assertTextEquals("12:34:56")
    }
}
