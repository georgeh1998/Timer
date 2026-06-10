package com.github.georgeh1998.timer.feature.pomodoro

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import com.github.georgeh1998.timer.testutil.ManualTimeSource
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * uiState → 表示の写像と、操作 → ViewModel の結線を検証する。
 * フェーズ遷移ロジックの正しさは PomodoroViewModelTest(Layer 2)で担保済み。
 */
@OptIn(ExperimentalTestApi::class)
class PomodoroScreenTest {

    // U-08
    @Test
    fun 初期表示はWORKフェーズの30分でサイクル1_4() = runComposeUiTest {
        val vm = PomodoroViewModel(ManualTimeSource())
        setContent { PomodoroScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(PomodoroScreenTags.REMAINING).assertTextEquals("00:30:00")
        onNodeWithTag(PomodoroScreenTags.PHASE_CYCLE)
            .assert(hasText("1 / 4", substring = true))
        onNodeWithTag(PomodoroScreenTags.START_PAUSE).assertIsDisplayed()
        onNodeWithTag(PomodoroScreenTags.RESET).assertIsDisplayed()
    }

    // U-09
    @Test
    fun フェーズとサイクルの表示がuiStateに追従する() = runComposeUiTest {
        val vm = PomodoroViewModel(ManualTimeSource())
        setContent { PomodoroScreen(viewModel = vm, isPageVisible = true) }

        vm.updateSettings(workMinutes = 10, breakMinutes = 5, cycles = 3)
        waitForIdle()

        onNodeWithTag(PomodoroScreenTags.REMAINING).assertTextEquals("00:10:00")
        onNodeWithTag(PomodoroScreenTags.PHASE_CYCLE)
            .assert(hasText("1 / 3", substring = true))
    }

    // U-10
    @Test
    fun 設定ダイアログの入力がOKで反映され非数値はデフォルトに戻る() = runComposeUiTest {
        val vm = PomodoroViewModel(ManualTimeSource())
        setContent { PomodoroScreen(viewModel = vm, isPageVisible = true) }

        onNodeWithTag(PomodoroScreenTags.SETTINGS).performClick()
        onNodeWithTag(PomodoroScreenTags.WORK_FIELD).performTextReplacement("45")
        onNodeWithTag(PomodoroScreenTags.OK).performClick()
        waitForIdle()
        onNodeWithTag(PomodoroScreenTags.REMAINING).assertTextEquals("00:45:00")
        assertEquals(45, vm.uiState.value.settings.workMinutes)

        // 非数値はデフォルト値(30分)へフォールバックする(OK は常に有効)
        onNodeWithTag(PomodoroScreenTags.SETTINGS).performClick()
        onNodeWithTag(PomodoroScreenTags.WORK_FIELD).performTextReplacement("abc")
        onNodeWithTag(PomodoroScreenTags.OK).performClick()
        waitForIdle()
        onNodeWithTag(PomodoroScreenTags.REMAINING).assertTextEquals("00:30:00")
        assertEquals(30, vm.uiState.value.settings.workMinutes)
    }
}
