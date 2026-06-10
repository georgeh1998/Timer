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
                .padding(16.dp),
        ) {
            Text(text = stringResource(R.string.settings))
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.timer_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.remainingMillis.toClockHMS(),
                style = MaterialTheme.typography.displayLarge,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.isFinished) {
                Text(
                    text = stringResource(R.string.time_up),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { if (uiState.isRunning) viewModel.pause() else viewModel.start() },
                    modifier = Modifier.height(56.dp),
                    enabled = !uiState.isFinished,
                ) {
                    val label = when {
                        uiState.isRunning -> stringResource(R.string.pause)
                        uiState.remainingMillis < uiState.totalMillis -> stringResource(R.string.resume)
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
        title = { Text(text = stringResource(R.string.timer_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it },
                    label = { Text(text = stringResource(R.string.hours)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it },
                    label = { Text(text = stringResource(R.string.minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = secondsText,
                    onValueChange = { secondsText = it },
                    label = { Text(text = stringResource(R.string.seconds)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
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
