package com.workoutplus.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.workoutplus.app.domain.i18n.localName
import com.workoutplus.app.domain.i18n.localizeWorkoutName
import com.workoutplus.app.domain.model.Workout
import com.workoutplus.app.ui.AppViewModel
import com.workoutplus.app.ui.components.AppCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanBuilderScreen(
    appVm: AppViewModel,
    planID: String,
    onBack: () -> Unit,
    onOpenDay: (String, String) -> Unit,
) {
    val plans by appVm.plans.collectAsState()
    val plan = plans.firstOrNull { it.id == planID }
    var renameOpen by remember { mutableStateOf(false) }

    if (plan == null) {
        Scaffold(topBar = { TopAppBar(title = { Text("") }) }) { }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plan.localName(), maxLines = 1, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { renameOpen = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.plan_rename))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(plan.workouts, key = { it.id }) { day ->
                AppCard(
                    onClick = { onOpenDay(plan.id, day.id) },
                    accent = MaterialTheme.colorScheme.primary
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                localizeWorkoutName(day.id, day.name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                stringResource(R.string.exercise_count, day.exercises.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (plan.workouts.size > 1) {
                            IconButton(onClick = {
                                appVm.planStore.updatePlan(plan.copy(workouts = plan.workouts.filter { it.id != day.id }))
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.plan_delete_day), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (plan.workouts.size < 6) {
                item {
                    OutlinedButton(
                        onClick = { appVm.planStore.updatePlan(plan.copy(workouts = plan.workouts + nextDay(plan.workouts))) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.plan_add_day))
                    }
                }
            } else {
                item {
                    Text(stringResource(R.string.plan_max_days), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (renameOpen) {
        var name by remember { mutableStateOf(plan.name) }
        AlertDialog(
            onDismissRequest = { renameOpen = false },
            title = { Text(stringResource(R.string.plan_rename)) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, label = { Text(stringResource(R.string.plan_name)) }) },
            confirmButton = {
                TextButton(onClick = {
                    appVm.planStore.updatePlan(plan.copy(name = name.ifBlank { plan.name }))
                    renameOpen = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { renameOpen = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

private fun nextDay(workouts: List<Workout>): Workout {
    val labels = listOf("A", "B", "C", "D", "E", "F")
    val used = workouts.map { it.id }.toSet()
    val label = labels.firstOrNull { it !in used } ?: "A"
    return Workout(id = label, name = "Workout $label", focus = "", exercises = emptyList())
}
