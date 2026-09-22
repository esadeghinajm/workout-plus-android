package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.workoutplus.app.R
import com.workoutplus.app.data.local.entity.SetEntry
import com.workoutplus.app.data.service.EnergyProfile
import com.workoutplus.app.data.service.EnergyService
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.domain.i18n.localizeWorkoutName
import com.workoutplus.app.domain.i18n.localizeExerciseName
import com.workoutplus.app.domain.i18n.localizeDigits
import com.workoutplus.app.ui.components.Dates
import com.workoutplus.app.ui.components.WheelPicker
import com.workoutplus.app.util.Fmt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    appVm: AppViewModel,
    sessionID: String,
    onBack: () -> Unit,
) {
    val sessions by appVm.sessions.collectAsState()
    val bodyStats by appVm.bodyStats.collectAsState()
    val settings by appVm.settingsState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    val sw = sessions.firstOrNull { it.session.id == sessionID }

    if (sw == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("") }) }) { }
        return
    }

    var editing by remember { mutableStateOf<SetEntry?>(null) }
    var notes by remember(sw.session.id) { mutableStateOf(sw.session.notes) }

    val groups = remember(sw.sets) {
        sw.sets.groupBy { "${it.orderIndex}|${it.exerciseName}" }
            .map { (key, sets) ->
                Triple(key, sets.first().exerciseName, sets.sortedBy { it.setNumber })
            }
            .sortedWith(compareBy({ it.third.first().orderIndex }, { it.second }))
    }

    val profile = EnergyProfile(
        bodyweightKg = bodyStats.firstOrNull { it.weightKg != null }?.weightKg ?: 0.0,
        heightCm = if (settings.heightCm > 0) settings.heightCm else null,
        age = appVm.settings.age,
        sex = settings.biologicalSex,
    )
    val energy = EnergyService.estimate(sw, profile)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text(localizeWorkoutName(sw.session.workoutID, sw.session.workoutName)); Text(Dates.dateTimeShort(sw.session.date), style = MaterialTheme.typography.labelSmall) } }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            groups.forEach { (_, name, sets) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(localizeExerciseName(name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        sets.firstOrNull()?.substitutedFor?.let { sub ->
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.stood_in_for, localizeExerciseName(sub)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    sets.forEach { s ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { editing = s }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (s.isWarmup) stringResource(R.string.warmup_row) else stringResource(R.string.set_number, s.setNumber),
                                color = if (s.isWarmup) androidx.compose.ui.graphics.Color(0xFFFF9800) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            s.effortText?.let {
                                Spacer(Modifier.width(6.dp))
                                Text("· $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.weight(1f))
                            Text(com.workoutplus.app.util.ltr(localizeDigits(s.summary)))
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_set), modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (energy != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(12.dp)
                ) {
                    Text(stringResource(R.string.estimated_energy), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${stringResource(R.string.active_energy)}: ${stringResource(R.string.active_energy_value, Math.round(energy.activeKcal).toInt())}")
                    Text(stringResource(R.string.most_likely, com.workoutplus.app.util.ltr(energy.rangeText)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    EnergyService.explanation(context, energy).forEach {
                        Text("• $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column {
                Text(stringResource(R.string.notes), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.notes_hint)) },
                    minLines = 2
                )
                TextButton(onClick = {
                    appVm.updateSession(sw.session.copy(notes = notes))
                }) { Text(stringResource(R.string.save)) }
            }
        }
    }

    editing?.let { set ->
        EditSetDialog(
            entry = set,
            onDismiss = { editing = null },
            onSave = { updated ->
                appVm.updateSet(updated)
                editing = null
            },
            onDelete = {
                appVm.deleteSet(set)
                editing = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditSetDialog(
    entry: SetEntry,
    onDismiss: () -> Unit,
    onSave: (SetEntry) -> Unit,
    onDelete: () -> Unit,
) {
    val weights = remember { (0..600).map { it / 2.0 } }
    val reps = remember { (0..60).toList() }
    val seconds = remember { (0..60).map { it * 5 } }

    var weight by remember { mutableStateOf(entry.weightKg) }
    var rep by remember { mutableStateOf(entry.reps) }
    var sec by remember { mutableStateOf(entry.seconds) }
    var warmup by remember { mutableStateOf(entry.isWarmup) }
    var rir by remember { mutableStateOf(entry.rir) }
    var note by remember { mutableStateOf(entry.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(entry.exerciseName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (entry.isTimed) {
                    Text(stringResource(R.string.seconds_label), style = MaterialTheme.typography.labelSmall)
                    WheelPicker(
                        items = seconds.map { "$it" },
                        selectedIndex = (sec / 5).coerceIn(0, seconds.lastIndex),
                        onSelected = { sec = seconds[it] },
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.weight_kg), style = MaterialTheme.typography.labelSmall)
                            WheelPicker(
                                items = weights.map { Fmt.one(it) },
                                selectedIndex = (weight / 0.5).toInt().coerceIn(0, weights.lastIndex),
                                onSelected = { weight = weights[it] },
                                modifier = Modifier.fillMaxWidth().height(140.dp)
                            )
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.reps), style = MaterialTheme.typography.labelSmall)
                            WheelPicker(
                                items = reps.map { "$it" },
                                selectedIndex = rep.coerceIn(0, reps.lastIndex),
                                onSelected = { rep = reps[it] },
                                modifier = Modifier.fillMaxWidth().height(140.dp)
                            )
                        }
                    }
                }
                TextButton(onClick = { warmup = !warmup }) {
                    Text(stringResource(R.string.warmup_set) + (if (warmup) " ✓" else ""))
                }
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    val options = listOf<Int?>(null, 3, 1, 0)
                    options.forEachIndexed { i, opt ->
                        SegmentedButton(
                            selected = rir == opt,
                            onClick = { rir = opt },
                            shape = SegmentedButtonDefaults.itemShape(i, options.size)
                        ) { Text(if (i == 0) "—" else "$opt", style = MaterialTheme.typography.labelSmall) }
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text(stringResource(R.string.note_hint)) })
                TextButton(onClick = onDelete) { Text(stringResource(R.string.delete_this_set), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    entry.copy(
                        weightKg = weight, reps = rep, seconds = sec,
                        isWarmup = warmup, rir = rir, note = note
                    )
                )
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
