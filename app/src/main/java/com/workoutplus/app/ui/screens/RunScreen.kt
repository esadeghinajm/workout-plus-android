package com.workoutplus.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.RunSession
import com.workoutplus.app.data.run.RunNotification
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.util.ltr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunScreen(appVm: AppViewModel, onBack: () -> Unit) {
    val state by appVm.runState.collectAsState()
    var useGps by remember { mutableStateOf(true) }
    var summary by remember { mutableStateOf<RunSession?>(null) }
    var manualText by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.values.any { it }
        appVm.startRun(granted)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.run_title), fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!state.running) {
                Spacer(Modifier.height(40.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.run_use_gps), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Switch(checked = useGps, onCheckedChange = { useGps = it })
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (useGps) {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        } else {
                            appVm.startRun(false)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.run_start), style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Text(
                    RunNotification.formatClock(state.elapsedSec),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )
                MetricRow(
                    left = stringResource(R.string.run_distance) to RunNotification.formatDistance(state.totalDistanceMeters),
                    right = stringResource(R.string.run_pace) to RunNotification.formatPace(state.paceSecPerKm),
                )
                MetricRow(
                    left = stringResource(R.string.run_calories) to "${state.calories.toInt()} kcal",
                    right = stringResource(R.string.run_elevation) to "${state.elevationGainM.toInt()} m",
                )

                if (!state.gpsEnabled) {
                    Text(
                        stringResource(R.string.run_gps_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = manualText,
                        onValueChange = {
                            val digits = it.filter { c -> c.isDigit() }
                            manualText = digits
                            appVm.setManualDistance(digits.toDoubleOrNull() ?: 0.0)
                        },
                        label = { Text(stringResource(R.string.run_manual_distance)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!state.hasWeight) {
                    Text(
                        stringResource(R.string.run_no_weight),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { appVm.cancelRun() }) { Text(stringResource(R.string.discard)) }
                    Button(onClick = { appVm.finishRun { summary = it } }) {
                        Icon(Icons.Filled.Stop, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.run_finish))
                    }
                }
            }
        }
    }

    summary?.let { s ->
        AlertDialog(
            onDismissRequest = { summary = null; onBack() },
            title = { Text(stringResource(R.string.run_summary_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SummaryRow(stringResource(R.string.run_time), RunNotification.formatClock(s.durationSec))
                    SummaryRow(stringResource(R.string.run_distance), RunNotification.formatDistance(s.distanceMeters))
                    SummaryRow(stringResource(R.string.run_calories), "${s.calories.toInt()} kcal")
                }
            },
            confirmButton = { TextButton(onClick = { summary = null; onBack() }) { Text(stringResource(R.string.done)) } }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(ltr(value), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MetricRow(left: Pair<String, String>, right: Pair<String, String>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Metric(left, Modifier.weight(1f))
        Metric(right, Modifier.weight(1f))
    }
}

@Composable
private fun Metric(pair: Pair<String, String>, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(pair.first, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(ltr(pair.second), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

