package com.github.georgeh1998.timer.feature.timer

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import com.github.georgeh1998.timer.testutil.ManualTimeSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * uiState → 表示の写像と、操作 → ViewModel の結線を検証する。
 * 時間進行そのものの正しさは TimerViewModelTest(Layer 2)で担保済み。
 */
@OptIn(ExperimentalTestApi::class)
class TimerScreenTest {

    // U-01
    @Test
    fun 初期表示は5分でボタンが揃っている() = runComposeUiTest {
        val vm = TimerViewModel(ManualTimeSource())
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.REMAINING).assertTextEquals("00:05:00")
        onNodeWithTag(TimerScreenTags.START_PAUSE).assertIsDisplayed()
        onNodeWithTag(TimerScreenTags.RESET).assertIsDisplayed()
    }

    // U-02
    @Test
    fun 開始クリックでタイマーが開始される() = runComposeUiTest {
        val vm = TimerViewModel(ManualTimeSource())
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.START_PAUSE).performClick()
        waitForIdle()
        assertTrue(vm.uiState.value.isRunning)
        // 実行中にもう一度クリックすると一時停止になる(ラベル: 一時停止)
        onNodeWithTag(TimerScreenTags.START_PAUSE).performClick()
        waitForIdle()
        assertFalse(vm.uiState.value.isRunning)
    }

    // U-03
    @Test
    fun 一時停止後は途中の残り時間が表示され再開できる() = runComposeUiTest {
        val time = ManualTimeSource()
        val vm = TimerViewModel(time)
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.START_PAUSE).performClick()
        // 1分経過させてから表示更新を待ち、一時停止する
        time.now = 60_000L
        waitUntil(timeoutMillis = 5_000L) { vm.uiState.value.remainingMillis <= 4 * 60_000L }
        onNodeWithTag(TimerScreenTags.START_PAUSE).performClick()
        waitForIdle()

        assertFalse(vm.uiState.value.isRunning)
        onNodeWithTag(TimerScreenTags.REMAINING).assertTextEquals("00:04:00")
        // 再開(ラベル: 再開)できる
        onNodeWithTag(TimerScreenTags.START_PAUSE).performClick()
        waitForIdle()
        assertTrue(vm.uiState.value.isRunning)
    }

    // U-04
    @Test
    fun 完了状態では時間切れ表示が出て開始ボタンが無効になる() = runComposeUiTest {
        val time = ManualTimeSource()
        val vm = TimerViewModel(time)
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.SETTINGS).performClick()
        onNodeWithTag(TimerScreenTags.HOURS_FIELD).performTextReplacement("0")
        onNodeWithTag(TimerScreenTags.MINUTES_FIELD).performTextReplacement("0")
        onNodeWithTag(TimerScreenTags.SECONDS_FIELD).performTextReplacement("1")
        onNodeWithTag(TimerScreenTags.OK).performClick()
        onNodeWithTag(TimerScreenTags.START_PAUSE).performClick()

        time.now += 2_000L // 1秒タイマーを超過させる
        waitUntil(timeoutMillis = 5_000L) { vm.uiState.value.isFinished }
        waitForIdle()

        onNodeWithTag(TimerScreenTags.TIME_UP).assertIsDisplayed()
        onNodeWithTag(TimerScreenTags.START_PAUSE).assertIsNotEnabled()
        onNodeWithTag(TimerScreenTags.REMAINING).assertTextEquals("00:00:00")
    }

    // U-05
    @Test
    fun 設定ダイアログで入力してOKすると表示時間が更新される() = runComposeUiTest {
        val vm = TimerViewModel(ManualTimeSource())
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.SETTINGS).performClick()
        onNodeWithTag(TimerScreenTags.HOURS_FIELD).performTextReplacement("1")
        onNodeWithTag(TimerScreenTags.MINUTES_FIELD).performTextReplacement("30")
        onNodeWithTag(TimerScreenTags.SECONDS_FIELD).performTextReplacement("0")
        onNodeWithTag(TimerScreenTags.OK).performClick()
        waitForIdle()

        onNodeWithTag(TimerScreenTags.REMAINING).assertTextEquals("01:30:00")
        assertEquals(5_400_000L, vm.uiState.value.totalMillis)
    }

    // U-06
    @Test
    fun 設定ダイアログで合計0のときOKが押せない() = runComposeUiTest {
        val vm = TimerViewModel(ManualTimeSource())
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.SETTINGS).performClick()
        onNodeWithTag(TimerScreenTags.HOURS_FIELD).performTextReplacement("0")
        onNodeWithTag(TimerScreenTags.MINUTES_FIELD).performTextReplacement("0")
        onNodeWithTag(TimerScreenTags.SECONDS_FIELD).performTextReplacement("0")
        onNodeWithTag(TimerScreenTags.OK).assertIsNotEnabled()

        // 非数値入力は0として扱われるため、やはり押せない
        onNodeWithTag(TimerScreenTags.MINUTES_FIELD).performTextReplacement("abc")
        onNodeWithTag(TimerScreenTags.OK).assertIsNotEnabled()
    }

    // U-07
    @Test
    fun 設定ダイアログをキャンセルすると変更が反映されない() = runComposeUiTest {
        val vm = TimerViewModel(ManualTimeSource())
        setContent { TimerScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(TimerScreenTags.SETTINGS).performClick()
        onNodeWithTag(TimerScreenTags.MINUTES_FIELD).performTextReplacement("10")
        onNodeWithTag(TimerScreenTags.CANCEL).performClick()
        waitForIdle()

        onNodeWithTag(TimerScreenTags.REMAINING).assertTextEquals("00:05:00")
        assertEquals(5 * 60_000L, vm.uiState.value.totalMillis)
    }
}
