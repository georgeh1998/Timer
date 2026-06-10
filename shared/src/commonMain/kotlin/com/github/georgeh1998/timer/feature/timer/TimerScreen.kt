package com.github.georgeh1998.timer.feature.timer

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
import timer.shared.generated.resources.cancel
import timer.shared.generated.resources.hours
import timer.shared.generated.resources.minutes
import timer.shared.generated.resources.ok
import timer.shared.generated.resources.pause
import timer.shared.generated.resources.reset
import timer.shared.generated.resources.resume
import timer.shared.generated.resources.seconds
import timer.shared.generated.resources.settings
import timer.shared.generated.resources.start
import timer.shared.generated.resources.time_up
import timer.shared.generated.resources.timer_settings
import timer.shared.generated.resources.timer_title

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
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
                .testTag(TimerScreenTags.SETTINGS),
        ) {
            Text(text = stringResource(Res.string.settings))
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.timer_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.remainingMillis.toClockHMS(),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag(TimerScreenTags.REMAINING),
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isFinished) {
                Text(
                    text = stringResource(Res.string.time_up),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag(TimerScreenTags.TIME_UP),
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { if (uiState.isRunning) viewModel.pause() else viewModel.start() },
                    modifier = Modifier
                        .height(56.dp)
                        .testTag(TimerScreenTags.START_PAUSE),
                    enabled = !uiState.isFinished,
                ) {
                    val label = when {
                        uiState.isRunning -> stringResource(Res.string.pause)
                        uiState.remainingMillis < uiState.totalMillis -> stringResource(Res.string.resume)
                        else -> stringResource(Res.string.start)
                    }
                    Text(text = label, fontSize = 18.sp)
                }
                OutlinedButton(
                    onClick = { viewModel.reset() },
                    modifier = Modifier
                        .height(56.dp)
                        .testTag(TimerScreenTags.RESET),
                ) {
                    Text(text = stringResource(Res.string.reset), fontSize = 18.sp)
                }
            }
        }
    }

    if (showSettings) {
        TimerSettingsDialog(
            initialHours = uiState.settingHours,
            initialMinutes = uiState.settingMinutes,
            initialSeconds = uiState.settingSeconds,
            onConfirm = { h, m, s ->
                viewModel.updateSettings(h, m, s)
                showSettings = false
            },
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun TimerSettingsDialog(
    initialHours: Int,
    initialMinutes: Int,
    initialSeconds: Int,
    onConfirm: (hours: Int, minutes: Int, seconds: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var hoursText by remember { mutableStateOf(initialHours.toString()) }
    var minutesText by remember { mutableStateOf(initialMinutes.toString()) }
    var secondsText by remember { mutableStateOf(initialSeconds.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.timer_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it },
                    label = { Text(text = stringResource(Res.string.hours)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TimerScreenTags.HOURS_FIELD),
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it },
                    label = { Text(text = stringResource(Res.string.minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TimerScreenTags.MINUTES_FIELD),
                )
                OutlinedTextField(
                    value = secondsText,
                    onValueChange = { secondsText = it },
                    label = { Text(text = stringResource(Res.string.seconds)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TimerScreenTags.SECONDS_FIELD),
                )
            }
        },
        confirmButton = {
            val hours = hoursText.toIntOrNull() ?: 0
            val minutes = minutesText.toIntOrNull() ?: 0
            val seconds = secondsText.toIntOrNull() ?: 0
            TextButton(
                onClick = { onConfirm(hours, minutes, seconds) },
                enabled = hours + minutes + seconds > 0,
                modifier = Modifier.testTag(TimerScreenTags.OK),
            ) {
                Text(text = stringResource(Res.string.ok))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(TimerScreenTags.CANCEL),
            ) {
                Text(text = stringResource(Res.string.cancel))
            }
        },
    )
}
