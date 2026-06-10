package com.github.georgeh1998.timer.feature.pomodoro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.georgeh1998.timer.core.toClockHMS
import org.jetbrains.compose.resources.stringResource
import timer.shared.generated.resources.Res
import timer.shared.generated.resources.break_label
import timer.shared.generated.resources.break_minutes
import timer.shared.generated.resources.cancel
import timer.shared.generated.resources.cycle_finished
import timer.shared.generated.resources.cycle_progress
import timer.shared.generated.resources.ok
import timer.shared.generated.resources.pause
import timer.shared.generated.resources.pomodoro_settings
import timer.shared.generated.resources.pomodoro_title
import timer.shared.generated.resources.repeat_count
import timer.shared.generated.resources.reset
import timer.shared.generated.resources.resume
import timer.shared.generated.resources.settings
import timer.shared.generated.resources.start
import timer.shared.generated.resources.work
import timer.shared.generated.resources.work_minutes

@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel,
    isPageVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }

    // アクティビティの onStart/onStop に加え、Pager のページ切替でも
    // 表示更新を止めてバッテリーを節約する
    LifecycleStartEffect(isPageVisible) {
        if (isPageVisible) viewModel.onUiVisible()
        onStopOrDispose { viewModel.onUiHidden() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        TextButton(
            onClick = { showSettings = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .testTag(PomodoroScreenTags.SETTINGS),
        ) {
            Text(text = stringResource(Res.string.settings))
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.pomodoro_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            val phaseLabel = when (uiState.phase) {
                PomodoroPhase.WORK -> stringResource(Res.string.work)
                PomodoroPhase.BREAK -> stringResource(Res.string.break_label)
            }
            Text(
                text = phaseLabel + "  " + stringResource(
                    Res.string.cycle_progress,
                    uiState.currentCycle,
                    uiState.settings.cycles,
                ),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(PomodoroScreenTags.PHASE_CYCLE),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.remainingMillis.toClockHMS(),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag(PomodoroScreenTags.REMAINING),
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isAllFinished) {
                Text(
                    text = stringResource(Res.string.cycle_finished),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag(PomodoroScreenTags.FINISHED),
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { if (uiState.isRunning) viewModel.pause() else viewModel.start() },
                    modifier = Modifier
                        .height(56.dp)
                        .testTag(PomodoroScreenTags.START_PAUSE),
                    enabled = !uiState.isAllFinished,
                ) {
                    val label = when {
                        uiState.isRunning -> stringResource(Res.string.pause)
                        hasProgress(uiState) -> stringResource(Res.string.resume)
                        else -> stringResource(Res.string.start)
                    }
                    Text(text = label, fontSize = 18.sp)
                }
                OutlinedButton(
                    onClick = { viewModel.reset() },
                    modifier = Modifier
                        .height(56.dp)
                        .testTag(PomodoroScreenTags.RESET),
                ) {
                    Text(text = stringResource(Res.string.reset), fontSize = 18.sp)
                }
            }
        }
    }

    if (showSettings) {
        PomodoroSettingsDialog(
            initialSettings = uiState.settings,
            onConfirm = { work, breakMin, cycles ->
                viewModel.updateSettings(work, breakMin, cycles)
                showSettings = false
            },
            onDismiss = { showSettings = false },
        )
    }
}

private fun hasProgress(uiState: PomodoroUiState): Boolean =
    uiState.phase != PomodoroPhase.WORK ||
        uiState.currentCycle > 1 ||
        uiState.remainingMillis < uiState.settings.workMillis

@Composable
private fun PomodoroSettingsDialog(
    initialSettings: PomodoroSettings,
    onConfirm: (workMinutes: Int, breakMinutes: Int, cycles: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var workText by remember { mutableStateOf(initialSettings.workMinutes.toString()) }
    var breakText by remember { mutableStateOf(initialSettings.breakMinutes.toString()) }
    var cyclesText by remember { mutableStateOf(initialSettings.cycles.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.pomodoro_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = workText,
                    onValueChange = { workText = it },
                    label = { Text(text = stringResource(Res.string.work_minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PomodoroScreenTags.WORK_FIELD),
                )
                OutlinedTextField(
                    value = breakText,
                    onValueChange = { breakText = it },
                    label = { Text(text = stringResource(Res.string.break_minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PomodoroScreenTags.BREAK_FIELD),
                )
                OutlinedTextField(
                    value = cyclesText,
                    onValueChange = { cyclesText = it },
                    label = { Text(text = stringResource(Res.string.repeat_count)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PomodoroScreenTags.CYCLES_FIELD),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        workText.toIntOrNull() ?: PomodoroSettings().workMinutes,
                        breakText.toIntOrNull() ?: PomodoroSettings().breakMinutes,
                        cyclesText.toIntOrNull() ?: PomodoroSettings().cycles,
                    )
                },
                modifier = Modifier.testTag(PomodoroScreenTags.OK),
            ) {
                Text(text = stringResource(Res.string.ok))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(PomodoroScreenTags.CANCEL),
            ) {
                Text(text = stringResource(Res.string.cancel))
            }
        },
    )
}
