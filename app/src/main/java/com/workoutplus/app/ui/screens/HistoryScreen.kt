package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.RunSession
import com.workoutplus.app.data.local.entity.WorkoutSessionWithSets
import com.workoutplus.app.data.run.RunNotification
import com.workoutplus.app.domain.i18n.localizeWorkoutName
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.Dates
import com.workoutplus.app.ui.navigation.Screen
import com.workoutplus.app.util.ltr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavHostController,
    appVm: AppViewModel,
    onOpenSession: (String) -> Unit,
) {
    val sessions by appVm.sessions.collectAsState()
    val runs by appVm.runs.collectAsState()
    var segment by remember { mutableIntStateOf(0) }
    var pendingDelete by remember { mutableStateOf<WorkoutSessionWithSets?>(null) }
    var pendingRunDelete by remember { mutableStateOf<RunSession?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_history), fontWeight = FontWeight.Bold) }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                SegmentedButton(selected = segment == 0, onClick = { segment = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                    Text(stringResource(R.string.workouts_label), style = MaterialTheme.typography.labelMedium)
                }
                SegmentedButton(selected = segment == 1, onClick = { segment = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                    Text(stringResource(R.string.run_runs), style = MaterialTheme.typography.labelMedium)
                }
            }

            if (segment == 0) {
                if (sessions.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.no_workouts_yet), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.no_workouts_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sessions, key = { it.session.id }) { s ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                    .clickable { onOpenSession(s.session.id) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(localizeWorkoutName(s.session.workoutID, s.session.workoutName), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(Dates.dateTimeShort(s.session.date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row {
                                        Text(stringResource(R.string.sets_count, s.workingSets.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        durationText(s)?.let { Text(" · $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    }
                                }
                                IconButton(onClick = { pendingDelete = s }) {
                                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Button(onClick = { navController.navigate(Screen.Run.route) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.run_start))
                    }
                    if (runs.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.run_no_runs), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(runs, key = { it.id }) { r ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(ltr(RunNotification.formatDistance(r.distanceMeters)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(Dates.dateTimeShort(r.startDate), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            ltr("${RunNotification.formatClock(r.durationSec)} · ${RunNotification.formatPace(if (r.distanceMeters > 5) r.durationSec / (r.distanceMeters / 1000.0) else 0.0)} · ${r.calories.toInt()} kcal"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { pendingRunDelete = r }) {
                                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_workout)) },
            confirmButton = { TextButton(onClick = { appVm.deleteSession(s.session); pendingDelete = null }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    pendingRunDelete?.let { r ->
        AlertDialog(
            onDismissRequest = { pendingRunDelete = null },
            title = { Text(stringResource(R.string.delete_workout)) },
            confirmButton = { TextButton(onClick = { appVm.deleteRun(r); pendingRunDelete = null }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { pendingRunDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

fun durationText(s: WorkoutSessionWithSets): String? {
    val end = s.session.endDate ?: return null
    val secs = ((end - s.session.date) / 1000).toInt()
    if (secs <= 0) return null
    val h = secs / 3600
    val m = (secs % 3600) / 60
    return if (h > 0) "${h}h ${m}m" else "${m} min"
}
