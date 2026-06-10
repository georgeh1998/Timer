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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.georgeh1998.timer.R
import com.github.georgeh1998.timer.core.toClockHMS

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
                .padding(16.dp),
        ) {
            Text(text = stringResource(R.string.settings))
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.pomodoro_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            val phaseLabel = when (uiState.phase) {
                PomodoroPhase.WORK -> stringResource(R.string.work)
                PomodoroPhase.BREAK -> stringResource(R.string.break_label)
            }
            Text(
                text = phaseLabel + "  " + stringResource(
                    R.string.cycle_progress,
                    uiState.currentCycle,
                    uiState.settings.cycles,
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.remainingMillis.toClockHMS(),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isAllFinished) {
                Text(
                    text = stringResource(R.string.cycle_finished),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { if (uiState.isRunning) viewModel.pause() else viewModel.start() },
                    modifier = Modifier.height(56.dp),
                    enabled = !uiState.isAllFinished,
                ) {
                    val label = when {
                        uiState.isRunning -> stringResource(R.string.pause)
                        hasProgress(uiState) -> stringResource(R.string.resume)
                        else -> stringResource(R.string.start)
                    }
                    Text(text = label, fontSize = 18.sp)
                }
                OutlinedButton(
                    onClick = { viewModel.reset() },
                    modifier = Modifier.height(56.dp),
                ) {
                    Text(text = stringResource(R.string.reset), fontSize = 18.sp)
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
        title = { Text(text = stringResource(R.string.pomodoro_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = workText,
                    onValueChange = { workText = it },
                    label = { Text(text = stringResource(R.string.work_minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = breakText,
                    onValueChange = { breakText = it },
                    label = { Text(text = stringResource(R.string.break_minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = cyclesText,
                    onValueChange = { cyclesText = it },
                    label = { Text(text = stringResource(R.string.repeat_count)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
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
            ) {
                Text(text = stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
